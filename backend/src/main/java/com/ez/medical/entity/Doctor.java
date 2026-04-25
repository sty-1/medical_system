package com.ez.medical.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class Doctor {
    private Integer id;
    private Integer userId;
    private String name;
    private Integer departmentId;
    private String department;
    private String title;
    private String specialty;
    private String description;
    private Integer status;
    private Integer onlineStatus;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
