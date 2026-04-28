package com.controller;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.annotation.IgnoreAuth;
import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.mapper.Wrapper;
import com.baomidou.mybatisplus.toolkit.IdWorker;
import com.entity.NewsEntity;
import com.entity.view.NewsView;
import com.service.NewsService;
import com.utils.ContentLocalizationUtils;
import com.utils.HttpClientUtils;
import com.utils.ImageLocalStorageUtils;
import com.utils.MPUtil;
import com.utils.PageUtils;
import com.utils.R;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@RestController
@RequestMapping("/news")
public class NewsController {
    private static final String DEFAULT_NEWS_PICTURE = "upload/news_picture1.jpg";
    private static final String NEWS_IMAGE_DIR = "upload/news";
    private static final int NEWS_PICTURE_MAX_LEN = 1000;
    private static final int NEWS_SOURCE_SITE_MAX_LEN = 200;
    private static final int NEWS_SOURCE_URL_MAX_LEN = 500;
    private static final Pattern IMG_SRC_PATTERN = Pattern.compile("<img[^>]+src\\s*=\\s*([\"'])(.*?)\\1", Pattern.CASE_INSENSITIVE);
    private static final Pattern PS_ARTIFACT_HREF_PATTERN = Pattern.compile(
        "(?is)param\\(\\$m\\)\\s*\\$href\\s*=\\s*Resolve-Url\\s*-BaseUrlText\\s*\\$PageUrl\\s*-MaybeRelative\\s*\\$m\\.Groups\\[1\\]\\.Value\\s*return\\s*\".*?\""
    );
    private static final Pattern PS_ARTIFACT_SRC_PATTERN = Pattern.compile(
        "(?is)param\\(\\$m\\)\\s*\\$src\\s*=\\s*Resolve-Url\\s*-BaseUrlText\\s*\\$PageUrl\\s*-MaybeRelative\\s*\\$m\\.Groups\\[1\\]\\.Value\\s*return\\s*\".*?\""
    );
    private static final Pattern PS_ARTIFACT_HREF_FRAGMENT_PATTERN = Pattern.compile(
        "(?is)\"\\s*\\$href\"\"\\s*target=\"\"_blank\"\"\\s*rel=\"\"noopener noreferrer\"\">\\s*\""
    );
    private static final Pattern PS_ARTIFACT_SRC_FRAGMENT_PATTERN = Pattern.compile(
        "(?is)\"\\s*\\$src\"\"\\s*/>\\s*\""
    );

    @Autowired
    private NewsService newsService;

