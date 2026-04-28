package com.controller;

import com.annotation.IgnoreAuth;
import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.entity.ForumEntity;
import com.entity.NewsEntity;
import com.entity.RemenbangdanEntity;
import com.entity.YouxikuEntity;
import com.entity.YouxiwenzhangEntity;
import com.service.ForumService;
import com.service.NewsService;
import com.service.RemenbangdanService;
import com.service.YouxikuService;
import com.service.YouxiwenzhangService;
import com.utils.R;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/home")
public class HomePreviewController {
	@Autowired
	private YouxiwenzhangService youxiwenzhangService;
	@Autowired
	private NewsService newsService;
	@Autowired
	private ForumService forumService;
	@Autowired
	private RemenbangdanService remenbangdanService;
	@Autowired
	private YouxikuService youxikuService;

	@IgnoreAuth
	@RequestMapping("/preview")
	public R preview(@RequestParam Map<String, Object> params) {
		int articleLimit = normalizeLimit(parseInt(params.get("articleLimit"), 6), 10);
		int newsLimit = normalizeLimit(parseInt(params.get("newsLimit"), 6), 10);
		int forumLimit = normalizeLimit(parseInt(params.get("forumLimit"), 6), 10);
		int editorLimit = normalizeLimit(parseInt(params.get("editorLimit"), 5), 10);

		Map<String, Object> data = new LinkedHashMap<String, Object>();
		data.put("entries", buildEntries());
		data.put("articlePreview", buildArticlePreview(articleLimit));
		data.put("newsPreview", buildNewsPreview(newsLimit));
		data.put("forumPreview", buildForumPreview(forumLimit));
		data.put("editorPreview", buildEditorPreview(editorLimit));

		Map<String, Object> stats = new LinkedHashMap<String, Object>();
		stats.put("articleTotal", youxiwenzhangService.selectCount(new EntityWrapper<YouxiwenzhangEntity>()));
		stats.put("newsTotal", newsService.selectCount(new EntityWrapper<NewsEntity>()));
		stats.put("forumTotal", forumService.selectCount(new EntityWrapper<ForumEntity>().eq("parentid", 0)));
		stats.put("editorTotal", remenbangdanService.selectCount(new EntityWrapper<RemenbangdanEntity>().eq("leixing", "2")));
		data.put("stats", stats);

		return R.ok().put("data", data);
	}

	private List<Map<String, Object>> buildEntries() {
		List<Map<String, Object>> entries = new ArrayList<Map<String, Object>>();
		entries.add(entry("游戏文章", "/youxiwenzhang", "./pages/youxiwenzhang/list.html", "查看游戏文章内容"));
		entries.add(entry("游戏资讯", "/news", "./pages/news/list.html", "查看资讯与来源"));
		entries.add(entry("交流论坛", "/forum", "./pages/forum/list.html", "查看论坛帖子"));
		entries.add(entry("热门榜单", "/remenbangdan", "./pages/remenbangdan/list.html", "查看综合榜和小编推荐"));
		return entries;
	}

	private Map<String, Object> entry(String name, String route, String frontUrl, String desc) {
		Map<String, Object> row = new LinkedHashMap<String, Object>();
		row.put("name", name);
		row.put("route", route);
		row.put("frontUrl", frontUrl);
		row.put("description", desc);
		return row;
	}

	private List<Map<String, Object>> buildArticlePreview(int limit) {
		EntityWrapper<YouxiwenzhangEntity> wrapper = new EntityWrapper<YouxiwenzhangEntity>();
		wrapper.orderBy("thumbsupnum", false);
		wrapper.orderBy("id", false);
		wrapper.last("limit " + limit);
		List<YouxiwenzhangEntity> list = youxiwenzhangService.selectList(wrapper);
		List<Map<String, Object>> rows = new ArrayList<Map<String, Object>>();
		for (YouxiwenzhangEntity item : list) {
			if (item == null) {
				continue;
			}
			Map<String, Object> row = new LinkedHashMap<String, Object>();
			row.put("id", item.getId());
			row.put("youximingcheng", item.getYouximingcheng());
			row.put("youxileixing", item.getYouxileixing());
			row.put("youxifengmian", item.getYouxifengmian());
			row.put("thumbsupnum", item.getThumbsupnum());
			row.put("score", item.getScore());
			row.put("recentclicknum", item.getRecentclicknum());
			rows.add(row);
		}
		return rows;
	}

