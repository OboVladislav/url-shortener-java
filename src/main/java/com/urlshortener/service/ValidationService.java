package com.urlshortener.service;

import java.net.URL;
import java.util.regex.Pattern;

public class ValidationService {
    private static final Pattern URL_PATTERN = Pattern.compile(
            "^(https?|ftp)://[^\\s/$.?#].[^\\s]*$",
            Pattern.CASE_INSENSITIVE
    );

    public boolean isValidUrl(String url) {
        if (url == null || url.trim().isEmpty()) {
            return false;
        }

        try {
            new URL(url).toURI();
            return URL_PATTERN.matcher(url).matches();
        } catch (Exception e) {
            return false;
        }
    }

    public boolean isValidShortCode(String code) {
        return code != null &&
                code.length() == 6 &&
                code.matches("[A-Za-z0-9]+");
    }

    public boolean isValidClickLimit(int limit) {
        return limit > 0 && limit <= 1000000; // Reasonable upper bound
    }
}