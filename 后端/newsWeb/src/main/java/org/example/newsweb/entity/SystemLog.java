package org.example.newsweb.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class SystemLog {
    private String email;
    private String method;
    private LocalDateTime callTime;
}
