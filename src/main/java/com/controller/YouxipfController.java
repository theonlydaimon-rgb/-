package com.controller;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.entity.YouxipfEntity;
import com.entity.YouxiwenzhangEntity;
import com.service.RemenbangdanService;
import com.service.YouxipfService;
import com.service.YouxiwenzhangService;
import com.utils.R;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@RestController
@RequestMapping("/youxipf")
public class YouxipfController {
	private static final Map<Long, BaselineScore> BASELINE_SCORE_CACHE = new ConcurrentHashMap<Long, BaselineScore>();
	@Autowired
	private YouxipfService youxipfService;
	@Autowired
	private YouxiwenzhangService youxiwenzhangService;
	@Autowired
	private RemenbangdanService remenbangdanService;

	@RequestMapping("/list")
	public R list(@RequestParam Map<String, Object> params) {
		EntityWrapper<YouxipfEntity> wrapper = new EntityWrapper<YouxipfEntity>();
		if (params.get("userid") != null) {
			wrapper.eq("userid", params.get("userid"));
		}
		if (params.get("gameid") != null) {
			wrapper.eq("gameid", params.get("gameid"));
		}
		List<YouxipfEntity> list = youxipfService.selectList(wrapper.orderBy("addtime", false));
		Map<String, Object> data = new HashMap<String, Object>();
		data.put("list", list);
		data.put("total", list.size());
		return R.ok().put("data", data);
	}

	@RequestMapping("/save")
	public R save(@RequestBody YouxipfEntity youxipf) {
		if (youxipf.getUserid() == null || youxipf.getGameid() == null || youxipf.getScore() == null) {
			return R.error("参数不完整");
		}
		if (youxipf.getScore() < 1D || youxipf.getScore() > 10D) {
			return R.error("评分范围应在1-10分");
		}
		YouxipfEntity existing = youxipfService.selectOne(
			new EntityWrapper<YouxipfEntity>()
				.eq("userid", youxipf.getUserid())
				.eq("gameid", youxipf.getGameid())
		);
		if (existing == null) {
			youxipf.setId(new Date().getTime() + (long) Math.floor(Math.random() * 1000));
			youxipf.setAddtime(new Date());
			youxipfService.insert(youxipf);
		} else {
			existing.setScore(youxipf.getScore());
			youxipfService.updateById(existing);
		}
		updateGameScore(youxipf.getGameid());
		remenbangdanService.updateHotRanking();
		return R.ok();
	}

	private void updateGameScore(Long gameId) {
		YouxiwenzhangEntity youxiwenzhang = youxiwenzhangService.selectById(gameId);
		if (youxiwenzhang == null) {
			return;
		}
		BaselineScore baseline = getOrInitBaseline(youxiwenzhang);
		List<YouxipfEntity> list = youxipfService.selectList(new EntityWrapper<YouxipfEntity>().eq("gameid", gameId));
		double userTotal = 0D;
		int userCount = 0;
		for (YouxipfEntity item : list) {
			if (item == null || item.getScore() == null) {
				continue;
			}
			userTotal += item.getScore();
			userCount++;
		}
		double totalScore = baseline.totalScore + userTotal;
		int totalCount = baseline.count + userCount;
		double averageScore = totalCount == 0 ? 0D : Math.round((totalScore / totalCount) * 10D) / 10D;
		youxiwenzhang.setScore(averageScore);
		youxiwenzhang.setScorenum(totalCount);
		youxiwenzhangService.updateById(youxiwenzhang);
	}

	private BaselineScore getOrInitBaseline(YouxiwenzhangEntity article) {
		Long gameId = article.getId();
		BaselineScore cached = BASELINE_SCORE_CACHE.get(gameId);
		if (cached != null) {
			return cached;
		}
		int count = article.getScorenum() == null ? 0 : Math.max(article.getScorenum(), 0);
		double score = article.getScore() == null ? 0D : article.getScore();
		BaselineScore baseline = new BaselineScore(Math.max(score, 0D) * count, count);
		BASELINE_SCORE_CACHE.put(gameId, baseline);
		return baseline;
	}

	private static class BaselineScore {
		private final double totalScore;
		private final int count;

		private BaselineScore(double totalScore, int count) {
			this.totalScore = totalScore;
			this.count = count;
		}
	}
}
