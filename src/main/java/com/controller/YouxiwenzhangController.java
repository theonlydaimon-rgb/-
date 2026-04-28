package com.controller;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.annotation.IgnoreAuth;
import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.mapper.Wrapper;
import com.baomidou.mybatisplus.toolkit.IdWorker;
import com.entity.StoreupEntity;
import com.entity.TokenEntity;
import com.entity.YouxikuEntity;
import com.entity.YouxiwenzhangEntity;
import com.entity.view.YouxiwenzhangView;
import com.service.DiscussyouxiwenzhangService;
import com.service.RemenbangdanService;
import com.service.StoreupService;
import com.service.TokenService;
import com.service.UsertaskService;
import com.service.YouxikuService;
import com.service.YouxiwenzhangService;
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
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@RestController
@RequestMapping("/youxiwenzhang")
public class YouxiwenzhangController {
    private static final String DEFAULT_GAME_COVER = "upload/youxiwenzhang_youxifengmian1.jpg";
    private static final String GAME_LIBRARY_IMAGE_DIR = "upload/game-library";
    private static final int COVER_MAX_LEN = 200;
    private static final int SOURCE_SITE_MAX_LEN = 200;
    private static final int SOURCE_URL_MAX_LEN = 500;
    private static final int SYNC_HTTP_CONNECT_TIMEOUT_MS = 2500;
    private static final int SYNC_HTTP_READ_TIMEOUT_MS = 5000;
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
    private YouxiwenzhangService youxiwenzhangService;
    @Autowired
    private YouxikuService youxikuService;
    @Autowired
    private StoreupService storeupService;
    @Autowired
    private DiscussyouxiwenzhangService discussyouxiwenzhangService;
    @Autowired
    private RemenbangdanService remenbangdanService;
    @Autowired
    private UsertaskService usertaskService;
    @Autowired
    private TokenService tokenService;

