package com.entity.view;

import com.baomidou.mybatisplus.annotations.TableName;
import com.entity.YouxikuEntity;
import org.apache.commons.beanutils.BeanUtils;

import java.io.Serializable;
import java.lang.reflect.InvocationTargetException;

@TableName("youxiku")
public class YouxikuView extends YouxikuEntity implements Serializable {
    private static final long serialVersionUID = 1L;

    public YouxikuView() {
    }

    public YouxikuView(YouxikuEntity entity) {
        try {
            BeanUtils.copyProperties(this, entity);
        } catch (IllegalAccessException | InvocationTargetException e) {
            e.printStackTrace();
        }
    }
}

