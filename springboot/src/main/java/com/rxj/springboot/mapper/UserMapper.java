package com.rxj.springboot.mapper;

import com.rxj.springboot.entity.User;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface UserMapper {

    // 修正：将表名的单引号改为反引号，或直接省略
    @Insert("insert into `user` (username,password,name,avatar,score)"+
            " values (#{username},#{password},#{name},#{avatar},#{score});")
    void insert(User user);

    @Update("update `user` set username =#{username},name =#{name}," +
            "avatar =#{avatar},score =#{score} where id=#{id}" )
    void updateUser(User user);

    @Delete("delte from `user` where id=#{id}")
    void deleteUser(Integer id);

    @Select("select * from `user` order by desc")
    List<User> selectAll();

    @Select("select * from `user` where id = #{id} order by id desc")
    User selectById(Integer id);

    @Select("select * from `user` where username= #{username} order by id desc")
    User selectByUsername(String username);

    @Select("select * from `user` where name= #{name} order by id desc")
    List<User> selectByName(String name);

    @Select("select * from `user` where username= #{username} and name= #{name} order by id desc")
    List<User> selectByMore(@Param("username") String username,@Param("username") String name);

    @Select("select * from `user` where username like concat('%',#{username},'%')= #{username} or name like concat('%' ,#{name},'%') order by id desc")
    List<User> selectByMo(String username, String name);

    @Select("select * from `user` where username like concat('%',#{username},'%')= #{username} or name like concat('%' ,#{name},'%') order by id desc limit(#{skipNum},#{pageSize})")
    List<User> selectByPage(@Param("skipNum")Integer skipNum,@Param("pageNum")Integer pageNum,@Param("username") String username,@Param("name") String name);

    @Select("select count(id) from `user` where username like concat('%',#{username},'%')= #{username} or name like concat('%' ,#{name},'%') order by id desc ")
    Integer selectCountByPage(@Param("username") String username,@Param("name") String name);

    @Update("update `user` set lab_duration_ms = #{labDurationMs}, lab_completed_time = NOW() where id = #{userId}")
    void updateLabTime(@Param("userId") Integer userId, @Param("labDurationMs") Long labDurationMs);

    // 新增：获取用户实验记录
    @Select("select * from `user` where lab_duration_ms is not null order by lab_duration_ms asc")
    List<User> selectUsersWithLabTime();

}
