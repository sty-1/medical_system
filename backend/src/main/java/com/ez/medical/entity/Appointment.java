package com.ez.medical.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class Appointment {
    private Integer id;
    private Integer patientId;
    private Integer doctorId;
    private String doctorName;
    private String patientName;
    private String department;
    private LocalDateTime appointmentTime;
    private String status;
    private String reason;
    private BigDecimal fee;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
