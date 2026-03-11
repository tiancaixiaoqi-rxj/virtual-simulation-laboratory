package com.rxj.springboot.entity;

import lombok.Data;

@Data
public class User {
    private Integer id;
    private String username;
    private String password;
    private String name;
    private String avatar;
    private String score;
    private String time;
    private String token;
}
