package com.utils;

import org.apache.commons.io.FileUtils;
import org.springframework.util.ResourceUtils;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Save remote/local image references into project static directory and return relative web path.
 */
public class ImageLocalStorageUtils {
    private static final int CONNECT_TIMEOUT_MS = 12000;
    private static final int READ_TIMEOUT_MS = 25000;
    private static final int MAX_RETRY = 3;
    private static final int MAX_REDIRECT = 5;
    private static final String DEFAULT_EXT = "jpg";
    private static final String UA =
        "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 "
            + "(KHTML, like Gecko) Chrome/123.0.0.0 Safari/537.36";

    private ImageLocalStorageUtils() {
    }

    public static String localizeImage(String rawSource,
                                       String targetDirRelative,
                                       String targetNameBase,
                                       String defaultRelativePath) {
        String source = firstImage(rawSource);
        if (isBlank(source) || isBlank(targetDirRelative) || isBlank(targetNameBase)) {
            return defaultRelativePath;
        }
        try {
            File classpathStaticRoot = new File(ResourceUtils.getURL("classpath:static").getPath());
            File sourceStaticRoot = resolveSourceStaticRoot();
            String normalizedDir = normalizeRelativePath(targetDirRelative);
            File targetDir = new File(classpathStaticRoot, normalizedDir);
            if (!targetDir.exists() && !targetDir.mkdirs()) {
                if (sourceStaticRoot == null) {
                    return defaultRelativePath;
                }
                targetDir = new File(sourceStaticRoot, normalizedDir);
                if (!targetDir.exists() && !targetDir.mkdirs()) {
                    return defaultRelativePath;
                }
            }
            String safeBase = sanitizeFileName(targetNameBase);
            String ext = detectExtension(source);
            File targetFile = new File(targetDir, safeBase + "." + ext);

            if (!targetFile.exists() || targetFile.length() == 0) {
                boolean success = copyFromLocalCandidate(source, classpathStaticRoot, sourceStaticRoot, targetFile)
                    || downloadFromUrl(source, targetFile);
                if (!success) {
                    return defaultRelativePath;
                }
            }
            mirrorToSourceRoot(targetFile, normalizedDir, sourceStaticRoot);
            return toRelativePath(normalizedDir + "/" + targetFile.getName());
        } catch (Exception e) {
            return defaultRelativePath;
        }
    }

    private static boolean copyFromLocalCandidate(String source, File classpathStaticRoot, File sourceStaticRoot, File targetFile) {
        try {
            File candidate = resolveLocalCandidate(source, classpathStaticRoot, sourceStaticRoot);
            if (candidate == null || !candidate.exists() || !candidate.isFile()) {
                return false;
            }
            if (candidate.getAbsolutePath().equals(targetFile.getAbsolutePath())) {
                return true;
            }
            FileUtils.copyFile(candidate, targetFile);
            return targetFile.exists() && targetFile.length() > 0;
        } catch (Exception e) {
            return false;
        }
    }

    private static boolean downloadFromUrl(String source, File targetFile) {
        if (!isHttpUrl(source)) {
            return false;
        }
        List<String> candidates = buildUrlCandidates(source);
        for (String candidate : candidates) {
            for (int attempt = 1; attempt <= MAX_RETRY; attempt++) {
                if (downloadOnce(candidate, targetFile)) {
                    return true;
                }
                sleepQuietly(250L * attempt);
            }
        }
        return false;
    }

    private static boolean downloadOnce(String source, File targetFile) {
        HttpURLConnection conn = null;
        InputStream in = null;
        File temp = null;
        try {
            String currentUrl = source;
            for (int redirect = 0; redirect <= MAX_REDIRECT; redirect++) {
                conn = (HttpURLConnection) new URL(currentUrl).openConnection();
                conn.setRequestMethod("GET");
                conn.setConnectTimeout(CONNECT_TIMEOUT_MS);
                conn.setReadTimeout(READ_TIMEOUT_MS);
                conn.setInstanceFollowRedirects(false);
                conn.setRequestProperty("User-Agent", UA);
                conn.setRequestProperty("Accept", "image/avif,image/webp,image/apng,image/*,*/*;q=0.8");
                conn.setRequestProperty("Accept-Language", "zh-CN,zh;q=0.9,en;q=0.8");
                String referer = originOf(currentUrl);
                if (!isBlank(referer)) {
                    conn.setRequestProperty("Referer", referer);
                }

                int status = conn.getResponseCode();
                if (status == 301 || status == 302 || status == 303 || status == 307 || status == 308) {
                    String next = conn.getHeaderField("Location");
                    closeQuietly(conn);
                    if (isBlank(next)) {
                        return false;
                    }
                    currentUrl = toAbsoluteUrl(currentUrl, next);
                    continue;
                }
                if (status < 200 || status >= 300) {
                    return false;
                }
                String contentType = conn.getContentType();
                if (!isBlank(contentType) && contentType.toLowerCase(Locale.ROOT).contains("text/html")) {
                    return false;
                }

                in = conn.getInputStream();
                temp = new File(targetFile.getAbsolutePath() + ".part");
                if (temp.exists()) {
                    temp.delete();
                }
                copyStream(in, temp);
                if (!temp.exists() || temp.length() <= 0) {
                    return false;
                }
                if (targetFile.exists() && !targetFile.delete()) {
                    return false;
                }
                if (!temp.renameTo(targetFile)) {
                    FileUtils.copyFile(temp, targetFile);
                    temp.delete();
                }
                return targetFile.exists() && targetFile.length() > 0;
            }
            return false;
        } catch (Exception e) {
            return false;
        } finally {
            closeQuietly(in);
            closeQuietly(conn);
            if (temp != null && temp.exists() && !targetFile.exists()) {
                temp.delete();
            }
        }
    }

