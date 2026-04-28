package com.controller;

import com.annotation.IgnoreAuth;
import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.entity.DiscussyouxiwenzhangEntity;
import com.entity.RemenbangdanEntity;
import com.entity.YouxikuEntity;
import com.entity.YouxiwenzhangEntity;
import com.service.DiscussyouxiwenzhangService;
import com.service.RemenbangdanService;
import com.service.YouxikuService;
import com.service.YouxiwenzhangService;
import com.utils.R;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/remenbangdan")
public class RemenbangdanController {
	@Autowired
	private RemenbangdanService remenbangdanService;
	@Autowired
	private YouxiwenzhangService youxiwenzhangService;
	@Autowired
	private YouxikuService youxikuService;
	@Autowired
	private DiscussyouxiwenzhangService discussyouxiwenzhangService;

	@IgnoreAuth
	@RequestMapping("/list")
	public R list(@RequestParam Map<String, Object> params) {
		String leixing = trimToNull(params.get("leixing"));
		List<RemenbangdanEntity> list;
		try {
			EntityWrapper<RemenbangdanEntity> wrapper = new EntityWrapper<RemenbangdanEntity>();
			wrapper.orderBy("paiming", true);
			if (leixing != null) {
				wrapper.eq("leixing", leixing);
			}
			list = remenbangdanService.selectList(wrapper);
			if ((list == null || list.isEmpty()) && "1".equals(leixing)) {
				remenbangdanService.updateHotRanking();
				list = remenbangdanService.selectList(wrapper);
			}
		} catch (Exception ex) {
			if ("1".equals(leixing)) {
				list = buildRealtimeHotList();
			} else {
				list = new ArrayList<RemenbangdanEntity>();
			}
		}
		if (list == null) {
			list = new ArrayList<RemenbangdanEntity>();
		}
		for (RemenbangdanEntity item : list) {
			enrichRankingItem(item);
		}
		return R.ok().put("list", list).put("total", list.size());
	}

	@RequestMapping("/editorCandidates")
	public R editorCandidates(@RequestParam Map<String, Object> params) {
		String keyword = trimToNull(params.get("keyword"));
		String gameType = trimToNull(params.get("youxileixing"));
		int page = normalizePage(parseInt(params.get("page"), 1));
		int limit = normalizeLimit(parseInt(params.get("limit"), 20));

		EntityWrapper<YouxikuEntity> wrapper = new EntityWrapper<YouxikuEntity>();
		if (keyword != null) {
			wrapper.like("youximingcheng", keyword);
		}
		if (gameType != null) {
			wrapper.eq("youxileixing", gameType);
		}
		wrapper.orderBy("id", false);
		List<YouxikuEntity> allGames = youxikuService.selectList(wrapper);
		if (allGames == null) {
			allGames = new ArrayList<YouxikuEntity>();
		}

		List<RemenbangdanEntity> selectedList = remenbangdanService
			.selectList(new EntityWrapper<RemenbangdanEntity>().eq("leixing", "2").orderBy("paiming", true));
		Map<Long, RemenbangdanEntity> selectedByGameId = new HashMap<Long, RemenbangdanEntity>();
		Map<String, RemenbangdanEntity> selectedByGameKey = new HashMap<String, RemenbangdanEntity>();
		for (RemenbangdanEntity selected : selectedList) {
			if (selected == null) {
				continue;
			}
			if (selected.getYouxiid() != null) {
				selectedByGameId.put(selected.getYouxiid(), selected);
			}
			RankingGameInfo selectedInfo = resolveRankingGameInfo(selected);
			String key = buildGameKey(selectedInfo.gameName, selectedInfo.gameType);
			if (key != null) {
				selectedByGameKey.put(key, selected);
			}
		}

		int total = allGames.size();
		int fromIndex = Math.max((page - 1) * limit, 0);
		int toIndex = Math.min(fromIndex + limit, total);
		List<Map<String, Object>> rows = new ArrayList<Map<String, Object>>();
		if (fromIndex < toIndex) {
			for (int i = fromIndex; i < toIndex; i++) {
				YouxikuEntity game = allGames.get(i);
				if (game == null) {
					continue;
				}
				RemenbangdanEntity selected = selectedByGameId.get(game.getId());
				if (selected == null) {
					selected = selectedByGameKey.get(buildGameKey(game.getYouximingcheng(), game.getYouxileixing()));
				}
				Map<String, Object> summary = buildArticleSummary(game.getYouximingcheng(), game.getYouxileixing());
				Map<String, Object> row = new LinkedHashMap<String, Object>();
				// Return as string to avoid precision loss in browser for 19-digit ids.
				row.put("id", game.getId() == null ? null : String.valueOf(game.getId()));
				row.put("youximingcheng", game.getYouximingcheng());
				row.put("youxileixing", game.getYouxileixing());
				row.put("pingtai", game.getPingtai());
				row.put("changshang", game.getChangshang());
				row.put("fengmian", game.getFengmian());
				row.put("jianjie", game.getJianjie());
				row.put("articleCount", summary.get("articleCount"));
				row.put("score", summary.get("score"));
				row.put("commentnum", summary.get("commentnum"));
				row.put("recentclicknum", summary.get("recentclicknum"));
				row.put("selected", selected != null);
				row.put("paiming", selected == null ? null : selected.getPaiming());
				row.put("beizhu", selected == null ? null : selected.getBeizhu());
				rows.add(row);
			}
		}

		Map<String, Object> data = new HashMap<String, Object>();
		data.put("list", rows);
		data.put("total", total);
		data.put("currPage", page);
		data.put("pageSize", limit);
		return R.ok().put("data", data);
	}

