package com.ez.medical.mapper;

import com.ez.medical.entity.Appointment;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

@Mapper
public interface AppointmentMapper {
    Appointment findById(Integer id);
    List<Appointment> findAll();
    List<Appointment> findByPatientId(Integer patientId);
    List<Appointment> findByDoctorId(Integer doctorId);
    int insert(Appointment appointment);
    int update(Appointment appointment);
    int deleteById(Integer id);
    int countAll();
    int countByDate(@Param("startDate") String startDate, @Param("endDate") String endDate);
    int countByStatusAndDate(@Param("status") String status, @Param("startDate") String startDate, @Param("endDate") String endDate);
    List<Map<String, Object>> countGroupByDate(@Param("startDate") String startDate, @Param("endDate") String endDate);
    List<Map<String, Object>> countGroupByStatus();
}
