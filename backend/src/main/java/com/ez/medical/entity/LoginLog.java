package com.ez.medical.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class LoginLog {
    private Integer id;
    private Integer userId;
    private String username;
    private String ip;
    private String device;
    private String status;
    private LocalDateTime loginTime;
}
