package com.service.impl;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.dao.UserexpDao;
import com.entity.UserexpEntity;
import com.entity.UserlevelEntity;
import com.service.UserachievementService;
import com.service.UserexpService;
import com.service.UserlevelService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service("userexpService")
public class UserexpServiceImpl extends ServiceImpl<UserexpDao, UserexpEntity> implements UserexpService {

	@Autowired
	private UserlevelService userlevelService;
	@Autowired
	private UserachievementService userachievementService;

	@Override
	public UserexpEntity getByUserId(Long userId) {
		List<UserexpEntity> list = baseMapper.selectList(
			new EntityWrapper<UserexpEntity>()
				.eq("userid", userId)
				.last("limit 1")
		);
		UserexpEntity entity = list.isEmpty() ? null : list.get(0);
		if (entity == null) {
			entity = new UserexpEntity();
			entity.setId(new Date().getTime() + (long) Math.floor(Math.random() * 1000));
			entity.setUserid(userId);
			entity.setExp(0);
			UserlevelEntity defaultLevel = userlevelService.getLevelByExp(0);
			entity.setLevelid(defaultLevel == null ? 1L : defaultLevel.getId());
			entity.setAddtime(new Date());
			baseMapper.insert(entity);
		}
		return entity;
	}

	@Override
	public void addExp(Long userId, Integer exp) {
		UserexpEntity entity = getByUserId(userId);
		int currentExp = entity.getExp() == null ? 0 : entity.getExp();
		entity.setExp(currentExp + (exp == null ? 0 : exp));
		UserlevelEntity level = userlevelService.getLevelByExp(entity.getExp());
		if (level != null) {
			entity.setLevelid(level.getId());
		}
		baseMapper.updateById(entity);
		userachievementService.syncUserAchievements(userId);
	}
}
