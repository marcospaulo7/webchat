package com.webchat.demo.service;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class OnlineUserRegistry {

    private final Set<String> users = ConcurrentHashMap.newKeySet();

    public void add(String username) {
        if (username != null && !username.isBlank()) {
            users.add(username);
        }
    }

    public void remove(String username) {
        if (username != null && !username.isBlank()) {
            users.remove(username);
        }
    }

    public List<String> snapshot() {
        List<String> result = new ArrayList<>(users);
        result.sort(String.CASE_INSENSITIVE_ORDER);
        return result;
    }
}
