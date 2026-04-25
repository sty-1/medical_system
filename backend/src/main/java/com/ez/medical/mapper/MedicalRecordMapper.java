package com.ez.medical.mapper;

import com.ez.medical.entity.MedicalRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface MedicalRecordMapper {
    MedicalRecord findById(Integer id);
    List<MedicalRecord> findAll();
    List<MedicalRecord> findByPatientId(Integer patientId);
    List<MedicalRecord> findByDoctorId(Integer doctorId);
    int insert(MedicalRecord record);
    int update(MedicalRecord record);
    int deleteById(Integer id);
    int countAll();
    int countByDate(@Param("startDate") String startDate, @Param("endDate") String endDate);
}
