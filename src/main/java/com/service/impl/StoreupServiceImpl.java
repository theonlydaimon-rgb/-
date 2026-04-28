package com.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.Map;
import java.util.List;
import java.util.HashMap;

import com.baomidou.mybatisplus.mapper.Wrapper;
import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.plugins.Page;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.utils.PageUtils;
import com.utils.Query;


import com.dao.StoreupDao;
import com.entity.StoreupEntity;
import com.service.StoreupService;
import com.service.YouxiwenzhangService;
import com.service.NewsService;
import com.entity.vo.StoreupVO;
import com.entity.view.StoreupView;

@Service("storeupService")
public class StoreupServiceImpl extends ServiceImpl<StoreupDao, StoreupEntity> implements StoreupService {
	
	@Autowired
	private YouxiwenzhangService youxiwenzhangService;
	@Autowired
	private NewsService newsService;
	
    public boolean insert(StoreupEntity entity) {
        boolean result = super.insert(entity);
        if (result) {
            updateCollectNum(entity.getTablename(), entity.getRefid(), 1);
        }
        return result;
    }
    
    public boolean deleteById(Long id) {
        StoreupEntity entity = this.selectById(id);
        boolean result = super.deleteById(id);
        if (result && entity != null) {
            updateCollectNum(entity.getTablename(), entity.getRefid(), -1);
        }
        return result;
    }
    
    private void updateCollectNum(String tableName, Long refid, int change) {
        if ("youxiwenzhang".equals(tableName)) {
            com.entity.YouxiwenzhangEntity youxiwenzhang = youxiwenzhangService.selectById(refid);
            youxiwenzhang.setCollectnum(youxiwenzhang.getCollectnum() + change);
            youxiwenzhangService.updateById(youxiwenzhang);
        } else if ("news".equals(tableName)) {
            com.entity.NewsEntity news = newsService.selectById(refid);
            news.setCollectnum(news.getCollectnum() + change);
            newsService.updateById(news);
        }
    }
    
    @Override
    public PageUtils queryPage(Map<String, Object> params) {
        Page<StoreupEntity> page = this.selectPage(
                new Query<StoreupEntity>(params).getPage(),
                new EntityWrapper<StoreupEntity>()
        );
        return new PageUtils(page);
    }
    
    @Override
	public PageUtils queryPage(Map<String, Object> params, Wrapper<StoreupEntity> wrapper) {
		  Page<StoreupView> page =new Query<StoreupView>(params).getPage();
	        page.setRecords(baseMapper.selectListView(page,wrapper));
	    	PageUtils pageUtil = new PageUtils(page);
	    	return pageUtil;
 	}
    
    @Override
	public List<StoreupVO> selectListVO(Wrapper<StoreupEntity> wrapper) {
 		return baseMapper.selectListVO(wrapper);
	}
	
	@Override
	public StoreupVO selectVO(Wrapper<StoreupEntity> wrapper) {
 		return baseMapper.selectVO(wrapper);
	}
	
	@Override
	public List<StoreupView> selectListView(Wrapper<StoreupEntity> wrapper) {
		return baseMapper.selectListView(wrapper);
	}

	@Override
	public StoreupView selectView(Wrapper<StoreupEntity> wrapper) {
		return baseMapper.selectView(wrapper);
	}


}
