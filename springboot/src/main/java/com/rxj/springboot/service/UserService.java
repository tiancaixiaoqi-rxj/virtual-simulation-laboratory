package com.rxj.springboot.service;

import com.rxj.springboot.entity.User;
import com.rxj.springboot.exception.ServiceException;
import com.rxj.springboot.mapper.UserMapper;
import com.rxj.springboot.utils.TokenUtils;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class UserService {

    private final UserMapper userMapper;

    public UserService(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    public void insertUser(User user) {
        userMapper.insert(user);

    }

    public User login(User user) {
        User dbUser = userMapper.selectByUsername(user.getUsername());
        if (dbUser == null) {
            throw new ServiceException("用户名或密码错误");
        }
        if (!user.getPassword().equals(dbUser.getPassword())) {
            throw new ServiceException("用户名或密码错误");
        }
        String token = TokenUtils.createToken(dbUser.getId().toString(), dbUser.getPassword());
        dbUser.setToken(token);
        return dbUser;
    }

    public void updateUser(User user) {
        userMapper.updateUser(user);
    }

    public void deleteUser(Integer id) {
        userMapper.deleteUser(id);
    }

    public void batchdeleteUser(List<Integer> ids) {
        for (Integer id : ids) {
            userMapper.deleteUser(id);
        }
    }

    public List<User> selectAll() {
        return userMapper.selectAll();
    }

    public User selectById(Integer id) {
        return userMapper.selectById(id);
    }

    public List<User> selectByname(String name) {
        return userMapper.selectByName(name);
    }

    public List<User> selectByMore(String username, String name) {
        return userMapper.selectByMore(username, name);
    }

    public List<User> selectByMo(String username, String name) {
        return userMapper.selectByMo(username, name);
    }

    public Map<String, Object> selectByPage(Integer pageNum, Integer pageSize, String username, String name) {
        Integer skipNum = (pageNum - 1) * pageSize;
        Map<String, Object> result = new HashMap<>();
        List<User> userList = userMapper.selectByPage(skipNum, pageSize, username, name);
        Integer total = userMapper.selectCountByPage(username, name);
        result.put("list", userList);
        result.put("total", total);
        return result;
    }

    public User register(User user) {
        User dbUser = userMapper.selectByUsername(user.getUsername());
        if (dbUser != null) {
                throw new ServiceException("用户名已存在");
        }
        user.setName(user.getUsername());
        userMapper.insert(user);
        return user;
    }

    // 新增：保存实验时间
    public void saveLabTime(Integer userId, Long durationMs) {
        if (userId == null || durationMs == null) {
            throw new ServiceException("参数不能为空");
        }
        userMapper.updateLabTime(userId, durationMs);
    }

    // 新增：获取实验排行榜
    public List<User> getLabRanking() {
        return userMapper.selectUsersWithLabTime();
    }

    // 新增：获取用户实验记录
    public User getUserWithLabTime(Integer userId) {
        return userMapper.selectById(userId);
    }
}