package com.service.impl;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.dao.UsertaskDao;
import com.entity.DailytaskEntity;
import com.entity.UsertaskEntity;
import com.service.DailytaskService;
import com.service.UserexpService;
import com.service.UsertaskService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * 用户任务完成
 */
@Service("usertaskService")
public class UsertaskServiceImpl extends ServiceImpl<UsertaskDao, UsertaskEntity> implements UsertaskService {

	private static final String ACTION_LOGIN = "login";
	private static final String ACTION_BROWSE_ARTICLE = "browse_article";
	private static final String ACTION_COMMENT = "comment";
	private static final String ACTION_LIKE_ARTICLE = "like_article";
	private static final String ACTION_COLLECT_ARTICLE = "collect_article";

	private static final Map<String, Long> DEFAULT_ACTION_TASK_ID = new LinkedHashMap<String, Long>();

	static {
		DEFAULT_ACTION_TASK_ID.put(ACTION_LOGIN, 1L);
		DEFAULT_ACTION_TASK_ID.put(ACTION_BROWSE_ARTICLE, 2L);
		DEFAULT_ACTION_TASK_ID.put(ACTION_COMMENT, 3L);
		DEFAULT_ACTION_TASK_ID.put(ACTION_LIKE_ARTICLE, 4L);
		DEFAULT_ACTION_TASK_ID.put(ACTION_COLLECT_ARTICLE, 5L);
	}

	@Autowired
	private DailytaskService dailytaskService;
	@Autowired
	private UserexpService userexpService;

	@Override
	public void completeTask(Long userId, Long taskId) {
		if (userId == null || taskId == null) {
			return;
		}
		DailytaskEntity task = dailytaskService.selectById(taskId);
		if (task == null) {
			return;
		}
		if (isTaskCompleted(userId, taskId)) {
			return;
		}

		UsertaskEntity entity = new UsertaskEntity();
		entity.setUserid(userId);
		entity.setTaskid(taskId);
		entity.setStatus("1");
		entity.setCompletetime(new Date());
		entity.setAddtime(new Date());
		baseMapper.insert(entity);

		userexpService.addExp(userId, task.getExp());
	}

	@Override
	public void completeTaskByAction(Long userId, String actionKey) {
		if (userId == null || actionKey == null || actionKey.trim().isEmpty()) {
			return;
		}
		Long taskId = findTaskIdByAction(actionKey.trim().toLowerCase(Locale.ROOT));
		if (taskId == null) {
			return;
		}
		completeTask(userId, taskId);
	}

	@Override
	public boolean isTaskCompleted(Long userId, Long taskId) {
		if (userId == null || taskId == null) {
			return false;
		}
		List<UsertaskEntity> list = baseMapper.selectList(
			new EntityWrapper<UsertaskEntity>()
				.eq("userid", userId)
				.eq("taskid", taskId)
				.eq("status", "1")
				.last("and date(addtime)=curdate() limit 1")
		);
		return !list.isEmpty();
	}

	private Long findTaskIdByAction(String actionKey) {
		List<DailytaskEntity> enabledTasks = dailytaskService.selectList(new EntityWrapper<DailytaskEntity>().eq("status", "1"));
		if (enabledTasks != null) {
			for (DailytaskEntity task : enabledTasks) {
				if (matchesAction(task, actionKey) && task.getId() != null) {
					return task.getId();
				}
			}
		}
		Long defaultTaskId = DEFAULT_ACTION_TASK_ID.get(actionKey);
		if (defaultTaskId == null) {
			return null;
		}
		if (enabledTasks == null || enabledTasks.isEmpty()) {
			return defaultTaskId;
		}
		for (DailytaskEntity task : enabledTasks) {
			if (defaultTaskId.equals(task.getId())) {
				return defaultTaskId;
			}
		}
		return null;
	}

	private boolean matchesAction(DailytaskEntity task, String actionKey) {
		if (task == null) {
			return false;
		}
		String text = (safeLower(task.getTaskname()) + " " + safeLower(task.getDescription())).trim();
		if (text.isEmpty()) {
			return false;
		}
		if (ACTION_LOGIN.equals(actionKey)) {
			return text.contains("登录") || text.contains("鐧诲綍") || text.contains("login");
		}
		if (ACTION_BROWSE_ARTICLE.equals(actionKey)) {
			return text.contains("浏览") || text.contains("娴忚") || text.contains("阅读") || text.contains("闃呰")
				|| text.contains("文章") || text.contains("article");
		}
		if (ACTION_COMMENT.equals(actionKey)) {
			return text.contains("评论") || text.contains("璇勮") || text.contains("comment");
		}
		if (ACTION_LIKE_ARTICLE.equals(actionKey)) {
			return text.contains("点赞") || text.contains("鐐硅禐") || text.contains("赞")
				|| text.contains("thumbsup") || text.contains("like");
		}
		if (ACTION_COLLECT_ARTICLE.equals(actionKey)) {
			return text.contains("收藏") || text.contains("鏀惰棌") || text.contains("collect")
				|| text.contains("favorite");
		}
		return false;
	}

	private String safeLower(String value) {
		return value == null ? "" : value.toLowerCase(Locale.ROOT);
	}
}
