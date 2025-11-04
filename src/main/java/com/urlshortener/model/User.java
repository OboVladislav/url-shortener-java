package com.urlshortener.model;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class User {
    private final UUID id;
    private final List<String> shortCodes;

    public User(UUID id) {
        this.id = id;
        this.shortCodes = new ArrayList<>();
    }

    public UUID getId() { return id; }
    public List<String> getShortCodes() { return shortCodes; }

    public void addShortCode(String shortCode) {
        shortCodes.add(shortCode);
    }

    public void removeShortCode(String shortCode) {
        shortCodes.remove(shortCode);
    }

    public boolean ownsShortCode(String shortCode) {
        return shortCodes.contains(shortCode);
    }
}