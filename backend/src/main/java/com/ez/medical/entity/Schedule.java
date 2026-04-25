package com.ez.medical.entity;

import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class Schedule {
    private Integer id;
    private Integer doctorId;
    private String doctorName;
    private LocalDate scheduleDate;
    private String timeSlot;
    private Integer totalSlots;
    private Integer usedSlots;
    private Integer status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
