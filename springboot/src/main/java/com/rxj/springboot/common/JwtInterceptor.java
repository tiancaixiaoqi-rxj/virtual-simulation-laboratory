package com.rxj.springboot.common;

import cn.hutool.core.util.StrUtil;
import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTVerifier;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTDecodeException;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.rxj.springboot.entity.User;
import com.rxj.springboot.exception.ServiceException;
import com.rxj.springboot.mapper.UserMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.annotation.Resource;


public class JwtInterceptor implements HandlerInterceptor {

    @Resource
    private UserMapper userMapper;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 1. 从请求头或参数中获取 token
        String token = request.getHeader("token");
        if (StrUtil.isBlank(token)) {
            token = request.getParameter("token");
        }

//        // 2. 处理不需要鉴权的情况（通过自定义注解放行，示例逻辑，需确保 AuthAccess 注解存在）
//        if (handler instanceof HandlerMethod) {
//            AuthAccess annotation = ((HandlerMethod) handler).getMethodAnnotation(AuthAccess.class);
//            if (annotation != null) {
//                return true;
//            }
//        }

        // 3. 执行认证：token 为空校验
        if (StrUtil.isBlank(token)) {
            throw new ServiceException("401", "请登录");
        }

        // 4. 解析 token 中的 user id
        String userId;
        try {
            userId = JWT.decode(token).getAudience().get(0);
        } catch (JWTDecodeException e) {
            throw new ServiceException("401", "请登录");
        }

        // 5. 根据 user id 查询数据库
        User user = userMapper.selectById(Integer.valueOf(userId));
        if (user == null) {
            throw new ServiceException("401", "请登录");
        }

        // 6. 用用户密码校验 token（基于 HMAC256 算法，需确保密码正确存储且未被篡改）
        JWTVerifier jwtVerifier = JWT.require(Algorithm.HMAC256(user.getPassword())).build();
        try {
            jwtVerifier.verify(token);
        } catch (JWTVerificationException e) {
            throw new ServiceException("401", "请登录");
        }

        // 7. 校验通过，放行请求
        return true;
    }

    // 注意：如果项目中实际用到了 AuthAccess 注解，需确保该注解类存在，示例如下（可根据实际调整）
    // @Target(ElementType.METHOD)
    // @Retention(RetentionPolicy.RUNTIME)
    // public @interface AuthAccess {
    // }
}