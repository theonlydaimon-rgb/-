package com.controller;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.entity.AchievementEntity;
import com.entity.DailytaskEntity;
import com.entity.UserachievementEntity;
import com.entity.UserexpEntity;
import com.entity.UserlevelEntity;
import com.entity.YonghuEntity;
import com.service.AchievementService;
import com.service.DailytaskService;
import com.service.UserachievementService;
import com.service.UserexpService;
import com.service.UserlevelService;
import com.service.UsertaskService;
import com.service.YonghuService;
import com.utils.R;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/userlevel")
public class UserlevelController {
	@Autowired
	private UserlevelService userlevelService;
	@Autowired
	private UserexpService userexpService;
	@Autowired
	private DailytaskService dailytaskService;
	@Autowired
	private UsertaskService usertaskService;
	@Autowired
	private AchievementService achievementService;
	@Autowired
	private UserachievementService userachievementService;
	@Autowired
	private YonghuService yonghuService;

	@RequestMapping("/userInfo/{userId}")
	public R userInfo(@PathVariable("userId") Long userId) {
		UserexpEntity userexp = userexpService.getByUserId(userId);
		UserlevelEntity level = userexp == null ? null : userlevelService.selectById(userexp.getLevelid());
		YonghuEntity user = yonghuService.selectById(userId);
		userachievementService.syncUserAchievements(userId);
		Map<String, Object> result = new HashMap<String, Object>();
		result.put("exp", userexp == null ? 0 : userexp.getExp());
		result.put("level", level);
		result.put("user", user);
		result.put("achievements", userachievementService.getUserAchievementDetails(userId));
		return R.ok().put("data", result);
	}

	@RequestMapping("/tasks")
	public R tasks() {
		List<DailytaskEntity> tasks = dailytaskService.selectList(new EntityWrapper<DailytaskEntity>().eq("status", "1"));
		return R.ok().put("tasks", tasks);
	}

	@RequestMapping("/completeTask")
	public R completeTask(@RequestParam Long userId, @RequestParam Long taskId) {
		UserexpEntity userexp = userexpService.getByUserId(userId);
		UserlevelEntity level = userexp == null ? null : userlevelService.selectById(userexp.getLevelid());
		return R.ok("每日任务已改为行为自动识别，无需手动点击完成")
			.put("exp", userexp == null ? 0 : userexp.getExp())
			.put("level", level)
			.put("autoDetect", true)
			.put("completed", usertaskService.isTaskCompleted(userId, taskId));
	}

	@RequestMapping("/taskStatus/{userId}/{taskId}")
	public R taskStatus(@PathVariable("userId") Long userId, @PathVariable("taskId") Long taskId) {
		return R.ok().put("completed", usertaskService.isTaskCompleted(userId, taskId));
	}

	@RequestMapping("/achievements")
	public R achievements() {
		List<AchievementEntity> achievements = achievementService.selectList(new EntityWrapper<AchievementEntity>().eq("status", "1"));
		return R.ok().put("achievements", achievements);
	}

	@RequestMapping("/userAchievements/{userId}")
	public R userAchievements(@PathVariable("userId") Long userId) {
		List<AchievementEntity> achievements = userachievementService.getUserAchievementDetails(userId);
		return R.ok().put("achievements", achievements);
	}

	@RequestMapping("/wearAchievement")
	public R wearAchievement(@RequestParam Long userId, @RequestParam Long achievementId) {
		UserachievementEntity relation = userachievementService.selectOne(
			new EntityWrapper<UserachievementEntity>().eq("userid", userId).eq("achievementid", achievementId)
		);
		if (relation == null) {
			return R.error("请先获得该称号");
		}
		AchievementEntity achievement = achievementService.selectById(achievementId);
		YonghuEntity user = yonghuService.selectById(userId);
		if (user == null || achievement == null) {
			return R.error("参数错误");
		}
		user.setCurrentachievementid(achievementId);
		user.setCurrentachievementname(achievement.getName());
		yonghuService.updateById(user);
		return R.ok().put("user", user);
	}

	@RequestMapping("/cancelAchievement")
	public R cancelAchievement(@RequestParam Long userId) {
		YonghuEntity user = yonghuService.selectById(userId);
		if (user == null) {
			return R.error("用户不存在");
		}
		user.setCurrentachievementid(null);
		user.setCurrentachievementname(null);
		yonghuService.updateById(user);
		return R.ok().put("user", user);
	}
}
