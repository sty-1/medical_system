package com.ez.medical.mapper;

import com.ez.medical.entity.Doctor;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

@Mapper
public interface DoctorMapper {
    Doctor findByUserId(Integer userId);
    Doctor findById(Integer id);
    List<Doctor> findAll();
    int insert(Doctor doctor);
    int update(Doctor doctor);
    void deleteById(Integer id);
    int countAll();
    int countByDepartment(String department);
    List<Map<String, Object>> countGroupByDepartment();
}
