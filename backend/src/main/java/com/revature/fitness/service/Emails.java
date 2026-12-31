package com.revature.fitness.service;

/** Email is optional, so blank input is stored as null; otherwise trimmed and lower-cased. */
final class Emails {

    private Emails() {
    }

    static String normalize(String email) {
        if (email == null || email.isBlank()) {
            return null;
        }
        return email.trim().toLowerCase();
    }
}
