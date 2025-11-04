package com.urlshortener;

import com.urlshortener.config.AppConfig;
import com.urlshortener.model.ShortUrl;
import com.urlshortener.model.User;
import com.urlshortener.repository.UrlRepository;
import com.urlshortener.repository.UserRepository;
import com.urlshortener.service.UrlShortenerService;
import com.urlshortener.service.UserService;
import com.urlshortener.service.ValidationService;

import java.awt.*;
import java.net.URI;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;
import java.util.UUID;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class Main {
    private final UrlShortenerService urlService;
    private final UserService userService;
    private final ValidationService validationService;
    private final AppConfig config;
    private User currentUser;
    private final Scanner scanner;

    public Main() {
        this.config = new AppConfig();
        UrlRepository urlRepository = new UrlRepository();
        UserRepository userRepository = new UserRepository();
        this.urlService = new UrlShortenerService(urlRepository, config);
        this.userService = new UserService(userRepository);
        this.validationService = new ValidationService();
        this.scanner = new Scanner(System.in);

        startCleanupTask();
    }

    public static void main(String[] args) {
        Main app = new Main();
        app.run();
    }

    private void run() {
        System.out.println("=== Сервис сокращения ссылок ===");
        initializeUser();
        showHelp();

        while (true) {
            System.out.print("\nВведите команду (help для списка команд): ");
            String command = scanner.nextLine().trim().toLowerCase();

            switch (command) {
                case "create":
                    createShortUrl();
                    break;
                case "list":
                    listUserUrls();
                    break;
                case "access":
                    accessShortUrl();
                    break;
                case "info":
                    showUrlInfo();
                    break;
                case "update":
                    updateUrlLimit();
                    break;
                case "delete":
                    deleteUrl();
                    break;
                case "user":
                    showUserInfo();
                    break;
                case "help":
                    showHelp();
                    break;
                case "exit":
                    System.out.println("До свидания!");
                    return;
                default:
                    System.out.println("Неизвестная команда. Введите 'help' для списка команд.");
            }
        }
    }

    private void initializeUser() {
        System.out.print("Введите ваш User ID (или оставьте пустым для создания нового): ");
        String input = scanner.nextLine().trim();

        if (input.isEmpty()) {
            currentUser = userService.createUser();
            System.out.println("Создан новый пользователь с ID: " + currentUser.getId());
        } else {
            try {
                UUID userId = UUID.fromString(input);
                currentUser = userService.getOrCreateUser(userId);
                System.out.println("Добро пожаловать назад! User ID: " + currentUser.getId());
            } catch (IllegalArgumentException e) {
                System.out.println("Неверный формат User ID. Создан новый пользователь.");
                currentUser = userService.createUser();
                System.out.println("Новый User ID: " + currentUser.getId());
            }
        }
    }

    private void createShortUrl() {
        System.out.print("Введите длинную ссылку: ");
        String originalUrl = scanner.nextLine().trim();

        if (!validationService.isValidUrl(originalUrl)) {
            System.out.println("Ошибка: Неверный формат URL");
            return;
        }

        try {
            ShortUrl shortUrl = urlService.createShortUrl(originalUrl, currentUser.getId());
            String fullShortUrl = config.getBaseUrl() + shortUrl.getShortCode();

            System.out.println("Ссылка успешно создана!");
            System.out.println("Короткая ссылка: " + fullShortUrl);
            System.out.println("Лимит переходов: " + shortUrl.getClickLimit());
            System.out.println("Действует до: " + shortUrl.getExpiresAt());

        } catch (Exception e) {
            System.out.println("Ошибка при создании короткой ссылки: " + e.getMessage());
        }
    }

    private void accessShortUrl() {
        System.out.print("Введите короткий код ссылки: ");
        String shortCode = scanner.nextLine().trim();

        if (!validationService.isValidShortCode(shortCode)) {
            System.out.println("Ошибка: Неверный формат короткого кода");
            return;
        }

        Optional<ShortUrl> optionalUrl = urlService.accessShortUrl(shortCode);
        if (optionalUrl.isPresent()) {
            ShortUrl url = optionalUrl.get();
            System.out.println("Переход по ссылке: " + url.getOriginalUrl());
            System.out.println("Осталось переходов: " + (url.getClickLimit() - url.getClickCount()));

            try {
                if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
                    Desktop.getDesktop().browse(new URI(url.getOriginalUrl()));
                    System.out.println("Браузер открыт успешно!");
                } else {
                    System.out.println("Автоматический переход не поддерживается. Скопируйте ссылку: " + url.getOriginalUrl());
                }
            } catch (Exception e) {
                System.out.println("Ошибка при открытии браузера: " + e.getMessage());
                System.out.println("Скопируйте ссылку вручную: " + url.getOriginalUrl());
            }
        } else {
            System.out.println("Ссылка не найдена, истек срок действия или исчерпан лимит переходов");
        }
    }

    private void listUserUrls() {
        List<ShortUrl> userUrls = urlService.getUserUrls(currentUser.getId());

        if (userUrls.isEmpty()) {
            System.out.println("У вас нет созданных ссылок");
            return;
        }

        System.out.println("Ваши ссылки:");
        System.out.println("----------------------------------------------------------------");
        for (ShortUrl url : userUrls) {
            String status = url.canBeAccessed() ? "АКТИВНА" : "НЕАКТИВНА";
            String fullShortUrl = config.getBaseUrl() + url.getShortCode();
            System.out.printf("Код: %s | Ссылка: %s%n", url.getShortCode(), fullShortUrl);
            System.out.printf("Оригинал: %s%n", url.getOriginalUrl());
            System.out.printf("Переходы: %d/%d | Статус: %s | Действует до: %s%n",
                    url.getClickCount(), url.getClickLimit(), status, url.getExpiresAt());
            System.out.println("----------------------------------------------------------------");
        }
    }

    private void showUrlInfo() {
        System.out.print("Введите короткий код ссылки: ");
        String shortCode = scanner.nextLine().trim();

        Optional<ShortUrl> optionalUrl = urlService.getUrlInfo(shortCode, currentUser.getId());
        if (optionalUrl.isPresent()) {
            ShortUrl url = optionalUrl.get();
            String fullShortUrl = config.getBaseUrl() + url.getShortCode();

            System.out.println("Информация о ссылке:");
            System.out.println("Короткая ссылка: " + fullShortUrl);
            System.out.println("Оригинальная ссылка: " + url.getOriginalUrl());
            System.out.println("Количество переходов: " + url.getClickCount() + "/" + url.getClickLimit());
            System.out.println("Создана: " + url.getCreatedAt());
            System.out.println("Действует до: " + url.getExpiresAt());
            System.out.println("Статус: " + (url.canBeAccessed() ? "АКТИВНА" : "НЕАКТИВНА"));
        } else {
            System.out.println("Ссылка не найдена или у вас нет прав доступа");
        }
    }

    private void updateUrlLimit() {
        System.out.print("Введите короткий код ссылки: ");
        String shortCode = scanner.nextLine().trim();

        System.out.print("Введите новый лимит переходов: ");
        try {
            int newLimit = Integer.parseInt(scanner.nextLine().trim());

            if (!validationService.isValidClickLimit(newLimit)) {
                System.out.println("Ошибка: Лимит должен быть положительным числом");
                return;
            }

            if (urlService.updateClickLimit(shortCode, currentUser.getId(), newLimit)) {
                System.out.println("Лимит успешно обновлен");
            } else {
                System.out.println("Ссылка не найдена или у вас нет прав доступа");
            }
        } catch (NumberFormatException e) {
            System.out.println("Ошибка: Введите корректное число");
        }
    }

    private void deleteUrl() {
        System.out.print("Введите короткий код ссылки для удаления: ");
        String shortCode = scanner.nextLine().trim();

        if (urlService.deleteUrl(shortCode, currentUser.getId())) {
            System.out.println("Ссылка успешно удалена");
        } else {
            System.out.println("Ссылка не найдена или у вас нет прав доступа");
        }
    }

    private void showUserInfo() {
        System.out.println("Информация о пользователе:");
        System.out.println("User ID: " + currentUser.getId());
        List<ShortUrl> userUrls = urlService.getUserUrls(currentUser.getId());
        System.out.println("Количество созданных ссылок: " + userUrls.size());
    }

    private void showHelp() {
        System.out.println("\nДоступные команды:");
        System.out.println("create  - Создать короткую ссылку");
        System.out.println("list    - Показать все ваши ссылки");
        System.out.println("access  - Перейти по короткой ссылке");
        System.out.println("info    - Информация о конкретной ссылке");
        System.out.println("update  - Изменить лимит переходов");
        System.out.println("delete  - Удалить ссылку");
        System.out.println("user    - Информация о текущем пользователе");
        System.out.println("help    - Показать эту справку");
        System.out.println("exit    - Выйти из приложения");
    }

    private void startCleanupTask() {
        ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);
        int cleanupInterval = config.getCleanupIntervalMinutes();

        scheduler.scheduleAtFixedRate(() -> {
            try {
                urlService.cleanupExpiredUrls();
                System.out.println("\n[Система] Выполнена очистка просроченных ссылок");
            } catch (Exception e) {
                System.err.println("[Система] Ошибка при очистке: " + e.getMessage());
            }
        }, cleanupInterval, cleanupInterval, TimeUnit.MINUTES);
    }
}