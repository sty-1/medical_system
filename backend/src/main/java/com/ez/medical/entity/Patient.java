package com.ez.medical.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class Patient {
    private Integer id;
    private Integer userId;
    private String name;
    private String phone;
    private String idCard;
    private Integer age;
    private String gender;
    private String address;
    private String emergencyContact;
    private String emergencyPhone;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
