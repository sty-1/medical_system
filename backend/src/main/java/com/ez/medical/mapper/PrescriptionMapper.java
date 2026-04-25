package com.ez.medical.mapper;

import com.ez.medical.entity.Prescription;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

@Mapper
public interface PrescriptionMapper {
    Prescription findById(Integer id);
    List<Prescription> findAll();
    List<Prescription> findByPatientId(Integer patientId);
    List<Prescription> findByDoctorId(Integer doctorId);
    List<Prescription> findByStatus(Integer status);
    int insert(Prescription prescription);
    int update(Prescription prescription);
    int deleteById(Integer id);
    int countAll();
    int countByDate(@Param("startDate") String startDate, @Param("endDate") String endDate);
    int countByStatusAndDate(@Param("status") Integer status, @Param("startDate") String startDate, @Param("endDate") String endDate);
    int countByStatus(@Param("status") Integer status);
}
