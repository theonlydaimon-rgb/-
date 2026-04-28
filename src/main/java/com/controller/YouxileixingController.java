package com.controller;

import com.annotation.IgnoreAuth;
import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.mapper.Wrapper;
import com.entity.YouxileixingEntity;
import com.entity.view.YouxileixingView;
import com.service.YouxileixingService;
import com.utils.MPUtil;
import com.utils.PageUtils;
import com.utils.R;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/youxileixing")
public class YouxileixingController {
    @Autowired
    private YouxileixingService youxileixingService;

    @RequestMapping("/page")
    public R page(@RequestParam Map<String, Object> params, YouxileixingEntity youxileixing,
                  HttpServletRequest request) {
        EntityWrapper<YouxileixingEntity> ew = new EntityWrapper<YouxileixingEntity>();
        PageUtils page = youxileixingService.queryPage(params, MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, youxileixing), params), params));
        return R.ok().put("data", page);
    }

    @IgnoreAuth
    @RequestMapping("/list")
    public R list(@RequestParam Map<String, Object> params, YouxileixingEntity youxileixing,
                  HttpServletRequest request) {
        EntityWrapper<YouxileixingEntity> ew = new EntityWrapper<YouxileixingEntity>();
        PageUtils page = youxileixingService.queryPage(params, MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, youxileixing), params), params));
        return R.ok().put("data", page);
    }

    @RequestMapping("/lists")
    public R lists(YouxileixingEntity youxileixing) {
        EntityWrapper<YouxileixingEntity> ew = new EntityWrapper<YouxileixingEntity>();
        ew.allEq(MPUtil.allEQMapPre(youxileixing, "youxileixing"));
        return R.ok().put("data", youxileixingService.selectListView(ew));
    }

    @RequestMapping("/query")
    public R query(YouxileixingEntity youxileixing) {
        EntityWrapper<YouxileixingEntity> ew = new EntityWrapper<YouxileixingEntity>();
        ew.allEq(MPUtil.allEQMapPre(youxileixing, "youxileixing"));
        YouxileixingView youxileixingView = youxileixingService.selectView(ew);
        return R.ok().put("data", youxileixingView);
    }

    @RequestMapping("/info/{id}")
    public R info(@PathVariable("id") Long id) {
        YouxileixingEntity youxileixing = youxileixingService.selectById(id);
        return R.ok().put("data", youxileixing);
    }

    @IgnoreAuth
    @RequestMapping("/detail/{id}")
    public R detail(@PathVariable("id") Long id) {
        YouxileixingEntity youxileixing = youxileixingService.selectById(id);
        return R.ok().put("data", youxileixing);
    }

    @RequestMapping("/save")
    public R save(@RequestBody YouxileixingEntity youxileixing, HttpServletRequest request) {
        youxileixing.setId(new Date().getTime() + Double.valueOf(Math.floor(Math.random() * 1000)).longValue());
        youxileixingService.insert(youxileixing);
        return R.ok();
    }

    @RequestMapping("/add")
    public R add(@RequestBody YouxileixingEntity youxileixing, HttpServletRequest request) {
        youxileixing.setId(new Date().getTime() + Double.valueOf(Math.floor(Math.random() * 1000)).longValue());
        youxileixingService.insert(youxileixing);
        return R.ok();
    }

    @RequestMapping("/update")
    public R update(@RequestBody YouxileixingEntity youxileixing, HttpServletRequest request) {
        youxileixingService.updateById(youxileixing);
        return R.ok();
    }

    @RequestMapping("/delete")
    public R delete(@RequestBody Long[] ids) {
        youxileixingService.deleteBatchIds(Arrays.asList(ids));
        return R.ok();
    }

    @IgnoreAuth
    @RequestMapping("/initCommonTypes")
    public R initCommonTypes() {
        List<String> defaultTypes = Arrays.asList(
            "\u89d2\u8272\u626e\u6f14",
            "\u5c04\u51fb",
            "\u52a8\u4f5c",
            "MOBA",
            "\u7b56\u7565",
            "\u6a21\u62df\u7ecf\u8425",
            "\u5361\u724c\u5bf9\u6218",
            "\u4f53\u80b2\u7ade\u6280",
            "\u7ade\u901f",
            "\u6c99\u76d2",
            "\u5f00\u653e\u4e16\u754c",
            "\u5192\u9669",
            "\u5176\u4ed6"
        );
        int count = 0;
        for (String typeName : defaultTypes) {
            YouxileixingEntity exists = youxileixingService.selectOne(
                new EntityWrapper<YouxileixingEntity>().eq("youxileixing", typeName).last("limit 1")
            );
            if (exists == null) {
                YouxileixingEntity entity = new YouxileixingEntity();
                entity.setId(new Date().getTime() + (long) Math.floor(Math.random() * 1000) + count);
                entity.setYouxileixing(typeName);
                youxileixingService.insert(entity);
                count++;
            }
        }
        return R.ok().put("count", count);
    }

    @RequestMapping("/remind/{columnName}/{type}")
    public R remindCount(@PathVariable("columnName") String columnName, HttpServletRequest request,
                         @PathVariable("type") String type, @RequestParam Map<String, Object> map) {
        map.put("column", columnName);
        map.put("type", type);

        if ("2".equals(type)) {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            Calendar c = Calendar.getInstance();
            if (map.get("remindstart") != null) {
                Integer remindStart = Integer.parseInt(map.get("remindstart").toString());
                c.setTime(new Date());
                c.add(Calendar.DAY_OF_MONTH, remindStart);
                map.put("remindstart", sdf.format(c.getTime()));
            }
            if (map.get("remindend") != null) {
                Integer remindEnd = Integer.parseInt(map.get("remindend").toString());
                c.setTime(new Date());
                c.add(Calendar.DAY_OF_MONTH, remindEnd);
                map.put("remindend", sdf.format(c.getTime()));
            }
        }

        Wrapper<YouxileixingEntity> wrapper = new EntityWrapper<YouxileixingEntity>();
        if (map.get("remindstart") != null) {
            wrapper.ge(columnName, map.get("remindstart"));
        }
        if (map.get("remindend") != null) {
            wrapper.le(columnName, map.get("remindend"));
        }

        int count = youxileixingService.selectCount(wrapper);
        return R.ok().put("count", count);
    }
}