	@Transactional(rollbackFor = Exception.class)
	@RequestMapping("/saveEditorTop10")
	public R saveEditorTop10(@RequestBody List<RemenbangdanEntity> items) {
		if (items == null) {
			return R.error("Recommendation list cannot be null");
		}
		if (items.size() > 10) {
			return R.error("At most 10 editor recommendations are allowed");
		}
		List<RemenbangdanEntity> cleaned = new ArrayList<RemenbangdanEntity>();
		Map<Long, Boolean> duplicated = new HashMap<Long, Boolean>();
		for (int i = 0; i < items.size(); i++) {
			RemenbangdanEntity raw = items.get(i);
			if (raw == null) {
				return R.error("Recommendation list contains empty item");
			}
			Long gameId = resolveEditorGameId(raw);
			if (gameId == null) {
				return R.error("Recommendation item missing game id");
			}
			if (duplicated.containsKey(gameId)) {
				return R.error("Duplicate game exists in recommendation list");
			}
			duplicated.put(gameId, true);
			YouxikuEntity game = youxikuService.selectById(gameId);
			if (game == null) {
				return R.error("Recommended game does not exist, please refresh and retry");
			}
			String reason = trimToNull(raw.getBeizhu());
			if (reason == null) {
				return R.error("Each recommendation must contain a reason");
			}
			RemenbangdanEntity entity = new RemenbangdanEntity();
			entity.setId(new Date().getTime() + i);
			entity.setAddtime(new Date());
			entity.setYouxiid(gameId);
			entity.setLeixing("2");
			entity.setPaiming(raw.getPaiming() == null ? i + 1 : raw.getPaiming());
			entity.setBeizhu(reason);
			entity.setHotscore(0D);
			cleaned.add(entity);
		}
		if (cleaned.isEmpty()) {
			return R.error("Recommendation list cannot be empty");
		}
		if (cleaned.size() > 10) {
			return R.error("At most 10 editor recommendations are allowed");
		}
		cleaned.sort(Comparator.comparing(RemenbangdanEntity::getPaiming, Comparator.nullsLast(Integer::compareTo)));
		for (int i = 0; i < cleaned.size(); i++) {
			RemenbangdanEntity entity = cleaned.get(i);
			entity.setPaiming(i + 1);
		}

		remenbangdanService.delete(new EntityWrapper<RemenbangdanEntity>().eq("leixing", "2"));
		for (RemenbangdanEntity entity : cleaned) {
			remenbangdanService.insert(entity);
		}

		List<RemenbangdanEntity> saved = remenbangdanService
			.selectList(new EntityWrapper<RemenbangdanEntity>().eq("leixing", "2").orderBy("paiming", true));
		for (RemenbangdanEntity item : saved) {
			enrichRankingItem(item);
		}
		return R.ok().put("list", saved).put("total", saved.size());
	}

