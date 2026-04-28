package com.service;

import com.baomidou.mybatisplus.service.IService;
import com.entity.UsertaskEntity;

/**
 * 用户任务完成表
 * 
 * @author 
 * @email 
 * @date 2026-04-20 12:00:00
 */
public interface UsertaskService extends IService<UsertaskEntity> {

	/**
	 * 完成任务
	 */
	void completeTask(Long userId, Long taskId);

	/**
	 * 检查任务是否已完成
	 */
	boolean isTaskCompleted(Long userId, Long taskId);

	/**
	 * 根据用户行为自动完成对应每日任务
	 */
	void completeTaskByAction(Long userId, String actionKey);

}
