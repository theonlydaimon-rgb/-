package com.dao;

import com.baomidou.mybatisplus.mapper.BaseMapper;
import com.baomidou.mybatisplus.mapper.Wrapper;
import com.baomidou.mybatisplus.plugins.pagination.Pagination;
import com.entity.YouxikuEntity;
import com.entity.view.YouxikuView;
import com.entity.vo.YouxikuVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface YouxikuDao extends BaseMapper<YouxikuEntity> {

    List<YouxikuVO> selectListVO(@Param("ew") Wrapper<YouxikuEntity> wrapper);

    YouxikuVO selectVO(@Param("ew") Wrapper<YouxikuEntity> wrapper);

    List<YouxikuView> selectListView(@Param("ew") Wrapper<YouxikuEntity> wrapper);

    List<YouxikuView> selectListView(Pagination page, @Param("ew") Wrapper<YouxikuEntity> wrapper);

    YouxikuView selectView(@Param("ew") Wrapper<YouxikuEntity> wrapper);
}

