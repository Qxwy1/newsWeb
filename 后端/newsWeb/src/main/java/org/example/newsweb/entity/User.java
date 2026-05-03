package org.example.newsweb.entity;

import lombok.Data;

@Data
public class User {
    /* 注：id使用int有溢出风险(上限约21亿)，但实际业务中用户量不会达到该级别 */
    private int id;
    private String email;
    private String password;

    private String username;

    private String sex;

    private String introduction;

    /* 注：createTime为String类型(与其他实体的LocalDateTime不一致)，因为MyBatis直接映射timestamp为字符串 */
    private String createTime;
}
