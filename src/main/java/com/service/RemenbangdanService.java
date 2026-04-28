package com.service;

import com.baomidou.mybatisplus.service.IService;
import com.entity.RemenbangdanEntity;

/**
 * 热门榜单
 */
public interface RemenbangdanService extends IService<RemenbangdanEntity> {

	/**
	 * 更新综合热门榜
	 */
	void updateHotRanking();
}
