package com.service;

import com.baomidou.mybatisplus.service.IService;
import com.entity.UserexpEntity;

/**
 * 用户经验表
 * 
 * @author 
 * @email 
 * @date 2026-04-20 12:00:00
 */
public interface UserexpService extends IService<UserexpEntity> {

	/**
	 * 获取用户经验信息
	 */
	UserexpEntity getByUserId(Long userId);

	/**
	 * 增加用户经验
	 */
	void addExp(Long userId, Integer exp);

}
