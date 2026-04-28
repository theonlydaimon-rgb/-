package com.utils;

import com.entity.NewsEntity;
import com.entity.YouxikuEntity;
import com.entity.YouxiwenzhangEntity;

/**
 * Rollback-safe no-op localizer.
 * Keep method signatures for existing controller code, but do not modify data.
 */
public final class ContentLocalizationUtils {
    private ContentLocalizationUtils() {
    }

    public static void localizeNews(NewsEntity news) {
        // no-op
    }

    public static void localizeYouxiku(YouxikuEntity youxiku) {
        // no-op
    }

    public static void localizeYouxiwenzhang(YouxiwenzhangEntity youxiwenzhang) {
        // no-op
    }

    public static String localizeText(String value) {
        return value;
    }

    public static String localizeGameName(String value) {
        return value;
    }

    public static String localizeGameType(String value) {
        return value;
    }

    public static String localizePlatform(String value) {
        return value;
    }

    public static String localizePublisher(String value) {
        return value;
    }

    public static String localizeSourceSite(String value) {
        return value;
    }

    public static String localizeTag(String value) {
        return value;
    }

    public static String localizeAuthor(String value) {
        return value;
    }

    public static String localizeUsername(String value) {
        return value;
    }
}
