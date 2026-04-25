package com.ez.medical.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Prescription {
    private Integer id;
    private String prescriptionNo;
    private Integer patientId;
    private Integer doctorId;
    private String patientName;
    private String doctorName;
    private String diagnosis;
    private String medicines;
    private String usage;
    private String remark;
    private Integer status;
    private Integer reviewStatus;
    private String reviewRemark;
    private Integer reviewerId;
    private LocalDateTime reviewTime;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
