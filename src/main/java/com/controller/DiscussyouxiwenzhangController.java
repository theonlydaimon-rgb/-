package com.controller;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.entity.DiscussyouxiwenzhangEntity;
import com.entity.UserexpEntity;
import com.entity.UserlevelEntity;
import com.entity.YouxipfEntity;
import com.entity.YouxiwenzhangEntity;
import com.entity.YonghuEntity;
import com.entity.vo.DiscussCommentVO;
import com.entity.vo.DiscussReplyVO;
import com.service.DiscussyouxiwenzhangService;
import com.service.RemenbangdanService;
import com.service.UserachievementService;
import com.service.UserexpService;
import com.service.UserlevelService;
import com.service.UsertaskService;
import com.service.YouxipfService;
import com.service.YouxiwenzhangService;
import com.service.YonghuService;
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
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/discussyouxiwenzhang")
public class DiscussyouxiwenzhangController {
	@Autowired
	private DiscussyouxiwenzhangService discussyouxiwenzhangService;
	@Autowired
	private YonghuService yonghuService;
	@Autowired
	private UserexpService userexpService;
	@Autowired
	private UserlevelService userlevelService;
	@Autowired
	private UserachievementService userachievementService;
	@Autowired
	private YouxipfService youxipfService;
	@Autowired
	private YouxiwenzhangService youxiwenzhangService;
	@Autowired
	private RemenbangdanService remenbangdanService;
	@Autowired
	private UsertaskService usertaskService;

