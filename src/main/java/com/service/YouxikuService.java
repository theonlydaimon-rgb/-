package com.service;

import com.baomidou.mybatisplus.mapper.Wrapper;
import com.baomidou.mybatisplus.service.IService;
import com.entity.YouxikuEntity;
import com.entity.view.YouxikuView;
import com.entity.vo.YouxikuVO;
import com.utils.PageUtils;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

public interface YouxikuService extends IService<YouxikuEntity> {

    PageUtils queryPage(Map<String, Object> params);

    List<YouxikuVO> selectListVO(Wrapper<YouxikuEntity> wrapper);

    YouxikuVO selectVO(@Param("ew") Wrapper<YouxikuEntity> wrapper);

    List<YouxikuView> selectListView(Wrapper<YouxikuEntity> wrapper);

    YouxikuView selectView(@Param("ew") Wrapper<YouxikuEntity> wrapper);

    PageUtils queryPage(Map<String, Object> params, Wrapper<YouxikuEntity> wrapper);
}

