package com.service.impl;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.dao.AchievementDao;
import com.dao.DiscussyouxiwenzhangDao;
import com.dao.UserachievementDao;
import com.dao.UserexpDao;
import com.dao.UsertaskDao;
import com.dao.YouxipfDao;
import com.entity.AchievementEntity;
import com.entity.DiscussyouxiwenzhangEntity;
import com.entity.UserachievementEntity;
import com.entity.UserexpEntity;
import com.entity.UsertaskEntity;
import com.entity.YouxipfEntity;
import com.service.UserachievementService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Service("userachievementService")
public class UserachievementServiceImpl extends ServiceImpl<UserachievementDao, UserachievementEntity> implements UserachievementService {

	@Autowired
	private AchievementDao achievementDao;
	@Autowired
	private UserexpDao userexpDao;
	@Autowired
	private YouxipfDao youxipfDao;
	@Autowired
	private DiscussyouxiwenzhangDao discussyouxiwenzhangDao;
	@Autowired
	private UsertaskDao usertaskDao;

	@Override
	public void grantAchievement(Long userId, Long achievementId) {
		if (hasAchievement(userId, achievementId)) {
			return;
		}
		UserachievementEntity entity = new UserachievementEntity();
		entity.setUserid(userId);
		entity.setAchievementid(achievementId);
		entity.setObtaintime(new Date());
		entity.setAddtime(new Date());
		baseMapper.insert(entity);
	}

	@Override
	public boolean hasAchievement(Long userId, Long achievementId) {
		List<UserachievementEntity> list = baseMapper.selectList(
			new EntityWrapper<UserachievementEntity>()
				.eq("userid", userId)
				.eq("achievementid", achievementId)
				.last("limit 1")
		);
		return !list.isEmpty();
	}

	@Override
	public void syncUserAchievements(Long userId) {
		List<UserexpEntity> expList = userexpDao.selectList(new EntityWrapper<UserexpEntity>().eq("userid", userId).last("limit 1"));
		UserexpEntity userexp = expList.isEmpty() ? null : expList.get(0);
		int exp = userexp == null || userexp.getExp() == null ? 0 : userexp.getExp();
		int scoreCount = youxipfDao.selectCount(new EntityWrapper<YouxipfEntity>().eq("userid", userId));
		int commentCount = discussyouxiwenzhangDao.selectCount(new EntityWrapper<DiscussyouxiwenzhangEntity>().eq("userid", userId));
		int taskCount = usertaskDao.selectCount(new EntityWrapper<UsertaskEntity>().eq("userid", userId).eq("status", "1"));

		List<AchievementEntity> achievements = achievementDao.selectList(new EntityWrapper<AchievementEntity>().eq("status", "1"));
		for (AchievementEntity achievement : achievements) {
			if (achievementMatches(achievement.getCondition(), achievement.getDescription(), exp, scoreCount, commentCount, taskCount)) {
				grantAchievement(userId, achievement.getId());
			}
		}
	}

	@Override
	public List<AchievementEntity> getUserAchievementDetails(Long userId) {
		List<UserachievementEntity> relations = baseMapper.selectList(new EntityWrapper<UserachievementEntity>().eq("userid", userId));
		List<AchievementEntity> result = new ArrayList<AchievementEntity>();
		for (UserachievementEntity relation : relations) {
			AchievementEntity achievement = achievementDao.selectById(relation.getAchievementid());
			if (achievement != null) {
				result.add(achievement);
			}
		}
		return result;
	}

	private boolean achievementMatches(String condition, String description, int exp, int scoreCount, int commentCount, int taskCount) {
		if ((condition == null || condition.trim().isEmpty()) && (description == null || description.trim().isEmpty())) {
			return false;
		}
		String normalized = condition == null ? "" : condition.trim().toUpperCase().replace(" ", "");
		String desc = description == null ? "" : description.trim().toUpperCase().replace(" ", "");
		if (normalized.startsWith("EXP>=")) {
			return exp >= parseNumber(normalized.substring(5));
		}
		if (normalized.startsWith("SCORE_COUNT>=")) {
			return scoreCount >= parseNumber(normalized.substring("SCORE_COUNT>=".length()));
		}
		if (normalized.startsWith("COMMENT_COUNT>=")) {
			return commentCount >= parseNumber(normalized.substring("COMMENT_COUNT>=".length()));
		}
		if (normalized.startsWith("TASK_COUNT>=")) {
			return taskCount >= parseNumber(normalized.substring("TASK_COUNT>=".length()));
		}

		// 兼容旧描述规则
		if (desc.contains("评论") && desc.matches(".*\\d+.*")) {
			return commentCount >= parseFirstNumber(desc);
		}
		if ((desc.contains("点赞") || desc.contains("评分")) && desc.matches(".*\\d+.*")) {
			return scoreCount >= parseFirstNumber(desc);
		}
		if ((desc.contains("任务") || desc.contains("登录")) && desc.matches(".*\\d+.*")) {
			return taskCount >= parseFirstNumber(desc);
		}
		if ((desc.contains("经验") || desc.contains("等级")) && desc.matches(".*\\d+.*")) {
			return exp >= parseFirstNumber(desc);
		}
		return false;
	}

	private int parseNumber(String value) {
		try {
			return Integer.parseInt(value);
		} catch (Exception e) {
			return Integer.MAX_VALUE;
		}
	}

	private int parseFirstNumber(String text) {
		String digits = text.replaceAll("[^0-9]", " ").trim();
		if (digits.isEmpty()) {
			return Integer.MAX_VALUE;
		}
		String first = digits.split("\\s+")[0];
		return parseNumber(first);
	}
}