	@RequestMapping("/page")
	public R page(@RequestParam Map<String, Object> params, DiscussyouxiwenzhangEntity discussyouxiwenzhang, HttpServletRequest request) {
		EntityWrapper<DiscussyouxiwenzhangEntity> ew = new EntityWrapper<DiscussyouxiwenzhangEntity>();
		PageUtils page = discussyouxiwenzhangService.queryPage(params, MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, discussyouxiwenzhang), params), params));
		return R.ok().put("data", page);
	}

	@RequestMapping("/list")
	public R list(@RequestParam Map<String, Object> params, DiscussyouxiwenzhangEntity discussyouxiwenzhang, HttpServletRequest request) {
		EntityWrapper<DiscussyouxiwenzhangEntity> ew = new EntityWrapper<DiscussyouxiwenzhangEntity>();
		PageUtils page = discussyouxiwenzhangService.queryPage(params, MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, discussyouxiwenzhang), params), params));
		return R.ok().put("data", page);
	}

	@RequestMapping("/thread/{refid}")
	public R thread(@PathVariable("refid") Long refid, @RequestParam(value = "replyLimit", required = false) Integer replyLimit) {
		List<DiscussyouxiwenzhangEntity> allComments = discussyouxiwenzhangService.selectList(
			new EntityWrapper<DiscussyouxiwenzhangEntity>().eq("refid", refid).orderBy("addtime", false)
		);
		List<DiscussyouxiwenzhangEntity> roots = new ArrayList<DiscussyouxiwenzhangEntity>();
		for (DiscussyouxiwenzhangEntity comment : allComments) {
			if (comment.getParentid() == null || comment.getParentid() == 0L) {
				roots.add(comment);
			}
		}
		List<DiscussCommentVO> result = new ArrayList<DiscussCommentVO>();
		int limit = replyLimit == null ? 2 : replyLimit;
		for (DiscussyouxiwenzhangEntity root : roots) {
			DiscussCommentVO commentVO = buildCommentVO(root, limit);
			result.add(commentVO);
		}
		return R.ok().put("list", result).put("total", result.size());
	}

	@RequestMapping("/threadByGame")
	public R threadByGame(@RequestParam("youximingcheng") String youximingcheng,
						  @RequestParam(value = "youxileixing", required = false) String youxileixing,
						  @RequestParam(value = "replyLimit", required = false) Integer replyLimit) {
		if (youximingcheng == null || youximingcheng.trim().isEmpty()) {
			return R.ok().put("list", new ArrayList<DiscussCommentVO>()).put("total", 0);
		}
		EntityWrapper<YouxiwenzhangEntity> articleWrapper = new EntityWrapper<YouxiwenzhangEntity>();
		articleWrapper.eq("youximingcheng", youximingcheng.trim());
		if (youxileixing != null && youxileixing.trim().length() > 0) {
			articleWrapper.eq("youxileixing", youxileixing.trim());
		}
		List<YouxiwenzhangEntity> articles = youxiwenzhangService.selectList(articleWrapper);
		if (articles == null || articles.isEmpty()) {
			return R.ok().put("list", new ArrayList<DiscussCommentVO>()).put("total", 0);
		}
		List<Long> refIds = new ArrayList<Long>();
		for (YouxiwenzhangEntity article : articles) {
			if (article != null && article.getId() != null) {
				refIds.add(article.getId());
			}
		}
		if (refIds.isEmpty()) {
			return R.ok().put("list", new ArrayList<DiscussCommentVO>()).put("total", 0);
		}

		List<DiscussyouxiwenzhangEntity> allComments = discussyouxiwenzhangService.selectList(
			new EntityWrapper<DiscussyouxiwenzhangEntity>().in("refid", refIds).orderBy("addtime", false)
		);
		List<DiscussCommentVO> result = new ArrayList<DiscussCommentVO>();
		int limit = replyLimit == null ? 2 : replyLimit;
		for (DiscussyouxiwenzhangEntity comment : allComments) {
			if (comment.getParentid() == null || comment.getParentid() == 0L) {
				result.add(buildCommentVO(comment, limit));
			}
		}
		return R.ok().put("list", result).put("total", result.size());
	}

	@RequestMapping("/replies/{commentId}")
	public R replies(@PathVariable("commentId") Long commentId) {
		List<DiscussyouxiwenzhangEntity> replies = discussyouxiwenzhangService.selectList(
			new EntityWrapper<DiscussyouxiwenzhangEntity>().eq("parentid", commentId).orderBy("addtime", true)
		);
		List<DiscussReplyVO> result = new ArrayList<DiscussReplyVO>();
		for (DiscussyouxiwenzhangEntity reply : replies) {
			result.add(buildReplyVO(reply));
		}
		return R.ok().put("list", result).put("total", result.size());
	}

	@RequestMapping("/info/{id}")
	public R info(@PathVariable("id") Long id) {
		return R.ok().put("data", discussyouxiwenzhangService.selectById(id));
	}

	@RequestMapping("/detail/{id}")
	public R detail(@PathVariable("id") Long id) {
		return R.ok().put("data", discussyouxiwenzhangService.selectById(id));
	}

	@RequestMapping("/save")
	public R save(@RequestBody DiscussyouxiwenzhangEntity discussyouxiwenzhang, HttpServletRequest request) {
		if (discussyouxiwenzhang == null) {
			return R.error("请求参数不能为空");
		}
		if (discussyouxiwenzhang.getContent() == null || discussyouxiwenzhang.getContent().trim().isEmpty()) {
			return R.error("评论内容不能为空");
		}
		if (discussyouxiwenzhang.getScore() != null && (discussyouxiwenzhang.getScore() < 1D || discussyouxiwenzhang.getScore() > 10D)) {
			return R.error("评分范围应在1-10分");
		}
		discussyouxiwenzhang.setContent(discussyouxiwenzhang.getContent().trim());
		discussyouxiwenzhang.setId(new Date().getTime() + (long) Math.floor(Math.random() * 1000));
		discussyouxiwenzhang.setAddtime(new Date());
		if (discussyouxiwenzhang.getParentid() == null) {
			discussyouxiwenzhang.setParentid(0L);
		}
		discussyouxiwenzhangService.insert(discussyouxiwenzhang);
		Long actionUserId = resolveActionUserId(request, discussyouxiwenzhang.getUserid());
		usertaskService.completeTaskByAction(actionUserId, "comment");
		if (discussyouxiwenzhang.getUserid() != null) {
			userachievementService.syncUserAchievements(discussyouxiwenzhang.getUserid());
		}
		if (discussyouxiwenzhang.getScore() != null && discussyouxiwenzhang.getScore() > 0 && discussyouxiwenzhang.getUserid() != null) {
			YouxipfEntity rating = youxipfService.selectOne(
				new EntityWrapper<YouxipfEntity>()
					.eq("userid", discussyouxiwenzhang.getUserid())
					.eq("gameid", discussyouxiwenzhang.getRefid())
			);
			if (rating == null) {
				rating = new YouxipfEntity();
				rating.setId(new Date().getTime() + (long) Math.floor(Math.random() * 1000));
				rating.setAddtime(new Date());
				rating.setUserid(discussyouxiwenzhang.getUserid());
				rating.setGameid(discussyouxiwenzhang.getRefid());
				rating.setScore(discussyouxiwenzhang.getScore());
				youxipfService.insert(rating);
			} else {
				rating.setScore(discussyouxiwenzhang.getScore());
				youxipfService.updateById(rating);
			}
			updateGameScore(discussyouxiwenzhang.getRefid());
		}
		remenbangdanService.updateHotRanking();
		return R.ok();
	}

	@RequestMapping("/add")
	public R add(@RequestBody DiscussyouxiwenzhangEntity discussyouxiwenzhang, HttpServletRequest request) {
		return save(discussyouxiwenzhang, request);
	}

	@RequestMapping("/update")
	public R update(@RequestBody DiscussyouxiwenzhangEntity discussyouxiwenzhang, HttpServletRequest request) {
		discussyouxiwenzhangService.updateById(discussyouxiwenzhang);
		return R.ok();
	}

	@RequestMapping("/delete")
	public R delete(@RequestBody Long[] ids) {
		discussyouxiwenzhangService.deleteBatchIds(Arrays.asList(ids));
		return R.ok();
	}

	private DiscussCommentVO buildCommentVO(DiscussyouxiwenzhangEntity root, int replyLimit) {
		DiscussCommentVO vo = new DiscussCommentVO();
		vo.setId(root.getId());
		vo.setRefid(root.getRefid());
		vo.setUserid(root.getUserid());
		vo.setNickname(root.getNickname());
		vo.setContent(root.getContent());
		vo.setScore(root.getScore());
		vo.setAddtime(root.getAddtime());

		YonghuEntity user = root.getUserid() == null ? null : yonghuService.selectById(root.getUserid());
		if (user != null) {
			vo.setAvatar(user.getTouxiang());
			vo.setTitleName(user.getCurrentachievementname());
		}
		UserexpEntity userexp = root.getUserid() == null ? null : userexpService.getByUserId(root.getUserid());
		if (userexp != null) {
			UserlevelEntity level = userlevelService.selectById(userexp.getLevelid());
			vo.setLevelName(level == null ? null : level.getLevelname());
		}

		List<DiscussyouxiwenzhangEntity> replies = discussyouxiwenzhangService.selectList(
			new EntityWrapper<DiscussyouxiwenzhangEntity>().eq("parentid", root.getId()).orderBy("addtime", true)
		);
		vo.setReplyCount(replies.size());
		List<DiscussReplyVO> replyList = new ArrayList<DiscussReplyVO>();
		for (int i = 0; i < replies.size() && i < replyLimit; i++) {
			replyList.add(buildReplyVO(replies.get(i)));
		}
		vo.setReplies(replyList);
		return vo;
	}

	private DiscussReplyVO buildReplyVO(DiscussyouxiwenzhangEntity reply) {
		DiscussReplyVO vo = new DiscussReplyVO();
		vo.setId(reply.getId());
		vo.setUserid(reply.getUserid());
		vo.setNickname(reply.getNickname());
		vo.setContent(reply.getContent());
		vo.setAddtime(reply.getAddtime());
		if (reply.getUserid() != null) {
			YonghuEntity user = yonghuService.selectById(reply.getUserid());
			if (user != null) {
				vo.setAvatar(user.getTouxiang());
			}
		}
		return vo;
	}

	private void updateGameScore(Long gameId) {
		if (gameId == null) {
			return;
		}
		List<YouxipfEntity> scoreList = youxipfService.selectList(new EntityWrapper<YouxipfEntity>().eq("gameid", gameId));
		double scoreTotal = 0D;
		int scoreNum = 0;
		for (YouxipfEntity scoreItem : scoreList) {
			if (scoreItem == null || scoreItem.getScore() == null) {
				continue;
			}
			scoreTotal += scoreItem.getScore();
			scoreNum++;
		}
		double averageScore = scoreNum == 0 ? 0D : Math.round((scoreTotal / scoreNum) * 10D) / 10D;
		YouxiwenzhangEntity article = youxiwenzhangService.selectById(gameId);
		if (article != null) {
			article.setScore(averageScore);
			article.setScorenum(scoreNum);
			youxiwenzhangService.updateById(article);
		}
	}

	private Long resolveActionUserId(HttpServletRequest request, Long payloadUserId) {
		if (payloadUserId != null) {
			return payloadUserId;
		}
		if (request == null || request.getSession() == null) {
			return null;
		}
		return parseSessionUserId(request.getSession().getAttribute("userId"));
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
}