	@RequestMapping("/save")
	public R save(@RequestBody RemenbangdanEntity remenbangdan) {
		if (remenbangdan.getId() == null) {
			remenbangdan.setId(new Date().getTime() + (long) Math.floor(Math.random() * 1000));
		}
		if (remenbangdan.getLeixing() == null) {
			remenbangdan.setLeixing("2");
		}
		R validateResult = validateEditorRule(remenbangdan, null);
		if (validateResult != null) {
			return validateResult;
		}
		remenbangdanService.insert(remenbangdan);
		return R.ok();
	}

	@RequestMapping("/info/{id}")
	public R info(@PathVariable("id") Long id) {
		RemenbangdanEntity data = remenbangdanService.selectById(id);
		if (data != null) {
			enrichRankingItem(data);
		}
		return R.ok().put("data", data);
	}

	@RequestMapping("/update")
	public R update(@RequestBody RemenbangdanEntity remenbangdan) {
		R validateResult = validateEditorRule(remenbangdan, remenbangdan.getId());
		if (validateResult != null) {
			return validateResult;
		}
		remenbangdanService.updateById(remenbangdan);
		return R.ok();
	}

	@RequestMapping("/delete")
	public R delete(@RequestBody Long[] ids) {
		remenbangdanService.deleteBatchIds(Arrays.asList(ids));
		return R.ok();
	}

	@RequestMapping("/updateHot")
	public R updateHot() {
		remenbangdanService.updateHotRanking();
		return R.ok();
	}

	private R validateEditorRule(RemenbangdanEntity item, Long excludeId) {
		if (item == null) {
			return null;
		}
		String leixing = item.getLeixing();
		if (isBlank(leixing) && item.getId() != null) {
			RemenbangdanEntity old = remenbangdanService.selectById(item.getId());
			if (old != null) {
				leixing = old.getLeixing();
				item.setLeixing(leixing);
				if (item.getYouxiid() == null) {
					item.setYouxiid(old.getYouxiid());
				}
			}
		}
		if (!"2".equals(leixing)) {
			return null;
		}
		if (item.getPaiming() == null || item.getPaiming() < 1 || item.getPaiming() > 10) {
			return R.error("灏忕紪鎺ㄨ崘鎺掑悕蹇呴』鍦?鍒?0涔嬮棿");
		}
		String reason = trimToNull(item.getBeizhu());
		if (reason == null) {
			return R.error("Please fill recommendation reason");
		}
		item.setBeizhu(reason);

		if (item.getYouxiid() != null) {
			EntityWrapper<RemenbangdanEntity> gameWrapper = new EntityWrapper<RemenbangdanEntity>();
			gameWrapper.eq("leixing", "2");
			gameWrapper.eq("youxiid", item.getYouxiid());
			if (excludeId != null) {
				gameWrapper.ne("id", excludeId);
			}
			if (remenbangdanService.selectCount(gameWrapper) > 0) {
				return R.error("鍚屼竴涓父鎴忎笉鑳介噸澶嶅姞鍏ュ皬缂栨帹鑽愭");
			}
		}

		EntityWrapper<RemenbangdanEntity> rankWrapper = new EntityWrapper<RemenbangdanEntity>();
		rankWrapper.eq("leixing", "2");
		rankWrapper.eq("paiming", item.getPaiming());
		if (excludeId != null) {
			rankWrapper.ne("id", excludeId);
		}
		if (remenbangdanService.selectCount(rankWrapper) > 0) {
			return R.error("This ranking is already occupied");
		}

		if (excludeId == null) {
			int current = remenbangdanService.selectCount(new EntityWrapper<RemenbangdanEntity>().eq("leixing", "2"));
			if (current >= 10) {
				return R.error("灏忕紪鎺ㄨ崘姒滄渶澶氬彧鑳芥湁10鏉★紝璇峰厛鍒犻櫎鍚庡啀鏂板");
			}
		}
		return null;
	}

