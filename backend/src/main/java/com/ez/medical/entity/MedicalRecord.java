package com.ez.medical.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class MedicalRecord {
    private Integer id;
    private Integer patientId;
    private Integer doctorId;
    private Integer appointmentId;
    private String doctorName;
    private String chiefComplaint;
    private String presentIllness;
    private String pastHistory;
    private String physicalExam;
    private String diagnosis;
    private String treatment;
    private String advice;
    private Integer status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
