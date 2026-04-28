package com.controller;

import com.annotation.IgnoreAuth;
import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.toolkit.IdWorker;
import com.entity.UserEntity;
import com.service.TokenService;
import com.service.UserService;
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
import java.util.Arrays;
import java.util.Map;
import java.util.Objects;

/**
 * 后台用户
 */
@RequestMapping("users")
@RestController
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private TokenService tokenService;

    @IgnoreAuth
    @RequestMapping(value = "/login")
    public R login(String username, String password, String captcha, HttpServletRequest request) {
        UserEntity user = userService.selectOne(new EntityWrapper<UserEntity>().eq("username", username));
        if (user == null || password == null || !password.equals(user.getPassword())) {
            return R.error("Invalid username or password");
        }

        try {
            String role = user.getRole() == null ? "\u7BA1\u7406\u5458" : user.getRole();
            String token = tokenService.generateToken(user.getId(), username, "users", role);

            request.getSession().setAttribute("userId", user.getId());
            request.getSession().setAttribute("role", role);
            request.getSession().setAttribute("tableName", "users");
            request.getSession().setAttribute("username", user.getUsername());

            return R.ok().put("token", token);
        } catch (Exception e) {
            e.printStackTrace();
            return R.error("Login failed, please check token table schema");
        }
    }

    @IgnoreAuth
    @RequestMapping(value = "/register")
    public R register(@RequestBody UserEntity user) {
        if (userService.selectOne(new EntityWrapper<UserEntity>().eq("username", user.getUsername())) != null) {
            return R.error("User already exists");
        }
        if (user.getId() == null) {
            user.setId(IdWorker.getId());
        }
        userService.insert(user);
        return R.ok();
    }

    @RequestMapping(value = "logout")
    public R logout(HttpServletRequest request) {
        request.getSession().invalidate();
        return R.ok("Logout success");
    }

    @IgnoreAuth
    @RequestMapping(value = "/resetPass")
    public R resetPass(String username, HttpServletRequest request) {
        UserEntity user = userService.selectOne(new EntityWrapper<UserEntity>().eq("username", username));
        if (user == null) {
            return R.error("Account not found");
        }
        user.setPassword("123456");
        userService.update(user, null);
        return R.ok("Password reset to: 123456");
    }

    @RequestMapping("/page")
    public R page(@RequestParam Map<String, Object> params, UserEntity user) {
        EntityWrapper<UserEntity> ew = new EntityWrapper<UserEntity>();
        PageUtils page = userService.queryPage(params, MPUtil.sort(MPUtil.between(MPUtil.allLike(ew, user), params), params));
        return R.ok().put("data", page);
    }

    @RequestMapping("/list")
    public R list(UserEntity user) {
        EntityWrapper<UserEntity> ew = new EntityWrapper<UserEntity>();
        ew.allEq(MPUtil.allEQMapPre(user, "user"));
        return R.ok().put("data", userService.selectListView(ew));
    }

    @RequestMapping("/info/{id}")
    public R info(@PathVariable("id") String id) {
        UserEntity user = userService.selectById(id);
        return R.ok().put("data", user);
    }

    @RequestMapping("/session")
    public R getCurrUser(HttpServletRequest request) {
        Long id = parseSessionUserId(request.getSession().getAttribute("userId"));
        UserEntity user = id == null ? null : userService.selectById(id);
        return R.ok().put("data", user);
    }

    @RequestMapping("/save")
    public R save(@RequestBody UserEntity user) {
        if (userService.selectOne(new EntityWrapper<UserEntity>().eq("username", user.getUsername())) != null) {
            return R.error("User already exists");
        }
        if (user.getId() == null) {
            user.setId(IdWorker.getId());
        }
        userService.insert(user);
        return R.ok();
    }

    @RequestMapping("/add")
    public R add(@RequestBody UserEntity user) {
        return save(user);
    }

    @RequestMapping("/update")
    public R update(@RequestBody UserEntity user) {
        UserEntity exists = userService.selectOne(new EntityWrapper<UserEntity>().eq("username", user.getUsername()));
        if (exists != null && !Objects.equals(exists.getId(), user.getId())) {
            return R.error("Username already exists");
        }
        userService.updateById(user);
        return R.ok();
    }

    @RequestMapping("/delete")
    public R delete(@RequestBody Long[] ids) {
        userService.deleteBatchIds(Arrays.asList(ids));
        return R.ok();
    }

    private Long parseSessionUserId(Object userIdObj) {
        if (userIdObj == null) {
            return null;
        }
        if (userIdObj instanceof Number) {
            return ((Number) userIdObj).longValue();
        }
        try {
            return Long.valueOf(String.valueOf(userIdObj));
        } catch (Exception e) {
            return null;
        }
    }
}
