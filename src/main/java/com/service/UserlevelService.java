package com.service;

import com.baomidou.mybatisplus.service.IService;
import com.entity.UserlevelEntity;

/**
 * 用户等级表
 * 
 * @author 
 * @email 
 * @date 2026-04-20 12:00:00
 */
public interface UserlevelService extends IService<UserlevelEntity> {

	/**
	 * 根据经验值获取等级
	 */
	UserlevelEntity getLevelByExp(Integer exp);

}
