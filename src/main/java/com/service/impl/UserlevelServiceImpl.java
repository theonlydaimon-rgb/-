package com.service.impl;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.dao.UserlevelDao;
import com.entity.UserlevelEntity;
import com.service.UserlevelService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service("userlevelService")
public class UserlevelServiceImpl extends ServiceImpl<UserlevelDao, UserlevelEntity> implements UserlevelService {

	@Override
	public UserlevelEntity getLevelByExp(Integer exp) {
		Integer safeExp = exp == null ? 0 : exp;
		List<UserlevelEntity> list = baseMapper.selectList(
			new EntityWrapper<UserlevelEntity>()
				.le("min_exp", safeExp)
				.ge("max_exp", safeExp)
				.eq("status", "1")
				.orderBy("min_exp", false)
				.last("limit 1")
		);
		if (!list.isEmpty()) {
			return list.get(0);
		}
		List<UserlevelEntity> fallback = baseMapper.selectList(new EntityWrapper<UserlevelEntity>().eq("status", "1").orderBy("max_exp", false).last("limit 1"));
		return fallback.isEmpty() ? null : fallback.get(0);
	}
}
