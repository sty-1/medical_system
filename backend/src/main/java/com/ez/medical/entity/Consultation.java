package com.ez.medical.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Consultation {
    private Integer id;
    private Integer patientId;
    private Integer doctorId;
    private String patientName;
    private String doctorName;
    private String status;
    private String symptoms;
    private String diagnosis;
    private String prescription;
    private Integer rating;
    private String comment;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
