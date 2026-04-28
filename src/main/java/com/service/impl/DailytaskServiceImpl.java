package com.service.impl;

import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.dao.DailytaskDao;
import com.entity.DailytaskEntity;
import com.service.DailytaskService;

/**
 * 每日任务表
 * 
 * @author 
 * @email 
 * @date 2026-04-20 12:00:00
 */
@Service("dailytaskService")
public class DailytaskServiceImpl extends ServiceImpl<DailytaskDao, DailytaskEntity> implements DailytaskService {

}
