package com.ez.medical.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class Medicine {
    private Integer id;
    private String code;
    private String name;
    private String image;
    private String specification;
    private String unit;
    private BigDecimal price;
    private Integer stock;
    private Integer warningStock;
    private String type;
    private String supplier;
    private LocalDateTime expiryDate;
    private Integer status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