	private Long resolveEditorGameId(RemenbangdanEntity item) {
		if (item == null) {
			return null;
		}
		if (item.getYouxiid() != null) {
			return item.getYouxiid();
		}
		if (item.getGameid() != null) {
			return item.getGameid();
		}
		// Compatible with legacy admin payload using id as game id.
		return item.getId();
	}

	private void enrichRankingItem(RemenbangdanEntity item) {
		if (item == null) {
			return;
		}
		RankingGameInfo info = resolveRankingGameInfo(item);
		if (info == null) {
			return;
		}
		if (info.gameName != null) {
			item.setYouximingcheng(info.gameName);
		}
		if (info.cover != null) {
			item.setYouxifengmian(info.cover);
		}
		item.setYouxileixing(info.gameType);
		item.setPingtai(info.platform);
		item.setChangshang(info.publisher);
		item.setJianjie(info.intro);
		if (info.score != null) {
			item.setScore(info.score);
		}
		if (info.commentnum != null) {
			item.setCommentnum(info.commentnum);
		}
		if (info.recentclicknum != null) {
			item.setRecentclicknum(info.recentclicknum);
		}
	}

	private RankingGameInfo resolveRankingGameInfo(RemenbangdanEntity item) {
		RankingGameInfo info = new RankingGameInfo();
		if (item == null || item.getYouxiid() == null) {
			return info;
		}
		YouxikuEntity game = youxikuService.selectById(item.getYouxiid());
		if (game != null) {
			info.gameName = game.getYouximingcheng();
			info.gameType = game.getYouxileixing();
			info.cover = game.getFengmian();
			info.platform = game.getPingtai();
			info.publisher = game.getChangshang();
			info.intro = game.getJianjie();
			Map<String, Object> summary = buildArticleSummary(game.getYouximingcheng(), game.getYouxileixing());
			info.score = (Double) summary.get("score");
			info.commentnum = (Integer) summary.get("commentnum");
			info.recentclicknum = (Integer) summary.get("recentclicknum");
			return info;
		}

		YouxiwenzhangEntity article = youxiwenzhangService.selectById(item.getYouxiid());
		if (article != null) {
			info.gameName = article.getYouximingcheng();
			info.gameType = article.getYouxileixing();
			info.cover = article.getYouxifengmian();
			info.publisher = article.getFaxingshang();
			Map<String, Object> summary = buildArticleSummary(article.getYouximingcheng(), article.getYouxileixing());
			info.score = (Double) summary.get("score");
			info.commentnum = (Integer) summary.get("commentnum");
			info.recentclicknum = (Integer) summary.get("recentclicknum");
		}
		return info;
	}

	private Map<String, Object> buildArticleSummary(String gameName, String gameType) {
		Map<String, Object> summary = new HashMap<String, Object>();
		summary.put("articleCount", 0);
		summary.put("score", 0D);
		summary.put("commentnum", 0);
		summary.put("recentclicknum", 0);
		if (isBlank(gameName)) {
			return summary;
		}
		EntityWrapper<YouxiwenzhangEntity> wrapper = new EntityWrapper<YouxiwenzhangEntity>();
		wrapper.eq("youximingcheng", gameName);
		if (!isBlank(gameType)) {
			wrapper.eq("youxileixing", gameType);
		}
		List<YouxiwenzhangEntity> articles = youxiwenzhangService.selectList(wrapper);
		if (articles == null || articles.isEmpty()) {
			return summary;
		}
		int commentCount = 0;
		int recentClickTotal = 0;
		double scoreWeighted = 0D;
		int scoreUsers = 0;
		for (YouxiwenzhangEntity article : articles) {
			if (article == null) {
				continue;
			}
			if (article.getId() != null) {
				commentCount += discussyouxiwenzhangService
					.selectCount(new EntityWrapper<DiscussyouxiwenzhangEntity>().eq("refid", article.getId()));
			}
			recentClickTotal += article.getRecentclicknum() == null ? 0 : article.getRecentclicknum();
			double score = article.getScore() == null ? 0D : article.getScore();
			int scoreNum = article.getScorenum() == null ? 0 : article.getScorenum();
			if (scoreNum > 0) {
				scoreWeighted += score * scoreNum;
				scoreUsers += scoreNum;
			} else if (score > 0) {
				scoreWeighted += score;
				scoreUsers++;
			}
		}
		double avgScore = scoreUsers <= 0 ? 0D : Math.round((scoreWeighted / scoreUsers) * 10D) / 10D;
		summary.put("articleCount", articles.size());
		summary.put("score", avgScore);
		summary.put("commentnum", commentCount);
		summary.put("recentclicknum", recentClickTotal);
		return summary;
	}

