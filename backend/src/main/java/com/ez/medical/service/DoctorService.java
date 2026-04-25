package com.ez.medical.service;

import com.ez.medical.entity.Doctor;
import com.ez.medical.mapper.DoctorMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class DoctorService {

    @Autowired
    private DoctorMapper doctorMapper;

    public Doctor getDoctorByUserId(Integer userId) {
        return doctorMapper.findByUserId(userId);
    }

    public Doctor getDoctorById(Integer id) {
        return doctorMapper.findById(id);
    }

    public List<Doctor> getAllDoctors() {
        return doctorMapper.findAll();
    }

    public void createDoctor(Doctor doctor) {
        doctor.setCreateTime(LocalDateTime.now());
        doctor.setUpdateTime(LocalDateTime.now());
        doctorMapper.insert(doctor);
    }

    public void updateDoctor(Doctor doctor) {
        doctor.setUpdateTime(LocalDateTime.now());
        doctorMapper.update(doctor);
    }

    public void deleteDoctor(Integer id) {
        doctorMapper.deleteById(id);
    }
}