    @RequestMapping("/page")
    public R page(@RequestParam Map<String, Object> params, YouxiwenzhangEntity youxiwenzhang, HttpServletRequest request) {
        Object tableName = request.getSession().getAttribute("tableName");
        if (tableName != null && "yonghu".equals(tableName.toString())) {
            youxiwenzhang.setYonghuming(String.valueOf(request.getSession().getAttribute("username")));
        }
        EntityWrapper<YouxiwenzhangEntity> ew = new EntityWrapper<YouxiwenzhangEntity>();
        PageUtils page = youxiwenzhangService.queryPage(params, MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, youxiwenzhang), params), params));
        localizePage(page);
        return R.ok().put("data", page);
    }

    @IgnoreAuth
    @RequestMapping("/list")
    public R list(@RequestParam Map<String, Object> params, YouxiwenzhangEntity youxiwenzhang, HttpServletRequest request) {
        applyDefaultSort(params);
        EntityWrapper<YouxiwenzhangEntity> ew = new EntityWrapper<YouxiwenzhangEntity>();
        PageUtils page = youxiwenzhangService.queryPage(params, MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, youxiwenzhang), params), params));
        localizePage(page);
        return R.ok().put("data", page);
    }

    @IgnoreAuth
    @RequestMapping("/feed")
    public R feed(@RequestParam Map<String, Object> params, YouxiwenzhangEntity youxiwenzhang) {
        applyDefaultSort(params);
        EntityWrapper<YouxiwenzhangEntity> ew = new EntityWrapper<YouxiwenzhangEntity>();
        PageUtils page = youxiwenzhangService.queryPage(params, MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, youxiwenzhang), params), params));
        List<?> rawList = page.getList();
        List<Map<String, Object>> feedList = new ArrayList<Map<String, Object>>();
        for (Object item : rawList) {
            YouxiwenzhangEntity entity = (YouxiwenzhangEntity) item;
            sanitizeArticle(entity);
            Map<String, Object> map = new HashMap<String, Object>();
            map.put("id", entity.getId() == null ? "" : String.valueOf(entity.getId()));
            map.put("youximingcheng", entity.getYouximingcheng());
            map.put("youxileixing", entity.getYouxileixing());
            map.put("youxifengmian", entity.getYouxifengmian());
            map.put("nicheng", entity.getNicheng());
            map.put("fabushijian", entity.getFabushijian());
            map.put("thumbsupnum", entity.getThumbsupnum());
            map.put("score", entity.getScore());
            map.put("scorenum", entity.getScorenum());
            map.put("laiyuanwangzhan", entity.getLaiyuanwangzhan());
            map.put("laiyuanlianjie", entity.getLaiyuanlianjie());
            map.put("commentnum", discussyouxiwenzhangService.selectCount(new EntityWrapper<com.entity.DiscussyouxiwenzhangEntity>().eq("refid", entity.getId())));
            map.put("preview", buildPreview(entity.getYouxigonglve()));
            feedList.add(map);
        }
        page.setList(feedList);
        return R.ok().put("data", page);
    }

    @IgnoreAuth
    @RequestMapping("/gameSummary")
    public R gameSummary(@RequestParam Map<String, Object> params, YouxiwenzhangEntity youxiwenzhang) {
        Map<String, Object> summary = new HashMap<String, Object>();
        summary.put("articleCount", 0);
        summary.put("commentCount", 0);
        summary.put("avgScore", 0D);
        summary.put("scoreUserCount", 0);
        summary.put("thumbsupTotal", 0);
        summary.put("recentClickTotal", 0);
        summary.put("lastPublishTime", "");
        if (isBlank(youxiwenzhang.getYouximingcheng())) {
            return R.ok().put("data", summary);
        }

        EntityWrapper<YouxiwenzhangEntity> wrapper = new EntityWrapper<YouxiwenzhangEntity>();
        wrapper.eq("youximingcheng", youxiwenzhang.getYouximingcheng());
        if (!isBlank(youxiwenzhang.getYouxileixing())) {
            wrapper.eq("youxileixing", youxiwenzhang.getYouxileixing());
        }
        List<YouxiwenzhangEntity> articles = youxiwenzhangService.selectList(wrapper);
        if (articles == null || articles.isEmpty()) {
            return R.ok().put("data", summary);
        }

        int commentCount = 0;
        int scoreUserCount = 0;
        double scoreSum = 0D;
        int thumbsupTotal = 0;
        int recentClickTotal = 0;
        Date lastPublishTime = null;
        for (YouxiwenzhangEntity article : articles) {
            if (article == null) {
                continue;
            }
            if (article.getId() != null) {
                commentCount += discussyouxiwenzhangService.selectCount(new EntityWrapper<com.entity.DiscussyouxiwenzhangEntity>().eq("refid", article.getId()));
            }
            thumbsupTotal += article.getThumbsupnum() == null ? 0 : article.getThumbsupnum();
            recentClickTotal += article.getRecentclicknum() == null ? 0 : article.getRecentclicknum();
            double score = article.getScore() == null ? 0D : article.getScore();
            int scoreNum = article.getScorenum() == null ? 0 : article.getScorenum();
            if (scoreNum > 0) {
                scoreSum += score * scoreNum;
                scoreUserCount += scoreNum;
            } else if (score > 0) {
                scoreSum += score;
                scoreUserCount++;
            }
            Date publishTime = article.getFabushijian();
            if (publishTime != null && (lastPublishTime == null || publishTime.after(lastPublishTime))) {
                lastPublishTime = publishTime;
            }
        }
        summary.put("articleCount", articles.size());
        summary.put("commentCount", commentCount);
        summary.put("avgScore", scoreUserCount > 0 ? Math.round((scoreSum / scoreUserCount) * 10D) / 10D : 0D);
        summary.put("scoreUserCount", scoreUserCount);
        summary.put("thumbsupTotal", thumbsupTotal);
        summary.put("recentClickTotal", recentClickTotal);
        summary.put("lastPublishTime", lastPublishTime == null ? "" : new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(lastPublishTime));
        return R.ok().put("data", summary);
    }

    @RequestMapping("/lists")
    public R lists(YouxiwenzhangEntity youxiwenzhang) {
        EntityWrapper<YouxiwenzhangEntity> ew = new EntityWrapper<YouxiwenzhangEntity>();
        ew.allEq(MPUtil.allEQMapPre(youxiwenzhang, "youxiwenzhang"));
        return R.ok().put("data", youxiwenzhangService.selectListView(ew));
    }

    @RequestMapping("/query")
    public R query(YouxiwenzhangEntity youxiwenzhang) {
        EntityWrapper<YouxiwenzhangEntity> ew = new EntityWrapper<YouxiwenzhangEntity>();
        ew.allEq(MPUtil.allEQMapPre(youxiwenzhang, "youxiwenzhang"));
        YouxiwenzhangView view = youxiwenzhangService.selectView(ew);
        return R.ok().put("data", view);
    }

    @RequestMapping("/info/{id}")
    public R info(@PathVariable("id") Long id, HttpServletRequest request) {
        YouxiwenzhangEntity entity = youxiwenzhangService.selectById(id);
        hydrateArticleContentFromSource(entity);
        increaseRecentClick(entity);
        usertaskService.completeTaskByAction(resolveActionUserId(request), "browse_article");
        sanitizeArticle(entity);
        return R.ok().put("data", entity);
    }

    @IgnoreAuth
    @RequestMapping("/detail/{id}")
    public R detail(@PathVariable("id") Long id,
                    @RequestParam(required = false) String gameName,
                    HttpServletRequest request) {
        YouxiwenzhangEntity entity = youxiwenzhangService.selectById(id);
        if (entity == null && !isBlank(gameName)) {
            String localizedGameName = ContentLocalizationUtils.localizeGameName(gameName);
            EntityWrapper<YouxiwenzhangEntity> byNameWrapper = new EntityWrapper<YouxiwenzhangEntity>();
            byNameWrapper.eq("youximingcheng", localizedGameName).orderBy("fabushijian", false).last("limit 1");
            List<YouxiwenzhangEntity> byNameList = youxiwenzhangService.selectList(byNameWrapper);
            if (byNameList != null && !byNameList.isEmpty()) {
                entity = byNameList.get(0);
            } else {
                EntityWrapper<YouxiwenzhangEntity> fuzzyWrapper = new EntityWrapper<YouxiwenzhangEntity>();
                fuzzyWrapper.like("youximingcheng", localizedGameName).orderBy("fabushijian", false).last("limit 1");
                List<YouxiwenzhangEntity> fuzzyList = youxiwenzhangService.selectList(fuzzyWrapper);
                if (fuzzyList != null && !fuzzyList.isEmpty()) {
                    entity = fuzzyList.get(0);
                }
            }
        }
        if (entity == null) {
            return R.error("record not found");
        }
        hydrateArticleContentFromSource(entity);
        increaseRecentClick(entity);
        usertaskService.completeTaskByAction(resolveActionUserId(request), "browse_article");
        sanitizeArticle(entity);
        return R.ok().put("data", entity);
    }

    @IgnoreAuth
    @RequestMapping("/interaction/{id}")
    public R interaction(@PathVariable("id") Long id, HttpServletRequest request) {
        Map<String, Object> data = new HashMap<String, Object>();
        data.put("liked", false);
        data.put("disliked", false);
        data.put("collected", false);
        if (id == null) {
            return R.ok().put("data", data);
        }
        Long userId = resolveActionUserId(request);
        if (userId == null) {
            return R.ok().put("data", data);
        }
        List<StoreupEntity> list = findArticleStoreups(userId, id);
        for (StoreupEntity item : list) {
            String itemType = normalizeStoreupType(item == null ? null : item.getType());
            if ("21".equals(itemType)) {
                data.put("liked", true);
            } else if ("22".equals(itemType)) {
                data.put("disliked", true);
            } else if ("1".equals(itemType)) {
                data.put("collected", true);
            }
        }
        return R.ok().put("data", data);
    }

    @RequestMapping("/thumbsup/{id}")
    public R vote(@PathVariable("id") Long id, String type, HttpServletRequest request) {
        YouxiwenzhangEntity entity = youxiwenzhangService.selectById(id);
        if (entity == null) {
            return R.error("record not found");
        }
        Long userId = resolveActionUserId(request);
        if (userId == null) {
            return R.error("please login first");
        }
        String targetType = resolveVoteStoreupType(type);
        if (targetType == null) {
            return R.error("invalid vote type");
        }
        StoreupEntity exists = findArticleStoreupByType(userId, id, targetType);
        if (exists != null) {
            return R.error("already voted");
        }

        String oppositeType = "21".equals(targetType) ? "22" : "21";
        StoreupEntity opposite = findArticleStoreupByType(userId, id, oppositeType);
        if (opposite != null && opposite.getId() != null) {
            storeupService.deleteById(opposite.getId());
            if ("21".equals(oppositeType)) {
                entity.setThumbsupnum(safeDecrease(entity.getThumbsupnum()));
            } else {
                entity.setCrazilynum(safeDecrease(entity.getCrazilynum()));
            }
        }

        storeupService.insert(buildArticleStoreup(entity, userId, targetType));
        if ("21".equals(targetType)) {
            entity.setThumbsupnum((entity.getThumbsupnum() == null ? 0 : entity.getThumbsupnum()) + 1);
            usertaskService.completeTaskByAction(userId, "like_article");
        } else {
            entity.setCrazilynum((entity.getCrazilynum() == null ? 0 : entity.getCrazilynum()) + 1);
        }
        youxiwenzhangService.updateById(entity);
        remenbangdanService.updateHotRanking();
        return R.ok();
    }

    @RequestMapping("/unthumbsup/{id}")
    public R unvote(@PathVariable("id") Long id, String type, HttpServletRequest request) {
        YouxiwenzhangEntity entity = youxiwenzhangService.selectById(id);
        if (entity == null) {
            return R.error("record not found");
        }
        Long userId = resolveActionUserId(request);
        if (userId == null) {
            return R.error("please login first");
        }
        String targetType = resolveVoteStoreupType(type);
        if (targetType == null) {
            return R.error("invalid vote type");
        }
        StoreupEntity exists = findArticleStoreupByType(userId, id, targetType);
        if (exists == null || exists.getId() == null) {
            return R.error("vote not found");
        }
        storeupService.deleteById(exists.getId());
        if ("21".equals(targetType)) {
            entity.setThumbsupnum(safeDecrease(entity.getThumbsupnum()));
        } else {
            entity.setCrazilynum(safeDecrease(entity.getCrazilynum()));
        }
        youxiwenzhangService.updateById(entity);
        remenbangdanService.updateHotRanking();
        return R.ok();
    }

    @RequestMapping("/collect/{id}")
    public R collect(@PathVariable("id") Long id, HttpServletRequest request) {
        YouxiwenzhangEntity entity = youxiwenzhangService.selectById(id);
        if (entity == null) {
            return R.error("record not found");
        }
        Long userId = resolveActionUserId(request);
        if (userId == null) {
            return R.error("please login first");
        }
        StoreupEntity exists = findArticleStoreupByType(userId, id, "1");
        if (exists != null) {
            return R.error("already collected");
        }
        storeupService.insert(buildArticleStoreup(entity, userId, "1"));
        entity.setCollectnum((entity.getCollectnum() == null ? 0 : entity.getCollectnum()) + 1);
        youxiwenzhangService.updateById(entity);
        usertaskService.completeTaskByAction(userId, "collect_article");
        remenbangdanService.updateHotRanking();
        return R.ok();
    }

    @RequestMapping("/uncollect/{id}")
    public R uncollect(@PathVariable("id") Long id, HttpServletRequest request) {
        YouxiwenzhangEntity entity = youxiwenzhangService.selectById(id);
        if (entity == null) {
            return R.error("record not found");
        }
        Long userId = resolveActionUserId(request);
        if (userId == null) {
            return R.error("please login first");
        }
        StoreupEntity exists = findArticleStoreupByType(userId, id, "1");
        if (exists == null || exists.getId() == null) {
            return R.error("collect not found");
        }
        storeupService.deleteById(exists.getId());
        entity.setCollectnum(safeDecrease(entity.getCollectnum()));
        youxiwenzhangService.updateById(entity);
        remenbangdanService.updateHotRanking();
        return R.ok();
    }

    @RequestMapping("/save")
    public R save(@RequestBody YouxiwenzhangEntity youxiwenzhang, HttpServletRequest request) {
        youxiwenzhang.setId(IdWorker.getId());
        if (youxiwenzhang.getRecentclicknum() == null) {
            youxiwenzhang.setRecentclicknum(0);
        }
        if (youxiwenzhang.getScore() == null) {
            youxiwenzhang.setScore(0D);
        }
        if (youxiwenzhang.getScorenum() == null) {
            youxiwenzhang.setScorenum(0);
        }
        sanitizeArticle(youxiwenzhang);
        youxiwenzhangService.insert(youxiwenzhang);
        return R.ok();
    }

    @RequestMapping("/add")
    public R add(@RequestBody YouxiwenzhangEntity youxiwenzhang, HttpServletRequest request) {
        return save(youxiwenzhang, request);
    }

    @RequestMapping("/update")
    public R update(@RequestBody YouxiwenzhangEntity youxiwenzhang, HttpServletRequest request) {
        sanitizeArticle(youxiwenzhang);
        youxiwenzhangService.updateById(youxiwenzhang);
        return R.ok();
    }

    @RequestMapping("/delete")
    public R delete(@RequestBody Long[] ids) {
        youxiwenzhangService.deleteBatchIds(Arrays.asList(ids));
        return R.ok();
    }

    @IgnoreAuth
    @RequestMapping("/fetchFromApi")
    public R fetchFromApi(@RequestParam String apiUrl,
                          @RequestParam(required = false) String listPath,
                          @RequestParam(required = false) String gameNameField,
                          @RequestParam(required = false) String typeField,
                          @RequestParam(required = false) String fixedGameName,
                          @RequestParam(required = false) String fixedType,
                          @RequestParam(required = false) String contentField,
                          @RequestParam(required = false) String coverField,
                          @RequestParam(required = false) String authorField,
                          @RequestParam(required = false) String sourceSite,
                          @RequestParam(required = false) String sourceField) {
        String response = HttpClientUtils.doGet(apiUrl);
        if (isBlank(response)) {
            return R.error("fetch failed: empty response");
        }
        JSONArray array = parseArrayResponse(response, listPath);
        if (array == null) {
            return R.error("fetch failed: listPath not matched");
        }
        int success = 0;
        for (int i = 0; i < array.size(); i++) {
            JSONObject item = array.getJSONObject(i);
            String gameName = firstNonBlank(value(item, gameNameField, "youximingcheng"), fixedGameName);
            if (isBlank(gameName)) {
                continue;
            }
            gameName = ContentLocalizationUtils.localizeGameName(gameName);
            String content = stripKnownImportArtifacts(
                ContentLocalizationUtils.localizeText(firstNonBlank(value(item, contentField, "youxigonglve"), value(item, "content", "description"), gameName))
            );
            YouxiwenzhangEntity exists = youxiwenzhangService.selectOne(new EntityWrapper<YouxiwenzhangEntity>().eq("youximingcheng", gameName).eq("youxigonglve", content).last("limit 1"));
            if (exists != null) {
                continue;
            }
            YouxiwenzhangEntity entity = createArticleSkeleton(gameName);
            entity.setYouxileixing(ContentLocalizationUtils.localizeGameType(firstNonBlank(value(item, typeField, "youxileixing"), fixedType, "unclassified")));
            String cover = firstNonBlank(value(item, coverField, "youxifengmian"), DEFAULT_GAME_COVER);
            entity.setYouxifengmian(limitOrDefault(ImageLocalStorageUtils.localizeImage(cover, GAME_LIBRARY_IMAGE_DIR, "article_import_" + entity.getId(), DEFAULT_GAME_COVER), DEFAULT_GAME_COVER, COVER_MAX_LEN));
            entity.setBiaoqian(ContentLocalizationUtils.localizeTag(firstNonBlank(value(item, "biaoqian", "tag"), "external")));
            entity.setFaxingshang(ContentLocalizationUtils.localizePublisher(value(item, "faxingshang", "publisher")));
            entity.setYouxigonglve(content);
            entity.setNicheng(ContentLocalizationUtils.localizeAuthor(firstNonBlank(value(item, authorField, "nicheng"), "external author")));
            entity.setYonghuming(ContentLocalizationUtils.localizeUsername(firstNonBlank(value(item, "yonghuming", "username"), "crawler")));
            entity.setLaiyuanwangzhan(ContentLocalizationUtils.localizeSourceSite(firstNonBlank(sourceSite, "external site")));
            entity.setLaiyuanlianjie(limitOrDefault(firstNonBlank(value(item, sourceField, "url"), apiUrl), apiUrl, SOURCE_URL_MAX_LEN));
            sanitizeArticle(entity);
            youxiwenzhangService.insert(entity);
            success++;
        }
        if (success > 0) {
            remenbangdanService.updateHotRanking();
        }
        return R.ok().put("count", success);
    }

    @IgnoreAuth
    @RequestMapping("/syncFromGameLibrary")
    public R syncFromGameLibrary(@RequestParam(required = false, defaultValue = "1") Integer minArticlesPerGame,
                                 @RequestParam(required = false, defaultValue = "50") Integer limit,
                                 @RequestParam(required = false, defaultValue = "true") Boolean fetchExternal) {
        int minCount = minArticlesPerGame == null || minArticlesPerGame < 1 ? 1 : minArticlesPerGame;
        int batchLimit = limit == null || limit < 1 ? 50 : limit;
        List<YouxikuEntity> allGames = youxikuService.selectList(new EntityWrapper<YouxikuEntity>().orderBy("id", true));
        int created = 0;
        int checked = 0;
        for (YouxikuEntity game : allGames) {
            if (game == null || isBlank(game.getYouximingcheng()) || checked >= batchLimit) {
                continue;
            }
            int count = youxiwenzhangService.selectCount(new EntityWrapper<YouxiwenzhangEntity>().eq("youximingcheng", game.getYouximingcheng()));
            if (count >= minCount) {
                continue;
            }
            checked++;
            ExternalArticleData external = Boolean.TRUE.equals(fetchExternal) ? buildExternalArticle(game) : buildFallbackArticle(game);
            if (external == null || isBlank(external.getContent())) {
                continue;
            }
            YouxiwenzhangEntity entity = createArticleSkeleton(ContentLocalizationUtils.localizeGameName(game.getYouximingcheng()));
            entity.setYouxileixing(ContentLocalizationUtils.localizeGameType(firstNonBlank(game.getYouxileixing(), "unclassified")));
            String sourceCover = firstNonBlank(external.getCover(), game.getFengmian(), DEFAULT_GAME_COVER);
            entity.setYouxifengmian(limitOrDefault(ImageLocalStorageUtils.localizeImage(sourceCover, GAME_LIBRARY_IMAGE_DIR, "article_sync_" + game.getId(), DEFAULT_GAME_COVER), DEFAULT_GAME_COVER, COVER_MAX_LEN));
            entity.setBiaoqian(ContentLocalizationUtils.localizeTag("external"));
            entity.setFaxingshang(ContentLocalizationUtils.localizePublisher(firstNonBlank(game.getChangshang(), "unknown publisher")));
            entity.setYouxigonglve(ContentLocalizationUtils.localizeText(external.getContent()));
            entity.setNicheng(ContentLocalizationUtils.localizeAuthor(firstNonBlank(external.getAuthor(), "auto-sync")));
            entity.setYonghuming(ContentLocalizationUtils.localizeUsername("crawler"));
            entity.setShhf(ContentLocalizationUtils.localizeText("auto-sync from external source"));
            entity.setLaiyuanwangzhan(limitOrDefault(ContentLocalizationUtils.localizeSourceSite(firstNonBlank(external.getSourceSite(), game.getSourceSite(), "external site")), "external site", SOURCE_SITE_MAX_LEN));
            entity.setLaiyuanlianjie(limitOrDefault(firstNonBlank(external.getSourceUrl(), game.getSourceUrl(), ""), "", SOURCE_URL_MAX_LEN));
            sanitizeArticle(entity);
            youxiwenzhangService.insert(entity);
            created++;
        }
        if (created > 0) {
            remenbangdanService.updateHotRanking();
        }
        return R.ok().put("count", created).put("totalGames", allGames.size()).put("batchSize", checked);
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
        Wrapper<YouxiwenzhangEntity> wrapper = new EntityWrapper<YouxiwenzhangEntity>();
        if (map.get("remindstart") != null) {
            wrapper.ge(columnName, map.get("remindstart"));
        }
        if (map.get("remindend") != null) {
            wrapper.le(columnName, map.get("remindend"));
        }
        Object tableName = request.getSession().getAttribute("tableName");
        if (tableName != null && "yonghu".equals(tableName.toString())) {
            wrapper.eq("yonghuming", String.valueOf(request.getSession().getAttribute("username")));
        }
        return R.ok().put("count", youxiwenzhangService.selectCount(wrapper));
    }

    @IgnoreAuth
    @RequestMapping("/autoSort")
    public R autoSort(@RequestParam Map<String, Object> params, YouxiwenzhangEntity youxiwenzhang, HttpServletRequest request, String pre) {
        params.put("sort", "clicktime");
        params.put("order", "desc");
        return list(params, youxiwenzhang, request);
    }

    @RequestMapping("/autoSort2")
    public R autoSort2(@RequestParam Map<String, Object> params, YouxiwenzhangEntity youxiwenzhang, HttpServletRequest request) {
        Object userId = request.getSession().getAttribute("userId");
        if (userId == null) {
            return list(params, youxiwenzhang, request);
        }
        List<StoreupEntity> storeups = storeupService.selectList(new EntityWrapper<StoreupEntity>().eq("type", 1).eq("userid", userId).eq("tablename", "youxiwenzhang").orderBy("addtime", false));
        List<YouxiwenzhangEntity> recommendList = new ArrayList<YouxiwenzhangEntity>();
        for (StoreupEntity storeup : storeups) {
            recommendList.addAll(youxiwenzhangService.selectList(new EntityWrapper<YouxiwenzhangEntity>().eq("youxileixing", storeup.getInteltype())));
        }
        for (YouxiwenzhangEntity item : recommendList) {
            sanitizeArticle(item);
        }
        PageUtils page = new PageUtils(new ArrayList<YouxiwenzhangEntity>(), recommendList.size(), recommendList.size(), 1);
        page.setList(recommendList);
        return R.ok().put("data", page);
    }

    private void hydrateArticleContentFromSource(YouxiwenzhangEntity entity) {
        if (entity == null || !shouldFetchArticleContent(entity)) {
            return;
        }
        ExternalArticleData original = fetchOriginalArticleContent(entity);
        if (original == null || isBlank(original.getContent())) {
            return;
        }
        entity.setYouxigonglve(stripKnownImportArtifacts(ContentLocalizationUtils.localizeText(original.getContent())));
        if (isBlank(entity.getLaiyuanwangzhan())) {
            entity.setLaiyuanwangzhan(limitOrDefault(original.getSourceSite(), "external source", SOURCE_SITE_MAX_LEN));
        }
        youxiwenzhangService.updateById(entity);
    }

    private boolean shouldFetchArticleContent(YouxiwenzhangEntity entity) {
        if (entity == null || isBlank(entity.getLaiyuanlianjie())) {
            return false;
        }
        String content = normalizeText(entity.getYouxigonglve());
        if (isBlank(content) || content.length() < 80) {
            return true;
        }
        String gameName = normalizeText(entity.getYouximingcheng());
        return !isBlank(gameName) && content.equalsIgnoreCase(gameName);
    }

    private ExternalArticleData fetchOriginalArticleContent(YouxiwenzhangEntity entity) {
        String sourceUrl = entity.getLaiyuanlianjie();
        if (isBlank(sourceUrl) || !(sourceUrl.startsWith("http://") || sourceUrl.startsWith("https://"))) {
            return null;
        }
        String html = HttpClientUtils.doGet(sourceUrl, SYNC_HTTP_CONNECT_TIMEOUT_MS, SYNC_HTTP_READ_TIMEOUT_MS);
        if (isBlank(html)) {
            return null;
        }
        String title = firstNonBlank(
            normalizeText(findRegexGroup(html, "<h1[^>]*>(.*?)</h1>", 1)),
            normalizeText(findRegexGroup(html, "<meta[^>]*property=[\"']og:title[\"'][^>]*content=[\"']([^\"']+)[\"'][^>]*>", 1)),
            normalizeText(findRegexGroup(html, "<title[^>]*>(.*?)</title>", 1)),
            entity.getYouximingcheng()
        );
        String bodyHtml = extractArticleBodyHtml(html);
        if (isBlank(bodyHtml)) {
            String description = firstNonBlank(
                normalizeText(findRegexGroup(html, "<meta[^>]*name=[\"']description[\"'][^>]*content=[\"']([^\"']+)[\"'][^>]*>", 1)),
                normalizeText(findRegexGroup(html, "<meta[^>]*property=[\"']og:description[\"'][^>]*content=[\"']([^\"']+)[\"'][^>]*>", 1))
            );
            if (isBlank(description)) {
                return null;
            }
            bodyHtml = "<p>" + escapeHtml(description) + "</p>";
        }
        ExternalArticleData data = new ExternalArticleData();
        data.setOrigin("original-page");
        data.setSourceSite(firstNonBlank(entity.getLaiyuanwangzhan(), parseHost(sourceUrl), "external source"));
        data.setSourceUrl(sourceUrl);
        data.setAuthor(firstNonBlank(entity.getNicheng(), "external author"));
        data.setContent("<h2>" + escapeHtml(title) + "</h2>" + bodyHtml);
        return data;
    }

    private String extractArticleBodyHtml(String html) {
        String[] patterns = new String[]{
            "<article[^>]*>(.*?)</article>",
            "<main[^>]*>(.*?)</main>",
            "<div[^>]+class=[\"'][^\"']*(article|post|content|entry|detail)[^\"']*[\"'][^>]*>(.*?)</div>"
        };
        String best = "";
        for (String pattern : patterns) {
            Matcher matcher = Pattern.compile(pattern, Pattern.CASE_INSENSITIVE | Pattern.DOTALL).matcher(html);
            while (matcher.find()) {
                String candidate = cleanupArticleHtml(matcher.group(matcher.groupCount()));
                if (visibleTextLength(candidate) > visibleTextLength(best)) {
                    best = candidate;
                }
            }
        }
        if (visibleTextLength(best) < 80) {
            best = buildParagraphsFromHtml(html);
        }
        return visibleTextLength(best) < 40 ? null : best;
    }

    private String cleanupArticleHtml(String html) {
        if (html == null) {
            return null;
        }
        String cleaned = html
            .replaceAll("(?is)<script[^>]*>.*?</script>", "")
            .replaceAll("(?is)<style[^>]*>.*?</style>", "")
            .replaceAll("(?is)<iframe[^>]*>.*?</iframe>", "")
            .replaceAll("(?is)<nav[^>]*>.*?</nav>", "")
            .replaceAll("(?is)<form[^>]*>.*?</form>", "")
            .replaceAll("(?is)<button[^>]*>.*?</button>", "")
            .replaceAll("(?is)\\s(on[a-z]+|style|class|id)=[\"'][^\"']*[\"']", "")
            .replaceAll("(?is)<(?!/?(p|br|h1|h2|h3|h4|ul|ol|li|strong|b|em|i|blockquote|pre|code|img|a)\\b)[^>]+>", " ");
        cleaned = cleaned.replaceAll("(?is)<a\\s+([^>]*href=[\"'][^\"']+[\"'][^>]*)>", "<a $1 target=\"_blank\" rel=\"noopener noreferrer\">");
        cleaned = cleaned.replaceAll("(?is)<img\\s+([^>]*src=[\"'][^\"']+[\"'][^>]*)>", "<img $1>");
        return cleaned.replaceAll("\\s+", " ").trim();
    }

    private String buildParagraphsFromHtml(String html) {
        String cleaned = html
            .replaceAll("(?is)<script[^>]*>.*?</script>", " ")
            .replaceAll("(?is)<style[^>]*>.*?</style>", " ")
            .replaceAll("(?is)<[^>]+>", "\n");
        String[] parts = normalizeText(cleaned).split("(?<=[.!?。！？])\\s+|\\n+");
        StringBuilder body = new StringBuilder();
        for (String part : parts) {
            String text = normalizeText(part);
            if (isBlank(text) || text.length() < 20) {
                continue;
            }
            body.append("<p>").append(escapeHtml(text)).append("</p>");
            if (body.length() > 12000) {
                break;
            }
        }
        return body.toString();
    }

    private ExternalArticleData buildExternalArticle(YouxikuEntity game) {
        ExternalArticleData sourcePage = fetchSourcePageSummary(game);
        if (sourcePage != null && !isBlank(sourcePage.getContent())) {
            return sourcePage;
        }
        return buildFallbackArticle(game);
    }

    private ExternalArticleData fetchSourcePageSummary(YouxikuEntity game) {
        if (game == null || isBlank(game.getSourceUrl())) {
            return null;
        }
        YouxiwenzhangEntity temp = new YouxiwenzhangEntity();
        temp.setYouximingcheng(game.getYouximingcheng());
        temp.setNicheng(game.getSourceSite());
        temp.setLaiyuanwangzhan(game.getSourceSite());
        temp.setLaiyuanlianjie(game.getSourceUrl());
        ExternalArticleData data = fetchOriginalArticleContent(temp);
        if (data != null) {
            data.setCover(game.getFengmian());
        }
        return data;
    }

    private ExternalArticleData buildFallbackArticle(YouxikuEntity game) {
        if (game == null || isBlank(game.getYouximingcheng())) {
            return null;
        }
        StringBuilder content = new StringBuilder();
        content.append("<p><strong>").append(escapeHtml(ContentLocalizationUtils.localizeGameName(game.getYouximingcheng()))).append("</strong></p>");
        if (!isBlank(game.getJianjie())) {
            content.append("<p>").append(escapeHtml(ContentLocalizationUtils.localizeText(normalizeText(game.getJianjie())))).append("</p>");
        }
        if (!isBlank(game.getSourceUrl())) {
            content.append("<p>Source: <a href=\"").append(escapeHtml(game.getSourceUrl())).append("\" target=\"_blank\" rel=\"noopener noreferrer\">")
                .append(escapeHtml(firstNonBlank(game.getSourceSite(), game.getSourceUrl()))).append("</a></p>");
        }
        ExternalArticleData data = new ExternalArticleData();
        data.setOrigin("fallback");
        data.setSourceSite(firstNonBlank(game.getSourceSite(), "external source"));
        data.setSourceUrl(game.getSourceUrl());
        data.setCover(game.getFengmian());
        data.setAuthor("auto-sync");
        data.setContent(content.toString());
        return data;
    }

    private YouxiwenzhangEntity createArticleSkeleton(String gameName) {
        YouxiwenzhangEntity entity = new YouxiwenzhangEntity();
        entity.setId(IdWorker.getId());
        entity.setYouximingcheng(gameName);
        entity.setFabushijian(new Date());
        entity.setSfsh("yes");
        entity.setThumbsupnum(0);
        entity.setCrazilynum(0);
        entity.setCollectnum(0);
        entity.setScore(0D);
        entity.setScorenum(0);
        entity.setRecentclicknum(0);
        return entity;
    }

    private void increaseRecentClick(YouxiwenzhangEntity entity) {
        if (entity == null) {
            return;
        }
        entity.setClicktime(new Date());
        entity.setRecentclicknum((entity.getRecentclicknum() == null ? 0 : entity.getRecentclicknum()) + 1);
        youxiwenzhangService.updateById(entity);
        remenbangdanService.updateHotRanking();
    }

    private Long resolveActionUserId(HttpServletRequest request) {
        Long sessionUserId = parseSessionUserId(request == null || request.getSession() == null ? null : request.getSession().getAttribute("userId"));
        if (sessionUserId != null) {
            return sessionUserId;
        }
        if (request == null) {
            return null;
        }
        String token = request.getHeader("Token");
        if (isBlank(token)) {
            return null;
        }
        TokenEntity tokenEntity = tokenService.getTokenEntity(token);
        return tokenEntity == null ? null : tokenEntity.getUserid();
    }

    private Long parseSessionUserId(Object userIdObj) {
        if (userIdObj == null) {
            return null;
        }
        if (userIdObj instanceof Number) {
            return ((Number) userIdObj).longValue();
        }
        try {
            return Long.valueOf(String.valueOf(userIdObj));
        } catch (Exception e) {
            return null;
        }
    }

    private String resolveVoteStoreupType(String voteType) {
        if ("1".equals(voteType)) {
            return "21";
        }
        if ("2".equals(voteType)) {
            return "22";
        }
        return null;
    }

    private String normalizeStoreupType(String type) {
        return isBlank(type) ? "1" : type.trim();
    }

    private int safeDecrease(Integer value) {
        int current = value == null ? 0 : value;
        return current <= 0 ? 0 : current - 1;
    }

    private List<StoreupEntity> findArticleStoreups(Long userId, Long articleId) {
        if (userId == null || articleId == null) {
            return new ArrayList<StoreupEntity>();
        }
        return storeupService.selectList(
            new EntityWrapper<StoreupEntity>()
                .eq("userid", userId)
                .eq("tablename", "youxiwenzhang")
                .eq("refid", articleId)
                .orderBy("addtime", false)
        );
    }

    private StoreupEntity findArticleStoreupByType(Long userId, Long articleId, String targetType) {
        String expectedType = normalizeStoreupType(targetType);
        List<StoreupEntity> list = findArticleStoreups(userId, articleId);
        for (StoreupEntity item : list) {
            if (item == null) {
                continue;
            }
            if (expectedType.equals(normalizeStoreupType(item.getType()))) {
                return item;
            }
        }
        return null;
    }

    private StoreupEntity buildArticleStoreup(YouxiwenzhangEntity article, Long userId, String type) {
        StoreupEntity storeup = new StoreupEntity();
        storeup.setId(IdWorker.getId());
        storeup.setUserid(userId);
        storeup.setRefid(article == null ? null : article.getId());
        storeup.setTablename("youxiwenzhang");
        String defaultName = article == null || article.getId() == null ? "article" : "article-" + article.getId();
        storeup.setName(limitOrDefault(firstNonBlank(article == null ? null : article.getYouximingcheng(), defaultName), defaultName, 200));
        storeup.setPicture(limitOrDefault(firstNonBlank(article == null ? null : article.getYouxifengmian(), DEFAULT_GAME_COVER), DEFAULT_GAME_COVER, 200));
        storeup.setType(normalizeStoreupType(type));
        storeup.setInteltype(article == null ? null : article.getYouxileixing());
        return storeup;
    }

    private void applyDefaultSort(Map<String, Object> params) {
        if (!params.containsKey("sort")) {
            params.put("sort", "thumbsupnum");
            params.put("order", "desc");
        }
    }

    private JSONArray parseArrayResponse(String response, String listPath) {
        Object rootObj = JSON.parse(response);
        if (rootObj instanceof JSONArray) {
            return (JSONArray) rootObj;
        }
        if (!(rootObj instanceof JSONObject) || isBlank(listPath)) {
            return null;
        }
        Object dataObj = extractByPath((JSONObject) rootObj, listPath);
        return dataObj instanceof JSONArray ? (JSONArray) dataObj : null;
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
        String key = !isBlank(preferredKey) ? preferredKey : fallbackKey;
        Object v = obj.get(key);
        return v == null ? null : String.valueOf(v);
    }

    private String buildPreview(String html) {
        String text = normalizeText(html);
        if (text == null) {
            return "";
        }
        return text.length() <= 60 ? text : text.substring(0, 60) + "...";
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

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private String limitOrDefault(String value, String defaultValue, int maxLen) {
        String useValue = isBlank(value) ? defaultValue : value.trim();
        if (useValue == null) {
            return null;
        }
        return useValue.length() <= maxLen ? useValue : useValue.substring(0, maxLen);
    }

    private String findRegexGroup(String text, String regex, int groupIndex) {
        if (isBlank(text)) {
            return null;
        }
        Matcher matcher = Pattern.compile(regex, Pattern.CASE_INSENSITIVE | Pattern.DOTALL).matcher(text);
        return matcher.find() ? matcher.group(groupIndex) : null;
    }

    private String parseHost(String url) {
        try {
            return new URI(url).getHost();
        } catch (Exception e) {
            return "external source";
        }
    }

    private String urlEncode(String value) {
        try {
            return URLEncoder.encode(value, StandardCharsets.UTF_8.name()).replace("+", "%20");
        } catch (Exception e) {
            return value;
        }
    }

    private String normalizeText(String text) {
        if (text == null) {
            return null;
        }
        String normalized = stripKnownImportArtifacts(text)
            .replace("&nbsp;", " ")
            .replace("&amp;", "&")
            .replace("&quot;", "\"")
            .replace("&#39;", "'")
            .replace("&lt;", "<")
            .replace("&gt;", ">");
        return normalized.replaceAll("<[^>]+>", " ").replaceAll("\\s+", " ").trim();
    }

    private String escapeHtml(String text) {
        if (text == null) {
            return "";
        }
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;");
    }

    private int visibleTextLength(String html) {
        String text = normalizeText(html);
        return text == null ? 0 : text.length();
    }

    private void localizePage(PageUtils page) {
        if (page == null || page.getList() == null) {
            return;
        }
        for (Object item : page.getList()) {
            if (item instanceof YouxiwenzhangEntity) {
                sanitizeArticle((YouxiwenzhangEntity) item);
            }
        }
    }

    private void sanitizeArticle(YouxiwenzhangEntity entity) {
        if (entity == null) {
            return;
        }
        ContentLocalizationUtils.localizeYouxiwenzhang(entity);
        entity.setYouxigonglve(stripKnownImportArtifacts(entity.getYouxigonglve()));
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

    private static class ExternalArticleData {
        private String origin;
        private String sourceSite;
        private String sourceUrl;
        private String cover;
        private String author;
        private String content;

        public String getOrigin() {
            return origin;
        }

        public void setOrigin(String origin) {
            this.origin = origin;
        }

        public String getSourceSite() {
            return sourceSite;
        }

        public void setSourceSite(String sourceSite) {
            this.sourceSite = sourceSite;
        }

        public String getSourceUrl() {
            return sourceUrl;
        }

        public void setSourceUrl(String sourceUrl) {
            this.sourceUrl = sourceUrl;
        }

        public String getCover() {
            return cover;
        }

        public void setCover(String cover) {
            this.cover = cover;
        }

        public String getAuthor() {
            return author;
        }

        public void setAuthor(String author) {
            this.author = author;
        }

        public String getContent() {
            return content;
        }

        public void setContent(String content) {
            this.content = content;
        }
    }
}
