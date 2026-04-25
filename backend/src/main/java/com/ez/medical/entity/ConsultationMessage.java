package com.ez.medical.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ConsultationMessage {
    private Integer id;
    private Integer consultationId;
    private Integer senderId;
    private Integer senderRole;
    private String messageType;
    private String content;
    private LocalDateTime createTime;
    private String senderName;
}
