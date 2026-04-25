package com.ez.medical.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Department {
    private Integer id;
    private String name;
    private Integer parentId;
    private String description;
    private String image;
    private Integer sortOrder;
    private Integer status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
