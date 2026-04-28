package com.service;

import com.baomidou.mybatisplus.service.IService;
import com.entity.AchievementEntity;
import com.entity.UserachievementEntity;

import java.util.List;

public interface UserachievementService extends IService<UserachievementEntity> {

	void grantAchievement(Long userId, Long achievementId);

	boolean hasAchievement(Long userId, Long achievementId);

	void syncUserAchievements(Long userId);

	List<AchievementEntity> getUserAchievementDetails(Long userId);
}
