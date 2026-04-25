package com.ez.medical.mapper;

import com.ez.medical.entity.Consultation;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

@Mapper
public interface ConsultationMapper {
    Consultation findById(Integer id);
    List<Consultation> findAll();
    List<Consultation> findByPatientId(Integer patientId);
    List<Consultation> findByDoctorId(Integer doctorId);
    List<Consultation> findByStatus(String status);
    List<Consultation> findPendingByDoctorId(Integer doctorId);
    List<Consultation> findActiveByDoctorId(Integer doctorId);
    List<Consultation> findActiveByPatientId(Integer patientId);
    int insert(Consultation consultation);
    int update(Consultation consultation);
    int deleteById(Integer id);
    int countAll();
    int countByDate(@Param("startDate") String startDate, @Param("endDate") String endDate);
    List<Map<String, Object>> countGroupByDate(@Param("startDate") String startDate, @Param("endDate") String endDate);
}
