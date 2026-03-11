package com.rxj.springboot.controller;
import com.rxj.springboot.common.Result;
import com.rxj.springboot.entity.User;
import com.rxj.springboot.service.UserService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

//提供接口返回数据
@RestController()
public class WebController {

    @Resource
    UserService userService;

    @GetMapping("/")
    public Result hello(){return Result.success("success");}


    @PostMapping("/login")
    public Result login(@RequestBody User user) {
        if(user.getUsername()== null || user.getPassword()==null ){
            return Result.error("输入数据不合法");
        }
        User dbuser=userService.login(user);
        return Result.success(dbuser);
    }

    @PostMapping("/register")
    public Result register(@RequestBody User user) {
        if(user.getUsername()== null || user.getPassword()==null ){
            return Result.error("输入数据不合法");
        }
        if(user.getUsername().length()<3||user.getUsername().length()>20 || user.getPassword().length()<6){
            return Result.error("输入数据不合法");
        }
        User dbuser=userService.register(user);
        return Result.success(dbuser);
    }

    @PostMapping("/saveLabTime")
    public Result saveLabTime(@RequestBody Map<String, Object> request) {
        try {
            Integer userId = (Integer) request.get("userId");
            Long durationMs = Long.valueOf(request.get("durationMs").toString());

            userService.saveLabTime(userId, durationMs);

            // 返回更新后的用户信息
            User user = userService.getUserWithLabTime(userId);
            return Result.success(user);

        } catch (Exception e) {
            return Result.error("保存失败: " + e.getMessage());
        }
    }

    // 新增：获取实验排行榜
    @GetMapping("/labRanking")
    public Result getLabRanking() {
        try {
            List<User> ranking = userService.getLabRanking();
            return Result.success(ranking);
        } catch (Exception e) {
            return Result.error("获取排行榜失败: " + e.getMessage());
        }
    }
}
