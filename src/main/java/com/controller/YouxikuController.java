package com.controller;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.mapper.Wrapper;
import com.baomidou.mybatisplus.toolkit.IdWorker;
import com.entity.YouxiwenzhangEntity;
import com.entity.YouxikuEntity;
import com.entity.view.YouxikuView;
import com.service.YouxiwenzhangService;
import com.service.YouxikuService;
import com.utils.ContentLocalizationUtils;
import com.utils.GameNameRecoveryUtils;
import com.utils.ImageLocalStorageUtils;
import com.utils.MPUtil;
import com.utils.PageUtils;
import com.utils.R;
import com.utils.HttpClientUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@RestController
@RequestMapping("/youxiku")
public class YouxikuController {
    private static final String DEFAULT_GAME_COVER = "upload/youxiwenzhang_youxifengmian1.jpg";
    private static final String GAME_LIBRARY_IMAGE_DIR = "upload/game-library";

    @Autowired
    private YouxikuService youxikuService;
    @Autowired
    private YouxiwenzhangService youxiwenzhangService;

    @RequestMapping("/page")
    public R page(@RequestParam Map<String, Object> params, YouxikuEntity youxiku, HttpServletRequest request) {
        EntityWrapper<YouxikuEntity> ew = new EntityWrapper<YouxikuEntity>();
        PageUtils page = youxikuService.queryPage(params, MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, youxiku), params), params));
        localizePage(page);
        return R.ok().put("data", page);
    }

    @RequestMapping("/list")
    public R list(@RequestParam Map<String, Object> params, YouxikuEntity youxiku, HttpServletRequest request) {
        EntityWrapper<YouxikuEntity> ew = new EntityWrapper<YouxikuEntity>();
        PageUtils page = youxikuService.queryPage(params, MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, youxiku), params), params));
        localizePage(page);
        return R.ok().put("data", page);
    }

    @RequestMapping("/lists")
    public R lists(YouxikuEntity youxiku) {
        EntityWrapper<YouxikuEntity> ew = new EntityWrapper<YouxikuEntity>();
        ew.allEq(MPUtil.allEQMapPre(youxiku, "youxiku"));
        return R.ok().put("data", youxikuService.selectListView(ew));
    }

    @RequestMapping("/query")
    public R query(YouxikuEntity youxiku) {
        EntityWrapper<YouxikuEntity> ew = new EntityWrapper<YouxikuEntity>();
        ew.allEq(MPUtil.allEQMapPre(youxiku, "youxiku"));
        YouxikuView view = youxikuService.selectView(ew);
        return R.ok().put("data", view);
    }

    @RequestMapping("/info/{id}")
    public R info(@PathVariable("id") Long id) {
        YouxikuEntity entity = youxikuService.selectById(id);
        ContentLocalizationUtils.localizeYouxiku(entity);
        return R.ok().put("data", entity);
    }

    @RequestMapping("/detail/{id}")
    public R detail(@PathVariable("id") Long id) {
        YouxikuEntity entity = youxikuService.selectById(id);
        ContentLocalizationUtils.localizeYouxiku(entity);
        return R.ok().put("data", entity);
    }

    @RequestMapping("/save")
    public R save(@RequestBody YouxikuEntity youxiku, HttpServletRequest request) {
        youxiku.setId(IdWorker.getId());
        if (youxiku.getSfsh() == null || youxiku.getSfsh().trim().isEmpty()) {
            youxiku.setSfsh("\u662F");
        }
        ContentLocalizationUtils.localizeYouxiku(youxiku);
        youxikuService.insert(youxiku);
        return R.ok();
    }

    @RequestMapping("/add")
    public R add(@RequestBody YouxikuEntity youxiku, HttpServletRequest request) {
        return save(youxiku, request);
    }

    @RequestMapping("/update")
    public R update(@RequestBody YouxikuEntity youxiku, HttpServletRequest request) {
        ContentLocalizationUtils.localizeYouxiku(youxiku);
        youxikuService.updateById(youxiku);
        return R.ok();
    }

    @RequestMapping("/delete")
    public R delete(@RequestBody Long[] ids) {
        youxikuService.deleteBatchIds(Arrays.asList(ids));
        return R.ok();
    }

	@RequestMapping("/fetchFromApi")
    public R fetchFromApi(@RequestParam String apiUrl,
                          @RequestParam(required = false) String listPath,
                          @RequestParam(required = false) String gameNameField,
                          @RequestParam(required = false) String typeField,
                          @RequestParam(required = false) String fixedType,
                          @RequestParam(required = false) String platformField,
                          @RequestParam(required = false) String publisherField,
                          @RequestParam(required = false) String introField,
                          @RequestParam(required = false) String coverField,
                          @RequestParam(required = false) String sourceSite,
                          @RequestParam(required = false) String sourceField) {
        String response = HttpClientUtils.doGet(apiUrl);
        if (response == null || response.trim().isEmpty()) {
            return R.error("抓取失败：接口无返回");
        }
        Object rootObj = JSON.parse(response);
        JSONArray array;
        if (rootObj instanceof JSONArray) {
            array = (JSONArray) rootObj;
        } else {
            JSONObject root = (JSONObject) rootObj;
            if (listPath == null || listPath.trim().isEmpty()) {
                return R.error("返回为对象时必须提供 listPath");
            }
            Object dataObj = extractByPath(root, listPath);
            if (!(dataObj instanceof JSONArray)) {
                return R.error("listPath not matched array");
            }
            array = (JSONArray) dataObj;
        }

        int success = 0;
        int skippedInvalidName = 0;
        for (int i = 0; i < array.size(); i++) {
            JSONObject item = array.getJSONObject(i);
            String gameName = resolveGameName(item, gameNameField);
            if (isBlank(gameName)) {
                skippedInvalidName++;
                continue;
            }
            String gameType = value(item, typeField, "youxileixing");
            if (isBlank(gameType)) {
                gameType = value(item, typeField, "category");
            }
            if (isBlank(gameType)) {
                gameType = fixedType;
            }
            if (isBlank(gameType)) {
                gameType = "\u672A\u5206\u7C7B";
            }
            gameName = ContentLocalizationUtils.localizeGameName(gameName);
            gameType = ContentLocalizationUtils.localizeGameType(gameType);

            YouxikuEntity exists = youxikuService.selectOne(
                    new EntityWrapper<YouxikuEntity>()
                            .eq("youximingcheng", gameName)
                            .eq("youxileixing", gameType)
                            .last("limit 1")
            );
            if (exists != null) {
                continue;
            }

            YouxikuEntity entity = new YouxikuEntity();
            entity.setId(IdWorker.getId());
            entity.setYouximingcheng(gameName);
            entity.setYouxileixing(gameType);
            entity.setPingtai(ContentLocalizationUtils.localizePlatform(defaultIfBlank(value(item, platformField, "platform"), "\u591A\u5E73\u53F0")));
            entity.setChangshang(ContentLocalizationUtils.localizePublisher(defaultIfBlank(value(item, publisherField, "publisher"), "\u672A\u77E5\u5382\u5546")));
            entity.setJianjie(ContentLocalizationUtils.localizeText(defaultIfBlank(value(item, introField, "description"), gameName)));
            String cover = defaultIfBlank(value(item, coverField, "cover"), DEFAULT_GAME_COVER);
            entity.setFengmian(ImageLocalStorageUtils.localizeImage(cover, GAME_LIBRARY_IMAGE_DIR, "gl_import_" + entity.getId(), DEFAULT_GAME_COVER));
            entity.setSourceSite(ContentLocalizationUtils.localizeSourceSite(defaultIfBlank(sourceSite, "\u5916\u90E8\u7F51\u7AD9")));
            entity.setSourceUrl(defaultIfBlank(value(item, sourceField, "url"), apiUrl));
            entity.setSfsh("\u662F");
            entity.setShhf("自动采集入库");
            ContentLocalizationUtils.localizeYouxiku(entity);
            youxikuService.insert(entity);
            success++;
        }
        return R.ok().put("count", success).put("skippedInvalidName", skippedInvalidName);
    }

    @RequestMapping("/localizeCovers")
    public R localizeCovers(@RequestParam(required = false, defaultValue = "false") Boolean overwrite,
                            @RequestParam(required = false, defaultValue = "true") Boolean syncArticles,
                            @RequestParam(required = false, defaultValue = "0") Integer start,
                            @RequestParam(required = false, defaultValue = "100") Integer limit) {
        boolean forceUpdate = Boolean.TRUE.equals(overwrite);
        boolean syncArticleCover = syncArticles == null || Boolean.TRUE.equals(syncArticles);
        int batchStart = (start == null || start < 0) ? 0 : start;
        int batchLimit = (limit == null || limit < 1) ? 100 : limit;

        List<YouxikuEntity> allGames = youxikuService.selectList(new EntityWrapper<YouxikuEntity>().orderBy("id", true));
        int totalGames = allGames.size();
        if (batchStart >= totalGames) {
            return R.ok()
                .put("totalGames", totalGames)
                .put("start", batchStart)
                .put("limit", batchLimit)
                .put("processed", 0)
                .put("updated", 0)
                .put("failed", 0)
                .put("articleUpdated", 0)
                .put("nextStart", totalGames)
                .put("hasMore", false);
        }
        int batchEnd = Math.min(totalGames, batchStart + batchLimit);
        List<YouxikuEntity> games = allGames.subList(batchStart, batchEnd);

        int processed = 0;
        int updated = 0;
        int failed = 0;
        int articleUpdated = 0;
        List<String> failedGames = new ArrayList<String>();

        for (int i = 0; i < games.size(); i++) {
            YouxikuEntity game = games.get(i);
            if (game == null || game.getId() == null) {
                continue;
            }
            processed++;
            int orderNo = batchStart + i + 1;
            String sourceCover = defaultIfBlank(game.getFengmian(), DEFAULT_GAME_COVER);
            String localizedCover = ImageLocalStorageUtils.localizeImage(
                sourceCover,
                GAME_LIBRARY_IMAGE_DIR,
                String.format("gl_%04d_%d", orderNo, game.getId()),
                DEFAULT_GAME_COVER
            );

            if (isBlank(localizedCover)) {
                localizedCover = DEFAULT_GAME_COVER;
            }
            if (isRemoteUrl(sourceCover) && DEFAULT_GAME_COVER.equals(localizedCover)) {
                failed++;
                failedGames.add(game.getYouximingcheng());
            }
            if (forceUpdate || !localizedCover.equals(game.getFengmian())) {
                game.setFengmian(localizedCover);
                youxikuService.updateById(game);
                updated++;
            }
            if (syncArticleCover) {
                articleUpdated += syncArticleCover(game, localizedCover, forceUpdate);
            }
        }

        R result = R.ok()
            .put("totalGames", totalGames)
            .put("start", batchStart)
            .put("limit", batchLimit)
            .put("processed", processed)
            .put("updated", updated)
            .put("failed", failed)
            .put("articleUpdated", articleUpdated)
            .put("nextStart", batchEnd)
            .put("hasMore", batchEnd < totalGames);
        if (!failedGames.isEmpty()) {
            result.put("failedGames", failedGames.size() > 20 ? failedGames.subList(0, 20) : failedGames);
        }
        return result;
    }

    @RequestMapping("/rebindCoversByGameName")
    public R rebindCoversByGameName(@RequestParam(required = false, defaultValue = "true") Boolean syncArticles,
                                    @RequestParam(required = false, defaultValue = "false") Boolean forceRename,
                                    @RequestParam(required = false, defaultValue = "0") Integer start,
                                    @RequestParam(required = false, defaultValue = "100") Integer limit) {
        boolean syncArticleCover = syncArticles == null || Boolean.TRUE.equals(syncArticles);
        boolean renameEveryTime = forceRename != null && forceRename;
        int batchStart = (start == null || start < 0) ? 0 : start;
        int batchLimit = (limit == null || limit < 1) ? 100 : limit;

        String apiResp = HttpClientUtils.doGet("https://www.freetogame.com/api/games");
        if (isBlank(apiResp)) {
            return R.error("Failed to fetch FreeToGame full game list");
        }
        Object apiObj = JSON.parse(apiResp);
        if (!(apiObj instanceof JSONArray)) {
            return R.error("Unexpected FreeToGame response");
        }
        JSONArray allApiGames = (JSONArray) apiObj;
        Map<String, JSONObject> exactMap = new LinkedHashMap<String, JSONObject>();
        Map<String, JSONObject> normalizedMap = new LinkedHashMap<String, JSONObject>();
        for (int i = 0; i < allApiGames.size(); i++) {
            JSONObject item = allApiGames.getJSONObject(i);
            if (item == null) {
                continue;
            }
            String title = item.getString("title");
            if (isBlank(title)) {
                continue;
            }
            String exactKey = title.trim().toLowerCase(Locale.ROOT);
            if (!exactMap.containsKey(exactKey)) {
                exactMap.put(exactKey, item);
            }
            String normalizedKey = normalizeGameName(title);
            if (!isBlank(normalizedKey) && !normalizedMap.containsKey(normalizedKey)) {
                normalizedMap.put(normalizedKey, item);
            }
        }

        List<YouxikuEntity> allGames = youxikuService.selectList(new EntityWrapper<YouxikuEntity>().orderBy("id", true));
        int totalGames = allGames.size();
        if (batchStart >= totalGames) {
            return R.ok()
                .put("totalGames", totalGames)
                .put("start", batchStart)
                .put("limit", batchLimit)
                .put("processed", 0)
                .put("matched", 0)
                .put("updated", 0)
                .put("failed", 0)
                .put("articleUpdated", 0)
                .put("nextStart", totalGames)
                .put("hasMore", false);
        }
        int batchEnd = Math.min(totalGames, batchStart + batchLimit);
        List<YouxikuEntity> games = allGames.subList(batchStart, batchEnd);

        int processed = 0;
        int matched = 0;
        int updated = 0;
        int failed = 0;
        int articleUpdated = 0;
        List<String> unmatchedGames = new ArrayList<String>();
        List<String> failedGames = new ArrayList<String>();

        for (int i = 0; i < games.size(); i++) {
            YouxikuEntity game = games.get(i);
            if (game == null || game.getId() == null || isBlank(game.getYouximingcheng())) {
                continue;
            }
            processed++;
            int orderNo = batchStart + i + 1;

            JSONObject matchedApi = matchByGameName(game.getYouximingcheng(), exactMap, normalizedMap);
            if (matchedApi == null) {
                failed++;
                unmatchedGames.add(game.getYouximingcheng());
                continue;
            }
            matched++;
            String thumb = matchedApi.getString("thumbnail");
            String targetName = String.format("gl_%04d_%d", orderNo, game.getId());
            if (renameEveryTime) {
                targetName = targetName + "_r" + System.currentTimeMillis();
            }
            String localizedCover = ImageLocalStorageUtils.localizeImage(
                thumb,
                GAME_LIBRARY_IMAGE_DIR,
                targetName,
                DEFAULT_GAME_COVER
            );
            if (isBlank(localizedCover) || DEFAULT_GAME_COVER.equals(localizedCover)) {
                failed++;
                failedGames.add(game.getYouximingcheng());
                continue;
            }
            if (!localizedCover.equals(game.getFengmian())) {
                game.setFengmian(localizedCover);
                youxikuService.updateById(game);
                updated++;
            }
            if (syncArticleCover) {
                articleUpdated += syncArticleCover(game, localizedCover, true);
            }
        }

        R result = R.ok()
            .put("totalGames", totalGames)
            .put("start", batchStart)
            .put("limit", batchLimit)
            .put("processed", processed)
            .put("matched", matched)
            .put("updated", updated)
            .put("failed", failed)
            .put("articleUpdated", articleUpdated)
            .put("nextStart", batchEnd)
            .put("hasMore", batchEnd < totalGames);
        if (!unmatchedGames.isEmpty()) {
            result.put("unmatchedGames", unmatchedGames.size() > 20 ? unmatchedGames.subList(0, 20) : unmatchedGames);
        }
        if (!failedGames.isEmpty()) {
            result.put("failedGames", failedGames.size() > 20 ? failedGames.subList(0, 20) : failedGames);
        }
        return result;
    }

    @RequestMapping(value = "/manualBindCover", method = {RequestMethod.GET, RequestMethod.POST})
    public R manualBindCover(@RequestParam Long gameId,
                             @RequestParam String imagePathOrUrl,
                             @RequestParam(required = false, defaultValue = "true") Boolean syncArticles,
                             @RequestParam(required = false, defaultValue = "true") Boolean forceArticleUpdate) {
        if (gameId == null) {
            return R.error("gameId is required");
        }
        if (isBlank(imagePathOrUrl)) {
            return R.error("imagePathOrUrl is required");
        }
        YouxikuEntity game = youxikuService.selectById(gameId);
        if (game == null) {
            return R.error("game not found");
        }
        String localizedCover = ImageLocalStorageUtils.localizeImage(
            imagePathOrUrl,
            GAME_LIBRARY_IMAGE_DIR,
            String.format("gl_manual_%d_%d", gameId, System.currentTimeMillis()),
            game.getFengmian() == null ? DEFAULT_GAME_COVER : game.getFengmian()
        );
        if (isBlank(localizedCover) || DEFAULT_GAME_COVER.equals(localizedCover)) {
            return R.error("manual bind failed, image download/copy failed");
        }
        game.setFengmian(localizedCover);
        youxikuService.updateById(game);

        int articleUpdated = 0;
        if (syncArticles == null || Boolean.TRUE.equals(syncArticles)) {
            articleUpdated = syncArticleCover(game, localizedCover,
                forceArticleUpdate == null || Boolean.TRUE.equals(forceArticleUpdate), false);
        }
        return R.ok()
            .put("gameId", gameId)
            .put("youximingcheng", game.getYouximingcheng())
            .put("fengmian", localizedCover)
            .put("articleUpdated", articleUpdated);
    }

    @RequestMapping(value = "/bindCoverFromSourcePage", method = {RequestMethod.GET, RequestMethod.POST})
    public R bindCoverFromSourcePage(@RequestParam Long gameId,
                                     @RequestParam(required = false) String pageUrl,
                                     @RequestParam(required = false, defaultValue = "true") Boolean syncArticles,
                                     @RequestParam(required = false, defaultValue = "true") Boolean forceArticleUpdate) {
        if (gameId == null) {
            return R.error("gameId is required");
        }
        YouxikuEntity game = youxikuService.selectById(gameId);
        if (game == null) {
            return R.error("game not found");
        }

        String imageUrl = null;
        String sourcePage = isBlank(pageUrl) ? game.getSourceUrl() : pageUrl;
        if (!isBlank(sourcePage)) {
            String html = HttpClientUtils.doGet(sourcePage, 10000, 20000);
            if (!isBlank(html)) {
                imageUrl = extractMetaImage(html);
                if (isBlank(imageUrl)) {
                    imageUrl = extractBestImg(html, sourcePage);
                } else {
                    imageUrl = toAbsoluteUrl(sourcePage, imageUrl);
                }
            }
        }
        if (isBlank(imageUrl)) {
            imageUrl = fetchWikipediaImageForGame(game.getYouximingcheng());
        }
        if (isBlank(imageUrl)) {
            return R.error("No usable cover image found from source page or fallback sources");
        }
        return manualBindCover(gameId, imageUrl, syncArticles, forceArticleUpdate);
    }

    @RequestMapping(value = "/recoverBadGameNames", method = {RequestMethod.GET, RequestMethod.POST})
    public R recoverBadGameNames(@RequestParam(required = false, defaultValue = "0") Integer start,
                                 @RequestParam(required = false, defaultValue = "100") Integer limit,
                                 @RequestParam(required = false, defaultValue = "true") Boolean syncArticles) {
        int batchStart = (start == null || start < 0) ? 0 : start;
        int batchLimit = (limit == null || limit < 1) ? 100 : limit;
        boolean syncArticleName = syncArticles == null || Boolean.TRUE.equals(syncArticles);

        List<YouxikuEntity> allGames = youxikuService.selectList(new EntityWrapper<YouxikuEntity>().orderBy("id", true));
        int totalGames = allGames.size();
        if (batchStart >= totalGames) {
            return R.ok()
                .put("totalGames", totalGames)
                .put("start", batchStart)
                .put("limit", batchLimit)
                .put("processed", 0)
                .put("updated", 0)
                .put("articleUpdated", 0)
                .put("nextStart", totalGames)
                .put("hasMore", false);
        }
        int batchEnd = Math.min(totalGames, batchStart + batchLimit);
        List<YouxikuEntity> games = allGames.subList(batchStart, batchEnd);

        int processed = 0;
        int updated = 0;
        int articleUpdated = 0;
        List<String> unresolved = new ArrayList<String>();

        for (YouxikuEntity game : games) {
            if (game == null || game.getId() == null) {
                continue;
            }
            processed++;
            String oldName = game.getYouximingcheng();
            if (!GameNameRecoveryUtils.isSuspicious(oldName)) {
                continue;
            }
            String recovered = GameNameRecoveryUtils.recoverName(game.getSourceUrl(), oldName);
            recovered = ContentLocalizationUtils.localizeGameName(recovered);
            if (isBlank(recovered) || GameNameRecoveryUtils.isSuspicious(recovered)) {
                unresolved.add(oldName);
                continue;
            }
            YouxikuEntity duplicate = youxikuService.selectOne(new EntityWrapper<YouxikuEntity>()
                .eq("youximingcheng", recovered)
                .eq("youxileixing", game.getYouxileixing())
                .ne("id", game.getId())
                .last("limit 1"));
            if (duplicate != null) {
                unresolved.add(oldName);
                continue;
            }
            game.setYouximingcheng(recovered);
            youxikuService.updateById(game);
            updated++;

            if (syncArticleName) {
                articleUpdated += syncArticleGameName(oldName, recovered, game.getYouxileixing());
            }
        }

        R result = R.ok()
            .put("totalGames", totalGames)
            .put("start", batchStart)
            .put("limit", batchLimit)
            .put("processed", processed)
            .put("updated", updated)
            .put("articleUpdated", articleUpdated)
            .put("nextStart", batchEnd)
            .put("hasMore", batchEnd < totalGames);
        if (!unresolved.isEmpty()) {
            result.put("unresolved", unresolved.size() > 20 ? unresolved.subList(0, 20) : unresolved);
            result.put("unresolvedCount", unresolved.size());
        }
        return result;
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
        Wrapper<YouxikuEntity> wrapper = new EntityWrapper<YouxikuEntity>();
        if (map.get("remindstart") != null) {
            wrapper.ge(columnName, map.get("remindstart"));
        }
        if (map.get("remindend") != null) {
            wrapper.le(columnName, map.get("remindend"));
        }
        return R.ok().put("count", youxikuService.selectCount(wrapper));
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

    private String resolveGameName(JSONObject item, String gameNameField) {
        if (item == null) {
            return null;
        }
        List<String> candidateKeys = new ArrayList<String>();
        addCandidateKey(candidateKeys, gameNameField);
        addCandidateKey(candidateKeys, "title");
        addCandidateKey(candidateKeys, "name");
        addCandidateKey(candidateKeys, "game_name");
        addCandidateKey(candidateKeys, "gameName");
        addCandidateKey(candidateKeys, "gamename");
        addCandidateKey(candidateKeys, "game_title");
        addCandidateKey(candidateKeys, "youximingcheng");

        String firstNonBlank = null;
        for (String key : candidateKeys) {
            String candidate = normalizeNameCandidate(value(item, key, key));
            if (isBlank(candidate)) {
                continue;
            }
            if (firstNonBlank == null) {
                firstNonBlank = candidate;
            }
            if (!isSuspiciousGameName(candidate)) {
                return candidate;
            }
        }
        return null;
    }

    private void addCandidateKey(List<String> keys, String key) {
        if (isBlank(key)) {
            return;
        }
        String normalized = key.trim();
        if (!keys.contains(normalized)) {
            keys.add(normalized);
        }
    }

    private String normalizeNameCandidate(String value) {
        if (value == null) {
            return null;
        }
        return value.trim().replaceAll("\\s+", " ");
    }

    private boolean isSuspiciousGameName(String value) {
        return GameNameRecoveryUtils.isSuspicious(value);
    }

    private String defaultIfBlank(String value, String defaultValue) {
        if (value == null || value.trim().isEmpty()) {
            return defaultValue;
        }
        return value;
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private boolean isRemoteUrl(String value) {
        if (isBlank(value)) {
            return false;
        }
        String lower = value.trim().toLowerCase();
        return lower.startsWith("http://") || lower.startsWith("https://");
    }

    private int syncArticleCover(YouxikuEntity game, String coverPath, boolean forceUpdate) {
        return syncArticleCover(game, coverPath, forceUpdate, true);
    }

    private int syncArticleCover(YouxikuEntity game, String coverPath, boolean forceUpdate, boolean matchType) {
        if (game == null || isBlank(game.getYouximingcheng()) || isBlank(coverPath)) {
            return 0;
        }
        Wrapper<YouxiwenzhangEntity> wrapper = new EntityWrapper<YouxiwenzhangEntity>()
            .eq("youximingcheng", game.getYouximingcheng());
        if (matchType && !isBlank(game.getYouxileixing())) {
            wrapper.eq("youxileixing", game.getYouxileixing());
        }
        List<YouxiwenzhangEntity> list = youxiwenzhangService.selectList(wrapper);
        if ((list == null || list.isEmpty()) && !matchType) {
            list = youxiwenzhangService.selectList(new EntityWrapper<YouxiwenzhangEntity>()
                .like("youximingcheng", game.getYouximingcheng().trim()));
        }
        int changed = 0;
        for (YouxiwenzhangEntity article : list) {
            if (article == null) {
                continue;
            }
            if (forceUpdate || !coverPath.equals(article.getYouxifengmian())) {
                article.setYouxifengmian(coverPath);
                youxiwenzhangService.updateById(article);
                changed++;
            }
        }
        return changed;
    }

    private int syncArticleGameName(String oldName, String newName, String gameType) {
        if (isBlank(oldName) || isBlank(newName) || oldName.equals(newName)) {
            return 0;
        }
        EntityWrapper<YouxiwenzhangEntity> wrapper = new EntityWrapper<YouxiwenzhangEntity>();
        wrapper.eq("youximingcheng", oldName);
        if (!isBlank(gameType)) {
            wrapper.eq("youxileixing", gameType);
        }
        List<YouxiwenzhangEntity> list = youxiwenzhangService.selectList(wrapper);
        if (list == null || list.isEmpty()) {
            return 0;
        }
        int changed = 0;
        for (YouxiwenzhangEntity article : list) {
            if (article == null || article.getId() == null) {
                continue;
            }
            article.setYouximingcheng(newName);
            youxiwenzhangService.updateById(article);
            changed++;
        }
        return changed;
    }

    private JSONObject matchByGameName(String gameName,
                                       Map<String, JSONObject> exactMap,
                                       Map<String, JSONObject> normalizedMap) {
        if (isBlank(gameName)) {
            return null;
        }
        String exact = gameName.trim().toLowerCase(Locale.ROOT);
        JSONObject exactHit = exactMap.get(exact);
        if (exactHit != null) {
            return exactHit;
        }
        String normalized = normalizeGameName(gameName);
        if (isBlank(normalized)) {
            return null;
        }
        return normalizedMap.get(normalized);
    }

    private String normalizeGameName(String value) {
        if (isBlank(value)) {
            return "";
        }
        return value.toLowerCase(Locale.ROOT)
            .replaceAll("[^a-z0-9]+", "")
            .trim();
    }

    private String extractMetaImage(String html) {
        if (isBlank(html)) {
            return null;
        }
        String[] patterns = new String[]{
            "<meta[^>]+property=[\"']og:image[\"'][^>]+content=[\"']([^\"']+)[\"']",
            "<meta[^>]+content=[\"']([^\"']+)[\"'][^>]+property=[\"']og:image[\"']",
            "<meta[^>]+property=[\"']og:image:secure_url[\"'][^>]+content=[\"']([^\"']+)[\"']",
            "<meta[^>]+content=[\"']([^\"']+)[\"'][^>]+property=[\"']og:image:secure_url[\"']",
            "<meta[^>]+name=[\"']twitter:image[\"'][^>]+content=[\"']([^\"']+)[\"']",
            "<meta[^>]+content=[\"']([^\"']+)[\"'][^>]+name=[\"']twitter:image[\"']",
            "<meta[^>]+itemprop=[\"']image[\"'][^>]+content=[\"']([^\"']+)[\"']",
            "<meta[^>]+content=[\"']([^\"']+)[\"'][^>]+itemprop=[\"']image[\"']",
            "<link[^>]+rel=[\"']image_src[\"'][^>]+href=[\"']([^\"']+)[\"']",
            "<link[^>]+href=[\"']([^\"']+)[\"'][^>]+rel=[\"']image_src[\"']",
            "<link[^>]+rel=[\"']apple-touch-icon(?:-precomposed)?[\"'][^>]+href=[\"']([^\"']+)[\"']",
            "<link[^>]+href=[\"']([^\"']+)[\"'][^>]+rel=[\"']apple-touch-icon(?:-precomposed)?[\"']"
        };
        for (String pattern : patterns) {
            java.util.regex.Matcher m = java.util.regex.Pattern.compile(pattern, java.util.regex.Pattern.CASE_INSENSITIVE).matcher(html);
            if (m.find()) {
                String hit = m.group(1);
                if (!isBlank(hit)) {
                    return hit.trim();
                }
            }
        }
        java.util.regex.Matcher jsonLdImg = java.util.regex.Pattern
            .compile("\"image\"\\s*:\\s*\"(https?://[^\"]+)\"", java.util.regex.Pattern.CASE_INSENSITIVE)
            .matcher(html);
        if (jsonLdImg.find()) {
            return jsonLdImg.group(1).trim();
        }
        return null;
    }

    private String extractBestImg(String html, String baseUrl) {
        if (isBlank(html)) {
            return null;
        }
        java.util.regex.Matcher m = java.util.regex.Pattern
            .compile("<img[^>]+src=[\"']([^\"']+)[\"']", java.util.regex.Pattern.CASE_INSENSITIVE)
            .matcher(html);
        List<String> imgs = new ArrayList<String>();
        while (m.find() && imgs.size() < 80) {
            String src = m.group(1);
            if (isBlank(src)) {
                continue;
            }
            String abs = toAbsoluteUrl(baseUrl, src.trim());
            String lower = abs.toLowerCase(Locale.ROOT);
            if (!(lower.startsWith("http://") || lower.startsWith("https://"))) {
                continue;
            }
            if (lower.contains("sprite") || lower.contains("icon") || lower.contains("logo") || lower.endsWith(".svg")) {
                continue;
            }
            imgs.add(abs);
        }
        if (imgs.isEmpty()) {
            return null;
        }
        for (String img : imgs) {
            String l = img.toLowerCase(Locale.ROOT);
            if (l.contains("cover") || l.contains("banner") || l.contains("share") || l.contains("kv") || l.contains("screenshot")) {
                return img;
            }
        }
        return imgs.get(0);
    }

    private String toAbsoluteUrl(String baseUrl, String maybeRelative) {
        if (isBlank(maybeRelative)) {
            return maybeRelative;
        }
        String lower = maybeRelative.toLowerCase(Locale.ROOT);
        if (lower.startsWith("http://") || lower.startsWith("https://")) {
            return maybeRelative;
        }
        try {
            java.net.URL base = new java.net.URL(baseUrl);
            java.net.URL abs = new java.net.URL(base, maybeRelative);
            return abs.toString();
        } catch (Exception e) {
            return maybeRelative;
        }
    }

    private String fetchWikipediaImageForGame(String gameName) {
        if (isBlank(gameName)) {
            return null;
        }
        List<String> aliases = buildGameNameAliases(gameName);
        for (String name : aliases) {
            String image = fetchWikipediaImage(name, "zh");
            if (!isBlank(image)) {
                return image;
            }
            image = fetchWikipediaImage(name, "en");
            if (!isBlank(image)) {
                return image;
            }
        }
        return null;
    }

    private List<String> buildGameNameAliases(String gameName) {
        List<String> out = new ArrayList<String>();
        String trimmed = gameName == null ? "" : gameName.trim();
        if (!isBlank(trimmed)) {
            out.add(trimmed);
        }
        if ("王者荣耀".equals(trimmed)) {
            out.add("Honor of Kings");
        } else if ("英雄联盟".equals(trimmed)) {
            out.add("League of Legends");
        } else if ("原神".equals(trimmed)) {
            out.add("Genshin Impact");
        }
        return out;
    }

    private String fetchWikipediaImage(String title, String lang) {
        if (isBlank(title)) {
            return null;
        }
        try {
            String encoded = URLEncoder.encode(title, StandardCharsets.UTF_8.name()).replace("+", "%20");
            String apiUrl = "https://" + lang + ".wikipedia.org/api/rest_v1/page/summary/" + encoded;
            String resp = HttpClientUtils.doGet(apiUrl, 8000, 15000);
            if (isBlank(resp)) {
                return null;
            }
            JSONObject obj = JSON.parseObject(resp);
            JSONObject original = obj.getJSONObject("originalimage");
            if (original != null && !isBlank(original.getString("source"))) {
                return original.getString("source");
            }
            JSONObject thumb = obj.getJSONObject("thumbnail");
            if (thumb != null && !isBlank(thumb.getString("source"))) {
                return thumb.getString("source");
            }
        } catch (Exception ignored) {
        }
        return null;
    }

    private void localizePage(PageUtils page) {
        if (page == null || page.getList() == null) {
            return;
        }
        List<?> rows = page.getList();
        for (Object row : rows) {
            if (row instanceof YouxikuEntity) {
                ContentLocalizationUtils.localizeYouxiku((YouxikuEntity) row);
            }
        }
    }
}









