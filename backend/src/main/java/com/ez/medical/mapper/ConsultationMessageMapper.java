package com.ez.medical.mapper;

import com.ez.medical.entity.ConsultationMessage;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;

@Mapper
public interface ConsultationMessageMapper {
    List<ConsultationMessage> findByConsultationId(Integer consultationId);
    void insert(ConsultationMessage message);
    void deleteById(Integer id);
}