    @RequestMapping("/page")
    public R page(@RequestParam Map<String, Object> params, NewsEntity news, HttpServletRequest request) {
        EntityWrapper<NewsEntity> ew = new EntityWrapper<NewsEntity>();
        PageUtils page = newsService.queryPage(params, MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, news), params), params));
        sanitizePage(page, false);
        normalizePageForClient(page);
        return R.ok().put("data", page);
    }

    @IgnoreAuth
    @RequestMapping("/list")
    public R list(@RequestParam Map<String, Object> params, NewsEntity news, HttpServletRequest request) {
        if (!params.containsKey("sort")) {
            params.put("sort", "addtime");
            params.put("order", "desc");
        }
        EntityWrapper<NewsEntity> ew = new EntityWrapper<NewsEntity>();
        PageUtils page = newsService.queryPage(params, MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, news), params), params));
        sanitizePage(page, true);
        normalizePageForClient(page);
        return R.ok().put("data", page);
    }

    @RequestMapping("/lists")
    public R lists(NewsEntity news) {
        EntityWrapper<NewsEntity> ew = new EntityWrapper<NewsEntity>();
        ew.allEq(MPUtil.allEQMapPre(news, "news"));
        return R.ok().put("data", newsService.selectListView(ew));
    }

    @RequestMapping("/query")
    public R query(NewsEntity news) {
        EntityWrapper<NewsEntity> ew = new EntityWrapper<NewsEntity>();
        ew.allEq(MPUtil.allEQMapPre(news, "news"));
        NewsView view = newsService.selectView(ew);
        return R.ok().put("data", view);
    }

    @RequestMapping("/info/{id}")
    public R info(@PathVariable("id") Long id) {
        NewsEntity news = newsService.selectById(id);
        return R.ok().put("data", toClientNews(sanitizeNews(news, false)));
    }

    @IgnoreAuth
    @RequestMapping("/detail/{id}")
    public R detail(@PathVariable("id") Long id,
                    @RequestParam(required = false) String title) {
        NewsEntity news = newsService.selectById(id);
        if (news == null && !isBlank(title)) {
            news = findByTitle(title);
        }
        return R.ok().put("data", toClientNews(sanitizeNews(news, false)));
    }

    @RequestMapping("/thumbsup/{id}")
    public R vote(@PathVariable("id") Long id, String type) {
        NewsEntity news = newsService.selectById(id);
        if (news == null) {
            return R.error("记录不存在");
        }
        if ("1".equals(type)) {
            news.setThumbsupnum((news.getThumbsupnum() == null ? 0 : news.getThumbsupnum()) + 1);
        } else {
            news.setCrazilynum((news.getCrazilynum() == null ? 0 : news.getCrazilynum()) + 1);
        }
        newsService.updateById(news);
        return R.ok();
    }

    @RequestMapping("/save")
    public R save(@RequestBody NewsEntity news, HttpServletRequest request) {
        news.setId(IdWorker.getId());
        ContentLocalizationUtils.localizeNews(news);
        news.setSourceSite(limitOrDefault(news.getSourceSite(), "外部来源", NEWS_SOURCE_SITE_MAX_LEN));
        news.setSourceUrl(limitOrDefault(news.getSourceUrl(), null, NEWS_SOURCE_URL_MAX_LEN));
        news.setContent(ensureCompleteContent(news.getTitle(), news.getIntroduction(), news.getContent(), news.getSourceSite(), news.getSourceUrl()));
        news.setIntroduction(buildFirstSentence(news.getTitle(), news.getIntroduction(), news.getContent()));
        news.setPicture(localizePicture(news.getPicture(), news.getId()));
        newsService.insert(news);
        return R.ok();
    }

    @RequestMapping("/add")
    public R add(@RequestBody NewsEntity news, HttpServletRequest request) {
        return save(news, request);
    }

    @RequestMapping("/update")
    public R update(@RequestBody NewsEntity news, HttpServletRequest request) {
        ContentLocalizationUtils.localizeNews(news);
        news.setSourceSite(limitOrDefault(news.getSourceSite(), "外部来源", NEWS_SOURCE_SITE_MAX_LEN));
        news.setSourceUrl(limitOrDefault(news.getSourceUrl(), null, NEWS_SOURCE_URL_MAX_LEN));
        news.setContent(ensureCompleteContent(news.getTitle(), news.getIntroduction(), news.getContent(), news.getSourceSite(), news.getSourceUrl()));
        news.setIntroduction(buildFirstSentence(news.getTitle(), news.getIntroduction(), news.getContent()));
        news.setPicture(localizePicture(news.getPicture(), news.getId()));
        newsService.updateById(news);
        return R.ok();
    }

    @RequestMapping("/delete")
    public R delete(@RequestBody Long[] ids) {
        newsService.deleteBatchIds(Arrays.asList(ids));
        return R.ok();
    }

    @IgnoreAuth
    @RequestMapping("/fetchFromApi")
    public R fetchFromApi(@RequestParam String apiUrl,
                          @RequestParam(required = false) String listPath,
                          @RequestParam(required = false) String titleField,
                          @RequestParam(required = false) String introField,
                          @RequestParam(required = false) String contentField,
                          @RequestParam(required = false) String coverField,
                          @RequestParam(required = false) String sourceSite,
                          @RequestParam(required = false) String sourceField) {
        String response = HttpClientUtils.doGet(apiUrl);
        if (response == null || response.trim().isEmpty()) {
            return R.error("抓取失败，接口无返回");
        }
        Object rootObj = JSON.parse(response);
        JSONArray array;
        if (rootObj instanceof JSONArray) {
            array = (JSONArray) rootObj;
        } else {
            JSONObject root = (JSONObject) rootObj;
            if (isBlank(listPath)) {
                return R.error("返回为对象时必须提供 listPath");
            }
            Object dataObj = extractByPath(root, listPath);
            if (!(dataObj instanceof JSONArray)) {
                return R.error("listPath 未命中数组");
            }
            array = (JSONArray) dataObj;
        }

        int created = 0;
        int updated = 0;
        for (int i = 0; i < array.size(); i++) {
            JSONObject item = array.getJSONObject(i);
            String title = ContentLocalizationUtils.localizeText(value(item, titleField, "title"));
            if (isBlank(title)) {
                continue;
            }
            title = limitOrDefault(title, null, 200);
            NewsEntity exists = newsService.selectOne(new EntityWrapper<NewsEntity>().eq("title", title).last("limit 1"));
            NewsEntity news = exists == null ? new NewsEntity() : exists;
            if (exists == null) {
                news.setId(IdWorker.getId());
            }

            String intro = ContentLocalizationUtils.localizeText(value(item, introField, "introduction"));
            String content = ContentLocalizationUtils.localizeText(value(item, contentField, "content"));
            String normalizedSourceSite = limitOrDefault(
                ContentLocalizationUtils.localizeSourceSite(defaultIfBlank(sourceSite, value(item, "sourceSite", "source_site"))),
                "外部来源",
                NEWS_SOURCE_SITE_MAX_LEN
            );
            String normalizedSourceUrl = limitOrDefault(value(item, sourceField, "url"), apiUrl, NEWS_SOURCE_URL_MAX_LEN);
            String completedContent = ensureCompleteContent(title, intro, content, normalizedSourceSite, normalizedSourceUrl);
            String summary = buildFirstSentence(title, intro, completedContent);
            String cover = firstNonBlank(
                value(item, coverField, "picture"),
                value(item, "thumbnail", "thumbnail"),
                value(item, "image", "image"),
                extractFirstImg(content),
                extractFirstImg(completedContent)
            );

            news.setTitle(title);
            news.setIntroduction(limitOrDefault(summary, title, 4000));
            news.setContent(limitOrDefault(completedContent, buildFallbackContent(title, summary, normalizedSourceSite, normalizedSourceUrl), 200000));
            news.setPicture(localizePicture(cover, news.getId()));
            news.setSourceSite(normalizedSourceSite);
            news.setSourceUrl(normalizedSourceUrl);
            ContentLocalizationUtils.localizeNews(news);

            if (exists == null) {
                newsService.insert(news);
                created++;
            } else {
                newsService.updateById(news);
                updated++;
            }
        }

        return R.ok()
            .put("count", created + updated)
            .put("created", created)
            .put("updated", updated);
    }

    @RequestMapping("/remind/{columnName}/{type}")
    public R remindCount(@PathVariable("columnName") String columnName, HttpServletRequest request,
                         @PathVariable("type") String type, @RequestParam Map<String, Object> map) {
        map.put("column", columnName);
        map.put("type", type);
        if ("2".equals(type)) {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            Calendar c = Calendar.getInstance();
            if (map.get("remindstart") != null) {
                c.setTime(new Date());
                c.add(Calendar.DAY_OF_MONTH, Integer.parseInt(map.get("remindstart").toString()));
                map.put("remindstart", sdf.format(c.getTime()));
            }
            if (map.get("remindend") != null) {
                c.setTime(new Date());
                c.add(Calendar.DAY_OF_MONTH, Integer.parseInt(map.get("remindend").toString()));
                map.put("remindend", sdf.format(c.getTime()));
            }
        }
        Wrapper<NewsEntity> wrapper = new EntityWrapper<NewsEntity>();
        if (map.get("remindstart") != null) {
            wrapper.ge(columnName, map.get("remindstart"));
        }
        if (map.get("remindend") != null) {
            wrapper.le(columnName, map.get("remindend"));
        }
        return R.ok().put("count", newsService.selectCount(wrapper));
    }

    private void normalizePageForClient(PageUtils page) {
        if (page == null || page.getList() == null || page.getList().isEmpty()) {
            return;
        }
        List<?> rows = page.getList();
        List<Object> normalizedRows = new ArrayList<Object>(rows.size());
        for (Object row : rows) {
            if (row instanceof NewsEntity) {
                normalizedRows.add(toClientNews((NewsEntity) row));
            } else {
                normalizedRows.add(row);
            }
        }
        page.setList(normalizedRows);
    }

    private Map<String, Object> toClientNews(NewsEntity news) {
        if (news == null) {
            return null;
        }
        Map<String, Object> row = new LinkedHashMap<String, Object>();
        row.put("id", news.getId() == null ? null : String.valueOf(news.getId()));
        row.put("title", news.getTitle());
        row.put("introduction", news.getIntroduction());
        row.put("picture", news.getPicture());
        row.put("content", news.getContent());
        row.put("sourceSite", news.getSourceSite());
        row.put("sourceUrl", news.getSourceUrl());
        row.put("thumbsupnum", news.getThumbsupnum());
        row.put("crazilynum", news.getCrazilynum());
        row.put("collectnum", news.getCollectnum());
        row.put("addtime", news.getAddtime());
        return row;
    }

    private Object extractByPath(JSONObject root, String listPath) {
        String[] parts = listPath.split("\\.");
        Object cur = root;
        for (String part : parts) {
            if (!(cur instanceof JSONObject)) {
                return null;
            }
            cur = ((JSONObject) cur).get(part);
            if (cur == null) {
                return null;
            }
        }
        return cur;
    }

    private String value(JSONObject obj, String preferredKey, String fallbackKey) {
        String key = (preferredKey != null && preferredKey.trim().length() > 0) ? preferredKey : fallbackKey;
        Object v = obj.get(key);
        return v == null ? null : String.valueOf(v);
    }

    private NewsEntity findByTitle(String title) {
        String normalizedTitle = ContentLocalizationUtils.localizeText(title);
        if (isBlank(normalizedTitle)) {
            return null;
        }
        return newsService.selectOne(
            new EntityWrapper<NewsEntity>()
                .eq("title", normalizedTitle.trim())
                .last("limit 1")
        );
    }

    private String normalizePicture(String picture) {
        if (isBlank(picture)) {
            return DEFAULT_NEWS_PICTURE;
        }
        String normalized = picture.trim();
        if (normalized.length() <= NEWS_PICTURE_MAX_LEN) {
            return normalized;
        }
        int queryPos = normalized.indexOf('?');
        if (queryPos > 0) {
            String noQuery = normalized.substring(0, queryPos);
            if (noQuery.length() <= NEWS_PICTURE_MAX_LEN) {
                return noQuery;
            }
        }
        return DEFAULT_NEWS_PICTURE;
    }

    private NewsEntity sanitizeNews(NewsEntity news, boolean listMode) {
        if (news == null) {
            return null;
        }
        ContentLocalizationUtils.localizeNews(news);
        news.setSourceSite(limitOrDefault(news.getSourceSite(), "外部来源", NEWS_SOURCE_SITE_MAX_LEN));
        news.setSourceUrl(limitOrDefault(news.getSourceUrl(), null, NEWS_SOURCE_URL_MAX_LEN));
        String summary = buildFirstSentence(news.getTitle(), news.getIntroduction(), news.getContent());
        news.setIntroduction(summary);
        news.setContent(ensureCompleteContent(news.getTitle(), summary, news.getContent(), news.getSourceSite(), news.getSourceUrl()));

        String picture = normalizePicture(news.getPicture());
        if (DEFAULT_NEWS_PICTURE.equals(picture) && !isBlank(news.getContent())) {
            String fromContent = extractFirstImg(news.getContent());
            picture = normalizePicture(fromContent);
        }
        news.setPicture(picture);

        if (listMode) {
            news.setIntroduction(summary);
        }
        return news;
    }

    private String extractFirstImg(String html) {
        if (isBlank(html)) {
            return null;
        }
        Matcher matcher = IMG_SRC_PATTERN.matcher(html);
        if (matcher.find()) {
            String src = matcher.group(2);
            return src == null ? null : src.trim();
        }
        return null;
    }

    private String localizePicture(String picture, Long newsId) {
        String normalized = normalizePicture(picture);
        if (isBlank(normalized) || DEFAULT_NEWS_PICTURE.equals(normalized)) {
            return DEFAULT_NEWS_PICTURE;
        }
        String localized = ImageLocalStorageUtils.localizeImage(
            normalized,
            NEWS_IMAGE_DIR,
            "news_import_" + (newsId == null ? System.currentTimeMillis() : newsId),
            DEFAULT_NEWS_PICTURE
        );
        return normalizePicture(localized);
    }

    private String buildFirstSentence(String title, String introduction, String content) {
        String introText = plainText(introduction);
        if (!isBlank(introText)) {
            return limitOrDefault(extractFirstSentence(introText), title, 220);
        }
        String contentText = plainText(content);
        if (!isBlank(contentText)) {
            return limitOrDefault(extractFirstSentence(contentText), title, 220);
        }
        return limitOrDefault(ContentLocalizationUtils.localizeText(title), "", 220);
    }

    private String ensureCompleteContent(String title, String introduction, String content, String sourceSite, String sourceUrl) {
        String safeTitle = defaultIfBlank(ContentLocalizationUtils.localizeText(title), "游戏资讯");
        String safeSummary = defaultIfBlank(buildFirstSentence(title, introduction, content), safeTitle);
        String safeContent = stripKnownImportArtifacts(ContentLocalizationUtils.localizeText(content));
        if (isBlank(plainText(safeContent))) {
            return buildFallbackContent(safeTitle, safeSummary, sourceSite, sourceUrl);
        }
        String body = safeContent;
        if (!containsVisibleHeading(body)) {
            body = "<p><strong>" + escapeHtml(safeTitle) + "</strong></p>" + body;
        }
        return ensureSourceBlock(body, sourceSite, sourceUrl);
    }

    private String buildFallbackContent(String title, String summary, String sourceSite, String sourceUrl) {
        StringBuilder builder = new StringBuilder();
        builder.append("<p><strong>").append(escapeHtml(defaultIfBlank(title, "游戏资讯"))).append("</strong></p>");
        builder.append("<p>").append(escapeHtml(defaultIfBlank(summary, title))).append("</p>");
        builder.append(buildSourceBlock(sourceSite, sourceUrl));
        return builder.toString();
    }

    private String ensureSourceBlock(String content, String sourceSite, String sourceUrl) {
        if (isBlank(content)) {
            return buildSourceBlock(sourceSite, sourceUrl);
        }
        String plain = plainText(content).toLowerCase();
        if ((!isBlank(sourceUrl) && content.contains(sourceUrl)) || plain.contains("来源") || plain.contains("source")) {
            return content;
        }
        return content + buildSourceBlock(sourceSite, sourceUrl);
    }

    private String buildSourceBlock(String sourceSite, String sourceUrl) {
        String safeSourceSite = defaultIfBlank(ContentLocalizationUtils.localizeSourceSite(sourceSite), "外部来源");
        if (!isBlank(sourceUrl)) {
            return "<p><strong>来源：</strong><a href=\"" + escapeHtml(sourceUrl)
                + "\" target=\"_blank\" rel=\"noopener noreferrer\">" + escapeHtml(safeSourceSite) + "</a></p>";
        }
        return "<p><strong>来源：</strong>" + escapeHtml(safeSourceSite) + "</p>";
    }

    private boolean containsVisibleHeading(String html) {
        if (isBlank(html)) {
            return false;
        }
        String lower = html.toLowerCase();
        return lower.contains("<h1") || lower.contains("<h2") || lower.contains("<strong>");
    }

    private String plainText(String value) {
        if (value == null) {
            return null;
        }
        String text = stripKnownImportArtifacts(ContentLocalizationUtils.localizeText(value));
        if (text == null) {
            return null;
        }
        return text
            .replaceAll("(?i)<br\\s*/?>", " ")
            .replaceAll("(?i)</p>", " ")
            .replaceAll("<[^>]+>", " ")
            .replace("&nbsp;", " ")
            .replaceAll("\\s+", " ")
            .trim();
    }

    private String stripKnownImportArtifacts(String value) {
        if (value == null || value.length() == 0) {
            return value;
        }
        String cleaned = PS_ARTIFACT_HREF_PATTERN.matcher(value).replaceAll(" ");
        cleaned = PS_ARTIFACT_SRC_PATTERN.matcher(cleaned).replaceAll(" ");
        cleaned = PS_ARTIFACT_HREF_FRAGMENT_PATTERN.matcher(cleaned).replaceAll(" ");
        cleaned = PS_ARTIFACT_SRC_FRAGMENT_PATTERN.matcher(cleaned).replaceAll(" ");
        return cleaned.replaceAll("\\s{2,}", " ").trim();
    }

    private String extractFirstSentence(String text) {
        if (isBlank(text)) {
            return "";
        }
        String normalized = text.trim();
        int bestIndex = -1;
        char[] punctuation = new char[]{'。', '！', '？', '.', '!', '?', ';', '；'};
        for (char c : punctuation) {
            int idx = normalized.indexOf(c);
            if (idx >= 0 && (bestIndex < 0 || idx < bestIndex)) {
                bestIndex = idx;
            }
        }
        if (bestIndex >= 0) {
            return normalized.substring(0, bestIndex + 1).trim();
        }
        return normalized.length() > 120 ? normalized.substring(0, 120).trim() + "..." : normalized;
    }

    private String escapeHtml(String value) {
        if (value == null) {
            return "";
        }
        return value
            .replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
            .replace("'", "&#39;");
    }

    private String firstNonBlank(String... values) {
        if (values == null) {
            return null;
        }
        for (String value : values) {
            if (!isBlank(value)) {
                return value;
            }
        }
        return null;
    }

    private String limitOrDefault(String value, String defaultValue, int maxLen) {
        String useValue = isBlank(value) ? defaultValue : value.trim();
        if (useValue == null) {
            return null;
        }
        if (useValue.length() <= maxLen) {
            return useValue;
        }
        return useValue.substring(0, maxLen);
    }

    private String defaultIfBlank(String value, String defaultValue) {
        return isBlank(value) ? defaultValue : value.trim();
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private void sanitizePage(PageUtils page, boolean listMode) {
        if (page == null || page.getList() == null) {
            return;
        }
        List<?> rows = page.getList();
        for (Object row : rows) {
            if (row instanceof NewsEntity) {
                sanitizeNews((NewsEntity) row, listMode);
            }
        }
    }
}