    private static File resolveLocalCandidate(String source, File classpathStaticRoot, File sourceStaticRoot) {
        String cleaned = trimQueryAndFragment(source);
        if (isBlank(cleaned)) {
            return null;
        }
        cleaned = stripWrappingQuotes(cleaned);
        // Accept absolute local file path directly, e.g. C:\Users\xx\Downloads\a.jpg
        File direct = new File(cleaned);
        if (direct.isAbsolute() && direct.exists() && direct.isFile()) {
            return direct;
        }
        // Support file:/// URI style local path.
        if (cleaned.toLowerCase(Locale.ROOT).startsWith("file:/")) {
            try {
                File uriFile = new File(new URI(cleaned));
                if (uriFile.exists() && uriFile.isFile()) {
                    return uriFile;
                }
            } catch (Exception ignore) {
            }
        }
        if (isHttpUrl(cleaned)) {
            try {
                URI uri = new URI(cleaned);
                String path = uri.getPath();
                if (isBlank(path)) {
                    return null;
                }
                int uploadPos = path.toLowerCase(Locale.ROOT).indexOf("/upload/");
                if (uploadPos >= 0) {
                    String relative = path.substring(uploadPos + 1);
                    File c1 = new File(classpathStaticRoot, normalizeRelativePath(relative));
                    if (c1.exists()) {
                        return c1;
                    }
                    if (sourceStaticRoot != null) {
                        File c2 = new File(sourceStaticRoot, normalizeRelativePath(relative));
                        if (c2.exists()) {
                            return c2;
                        }
                    }
                    return c1;
                }
                String fileName = new File(path).getName();
                if (!isBlank(fileName)) {
                    File c1 = new File(classpathStaticRoot, normalizeRelativePath("upload/" + fileName));
                    if (c1.exists()) {
                        return c1;
                    }
                    if (sourceStaticRoot != null) {
                        File c2 = new File(sourceStaticRoot, normalizeRelativePath("upload/" + fileName));
                        if (c2.exists()) {
                            return c2;
                        }
                    }
                    return c1;
                }
                return null;
            } catch (Exception ignore) {
                return null;
            }
        }
        File c1 = new File(classpathStaticRoot, normalizeRelativePath(cleaned));
        if (c1.exists()) {
            return c1;
        }
        if (sourceStaticRoot != null) {
            File c2 = new File(sourceStaticRoot, normalizeRelativePath(cleaned));
            if (c2.exists()) {
                return c2;
            }
        }
        return c1;
    }

    private static String stripWrappingQuotes(String value) {
        if (value == null) {
            return null;
        }
        String out = value.trim();
        if ((out.startsWith("\"") && out.endsWith("\"")) || (out.startsWith("'") && out.endsWith("'"))) {
            if (out.length() >= 2) {
                return out.substring(1, out.length() - 1).trim();
            }
        }
        return out;
    }

    private static String firstImage(String rawSource) {
        if (isBlank(rawSource)) {
            return null;
        }
        String[] parts = rawSource.split(",");
        String first = parts.length > 0 ? parts[0] : rawSource;
        return isBlank(first) ? null : normalizeUrl(first.trim());
    }

    private static String detectExtension(String source) {
        String cleaned = trimQueryAndFragment(source);
        Matcher matcher = Pattern.compile("\\.([a-zA-Z0-9]{2,5})$").matcher(cleaned);
        if (!matcher.find()) {
            return DEFAULT_EXT;
        }
        String ext = matcher.group(1).toLowerCase(Locale.ROOT);
        if ("jpeg".equals(ext)) {
            return "jpg";
        }
        if ("jpg".equals(ext) || "png".equals(ext) || "gif".equals(ext) || "webp".equals(ext) || "bmp".equals(ext)) {
            return ext;
        }
        return DEFAULT_EXT;
    }

    private static String trimQueryAndFragment(String value) {
        if (value == null) {
            return null;
        }
        String out = value.trim();
        int hash = out.indexOf('#');
        if (hash >= 0) {
            out = out.substring(0, hash);
        }
        int query = out.indexOf('?');
        if (query >= 0) {
            out = out.substring(0, query);
        }
        return out;
    }