	private List<Map<String, Object>> buildNewsPreview(int limit) {
		EntityWrapper<NewsEntity> wrapper = new EntityWrapper<NewsEntity>();
		wrapper.orderBy("addtime", false);
		wrapper.orderBy("id", false);
		wrapper.last("limit " + limit);
		List<NewsEntity> list = newsService.selectList(wrapper);
		List<Map<String, Object>> rows = new ArrayList<Map<String, Object>>();
		for (NewsEntity item : list) {
			if (item == null) {
				continue;
			}
			Map<String, Object> row = new LinkedHashMap<String, Object>();
			row.put("id", item.getId());
			row.put("title", item.getTitle());
			row.put("introduction", item.getIntroduction());
			row.put("picture", item.getPicture());
			row.put("sourceSite", item.getSourceSite());
			row.put("addtime", formatDate(item.getAddtime()));
			rows.add(row);
		}
		return rows;
	}

	private List<Map<String, Object>> buildForumPreview(int limit) {
		EntityWrapper<ForumEntity> wrapper = new EntityWrapper<ForumEntity>();
		wrapper.eq("parentid", 0);
		wrapper.orderBy("addtime", false);
		wrapper.orderBy("id", false);
		wrapper.last("limit " + limit);
		List<ForumEntity> list = forumService.selectList(wrapper);
		List<Map<String, Object>> rows = new ArrayList<Map<String, Object>>();
		for (ForumEntity item : list) {
			if (item == null) {
				continue;
			}
			Map<String, Object> row = new LinkedHashMap<String, Object>();
			row.put("id", item.getId());
			row.put("title", item.getTitle());
			row.put("content", item.getContent());
			row.put("username", item.getUsername());
			row.put("isdone", item.getIsdone());
			row.put("addtime", formatDate(item.getAddtime()));
			rows.add(row);
		}
		return rows;
	}

	private List<Map<String, Object>> buildEditorPreview(int limit) {
		EntityWrapper<RemenbangdanEntity> wrapper = new EntityWrapper<RemenbangdanEntity>();
		wrapper.eq("leixing", "2");
		wrapper.orderBy("paiming", true);
		wrapper.last("limit " + limit);
		List<RemenbangdanEntity> list = remenbangdanService.selectList(wrapper);
		List<Map<String, Object>> rows = new ArrayList<Map<String, Object>>();
		for (RemenbangdanEntity item : list) {
			if (item == null) {
				continue;
			}
			Map<String, Object> row = new LinkedHashMap<String, Object>();
			row.put("id", item.getId());
			row.put("youxiid", item.getYouxiid());
			row.put("paiming", item.getPaiming());
			row.put("beizhu", item.getBeizhu());

			YouxikuEntity game = item.getYouxiid() == null ? null : youxikuService.selectById(item.getYouxiid());
			if (game != null) {
				row.put("youximingcheng", game.getYouximingcheng());
				row.put("youxileixing", game.getYouxileixing());
				row.put("youxifengmian", game.getFengmian());
				row.put("pingtai", game.getPingtai());
			} else {
				YouxiwenzhangEntity article = item.getYouxiid() == null ? null : youxiwenzhangService.selectById(item.getYouxiid());
				if (article != null) {
					row.put("youximingcheng", article.getYouximingcheng());
					row.put("youxileixing", article.getYouxileixing());
					row.put("youxifengmian", article.getYouxifengmian());
					row.put("pingtai", "");
				}
			}
			rows.add(row);
		}
		return rows;
	}

	private String formatDate(Date date) {
		if (date == null) {
			return "";
		}
		return new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(date);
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

	private int normalizeLimit(int value, int defaultValue) {
		if (value <= 0) {
			return defaultValue;
		}
		return Math.min(value, 20);
	}
}
