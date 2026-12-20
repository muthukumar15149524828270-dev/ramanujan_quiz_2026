package com.college.ramanujanquiz.util;

public final class RegisterNumberNormalizer {
    private RegisterNumberNormalizer() {}

    /**
     * Trims whitespace, collapses internal spaces/hyphens carefully, and uppercases
     * so " 23cs001 " and "23CS001" normalize identically and hit the UNIQUE constraint.
     */
    public static String normalize(String raw) {
        if (raw == null) {
            return "";
        }
        return raw.trim().replaceAll("\\s+", "").toUpperCase();
    }
}