    private static String normalizeRelativePath(String path) {
        if (path == null) {
            return "";
        }
        String normalized = path.replace("\\", "/").trim();
        while (normalized.startsWith("/")) {
            normalized = normalized.substring(1);
        }
        String[] segments = normalized.split("/");
        StringBuilder out = new StringBuilder();
        for (String seg : segments) {
            if (isBlank(seg) || ".".equals(seg) || "..".equals(seg)) {
                continue;
            }
            if (out.length() > 0) {
                out.append('/');
            }
            out.append(seg);
        }
        return out.toString();
    }

    private static String sanitizeFileName(String input) {
        String raw = input == null ? "" : input.trim();
        String safe = raw.replaceAll("[^a-zA-Z0-9_-]", "_");
        if (safe.isEmpty()) {
            return "img_" + System.currentTimeMillis();
        }
        return safe;
    }

    private static String toRelativePath(String value) {
        if (value == null) {
            return null;
        }
        return value.replace("\\", "/");
    }

    private static boolean isHttpUrl(String value) {
        if (value == null) {
            return false;
        }
        String lower = value.toLowerCase(Locale.ROOT);
        return lower.startsWith("http://") || lower.startsWith("https://");
    }

    private static String normalizeUrl(String value) {
        if (value == null) {
            return null;
        }
        String out = value.trim();
        out = out.replace("&amp;", "&");
        out = out.replace(" ", "%20");
        return out;
    }

    private static List<String> buildUrlCandidates(String source) {
        LinkedHashSet<String> set = new LinkedHashSet<String>();
        String normalized = normalizeUrl(source);
        if (!isBlank(normalized)) {
            set.add(normalized);
        }
        String noQuery = trimQueryAndFragment(normalized);
        if (!isBlank(noQuery)) {
            set.add(noQuery);
        }
        if (!isBlank(normalized) && normalized.startsWith("https://")) {
            set.add("http://" + normalized.substring("https://".length()));
        } else if (!isBlank(normalized) && normalized.startsWith("http://")) {
            set.add("https://" + normalized.substring("http://".length()));
        }
        return new ArrayList<String>(set);
    }

    private static String originOf(String url) {
        try {
            URI uri = new URI(url);
            String scheme = uri.getScheme();
            String host = uri.getHost();
            int port = uri.getPort();
            if (isBlank(scheme) || isBlank(host)) {
                return null;
            }
            if (port <= 0) {
                return scheme + "://" + host + "/";
            }
            return scheme + "://" + host + ":" + port + "/";
        } catch (Exception e) {
            return null;
        }
    }

    private static String toAbsoluteUrl(String current, String next) {
        try {
            URL currentUrl = new URL(current);
            URL nextUrl = new URL(currentUrl, next);
            return nextUrl.toString();
        } catch (Exception e) {
            return next;
        }
    }

    private static void copyStream(InputStream input, File target) throws Exception {
        FileOutputStream output = null;
        try {
            output = new FileOutputStream(target);
            byte[] buf = new byte[8192];
            int len;
            while ((len = input.read(buf)) != -1) {
                output.write(buf, 0, len);
            }
            output.flush();
        } finally {
            closeQuietly(output);
        }
    }

    private static void closeQuietly(InputStream in) {
        if (in == null) {
            return;
        }
        try {
            in.close();
        } catch (Exception ignored) {
        }
    }

    private static void closeQuietly(FileOutputStream out) {
        if (out == null) {
            return;
        }
        try {
            out.close();
        } catch (Exception ignored) {
        }
    }

    private static void closeQuietly(HttpURLConnection conn) {
        if (conn != null) {
            try {
                conn.disconnect();
            } catch (Exception ignored) {
            }
        }
    }

    private static void sleepQuietly(long millis) {
        try {
            Thread.sleep(millis);
        } catch (Exception ignored) {
        }
    }

    private static File resolveSourceStaticRoot() {
        try {
            String userDir = System.getProperty("user.dir");
            if (isBlank(userDir)) {
                return null;
            }
            File root = new File(userDir, "src/main/resources/static");
            if (!root.exists()) {
                root.mkdirs();
            }
            return root;
        } catch (Exception e) {
            return null;
        }
    }

    private static void mirrorToSourceRoot(File targetFile, String normalizedDir, File sourceStaticRoot) {
        if (targetFile == null || !targetFile.exists() || sourceStaticRoot == null) {
            return;
        }
        try {
            File sourceDir = new File(sourceStaticRoot, normalizedDir);
            if (!sourceDir.exists()) {
                sourceDir.mkdirs();
            }
            File mirrorFile = new File(sourceDir, targetFile.getName());
            if (!mirrorFile.exists() || mirrorFile.length() != targetFile.length()) {
                FileUtils.copyFile(targetFile, mirrorFile);
            }
        } catch (Exception ignored) {
        }
    }

    private static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
