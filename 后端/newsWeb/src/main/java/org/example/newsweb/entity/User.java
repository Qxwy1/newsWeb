package org.example.newsweb.entity;

import lombok.Data;

@Data
public class User {
    private int id;
    private String email;
    private String password;

    private String username;

    private String sex;

    private String introduction;

    private String createTime;
}
