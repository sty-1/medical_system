package com.ez.medical.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Supplier {
    private Integer id;
    private String name;
    private String address;
    private Double latitude;
    private Double longitude;
    private String contact;
    private String phone;
    private Integer status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
