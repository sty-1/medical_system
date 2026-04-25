package com.ez.medical.mapper;

import com.ez.medical.entity.Patient;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;
import java.util.Map;

@Mapper
public interface PatientMapper {
    Patient findByUserId(Integer userId);
    Patient findById(Integer id);
    List<Patient> findAll();
    int insert(Patient patient);
    int update(Patient patient);
    void deleteById(Integer id);
    int countAll();
    List<Map<String, Object>> countGroupByGender();
}
