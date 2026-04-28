package com.utils;

/**
 * Rollback-safe no-op recover util.
 */
public final class GameNameRecoveryUtils {
    private GameNameRecoveryUtils() {
    }

    public static boolean isSuspicious(String value) {
        return false;
    }

    public static String recoverName(String sourceUrl, String currentName) {
        return currentName;
    }
}
