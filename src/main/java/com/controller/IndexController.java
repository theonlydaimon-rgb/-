package com.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import com.annotation.IgnoreAuth;

/**
 * 首页控制器
 * 用于处理根路径的请求，重定向到首页
 */
@Controller
public class IndexController {

    /**
     * 处理根路径请求，重定向到首页
     */
    @IgnoreAuth
    @RequestMapping({"/", "/springboot49c2c"})
    public void index(HttpServletResponse response) throws IOException {
        response.sendRedirect("/springboot49c2c/front/index.html");
    }
}