	private List<RemenbangdanEntity> buildRealtimeHotList() {
		List<YouxiwenzhangEntity> games = youxiwenzhangService.selectList(new EntityWrapper<YouxiwenzhangEntity>());
		List<RemenbangdanEntity> rankings = new ArrayList<RemenbangdanEntity>();
		for (YouxiwenzhangEntity game : games) {
			if (game == null || game.getId() == null) {
				continue;
			}
			int commentCount = discussyouxiwenzhangService
				.selectCount(new EntityWrapper<DiscussyouxiwenzhangEntity>().eq("refid", game.getId()));
			int recentClickNum = game.getRecentclicknum() == null ? 0 : game.getRecentclicknum();
			double score = game.getScore() == null ? 0D : game.getScore();
			double normalizedScore = score / 2D;
			double hotScore = normalizedScore * 50D + recentClickNum * 5D + commentCount * 8D;

			RemenbangdanEntity entity = new RemenbangdanEntity();
			entity.setId(new Date().getTime() + rankings.size());
			entity.setAddtime(new Date());
			entity.setYouxiid(game.getId());
			entity.setLeixing("1");
			entity.setBeizhu("Comprehensive hot ranking");
			entity.setHotscore(Math.round(hotScore * 10D) / 10D);
			entity.setScore(score);
			entity.setCommentnum(commentCount);
			entity.setRecentclicknum(recentClickNum);
			entity.setYouximingcheng(game.getYouximingcheng());
			entity.setYouxifengmian(game.getYouxifengmian());
			entity.setYouxileixing(game.getYouxileixing());
			rankings.add(entity);
		}

		rankings.sort(Comparator.comparing(RemenbangdanEntity::getHotscore, Comparator.nullsLast(Double::compareTo)).reversed());
		int limit = Math.min(rankings.size(), 10);
		for (int i = 0; i < limit; i++) {
			rankings.get(i).setPaiming(i + 1);
		}
		return new ArrayList<RemenbangdanEntity>(rankings.subList(0, limit));
	}

	private String buildGameKey(String gameName, String gameType) {
		if (isBlank(gameName)) {
			return null;
		}
		String name = gameName.trim().toLowerCase();
		String type = isBlank(gameType) ? "" : gameType.trim().toLowerCase();
		return name + "|" + type;
	}

	private String trimToNull(Object value) {
		if (value == null) {
			return null;
		}
		String text = String.valueOf(value).trim();
		return text.length() == 0 ? null : text;
	}

	private boolean isBlank(String value) {
		return value == null || value.trim().isEmpty();
	}

	private int parseInt(Object value, int defaultValue) {
		if (value == null) {
			return defaultValue;
		}
		try {
			return Integer.parseInt(String.valueOf(value));
		} catch (Exception ex) {
			return defaultValue;
		}
	}

	private int normalizePage(int page) {
		return page < 1 ? 1 : page;
	}

	private int normalizeLimit(int limit) {
		if (limit < 1) {
			return 20;
		}
		return Math.min(limit, 100);
	}

	private static class RankingGameInfo {
		private String gameName;
		private String gameType;
		private String cover;
		private String platform;
		private String publisher;
		private String intro;
		private Double score;
		private Integer commentnum;
		private Integer recentclicknum;
	}
}


