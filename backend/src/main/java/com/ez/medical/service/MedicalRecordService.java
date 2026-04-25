package com.ez.medical.service;

import com.ez.medical.entity.MedicalRecord;
import com.ez.medical.entity.Doctor;
import com.ez.medical.mapper.MedicalRecordMapper;
import com.ez.medical.mapper.DoctorMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class MedicalRecordService {

    @Autowired
    private MedicalRecordMapper medicalRecordMapper;

    @Autowired
    private DoctorMapper doctorMapper;

    public MedicalRecord getRecordById(Integer id) {
        return medicalRecordMapper.findById(id);
    }

    public List<MedicalRecord> getAllRecords() {
        return medicalRecordMapper.findAll();
    }

    public List<MedicalRecord> getRecordsByPatientId(Integer patientId) {
        return medicalRecordMapper.findByPatientId(patientId);
    }

    public List<MedicalRecord> getRecordsByDoctorId(Integer doctorId) {
        return medicalRecordMapper.findByDoctorId(doctorId);
    }

    public void createRecord(MedicalRecord record, Integer userId) {
        Doctor doctor = doctorMapper.findByUserId(userId);
        if (doctor != null) {
            record.setDoctorId(doctor.getId());
        }
        if (record.getStatus() == null) {
            record.setStatus(1);
        }
        record.setCreateTime(LocalDateTime.now());
        record.setUpdateTime(LocalDateTime.now());
        medicalRecordMapper.insert(record);
    }

    public void updateRecord(MedicalRecord record) {
        record.setUpdateTime(LocalDateTime.now());
        medicalRecordMapper.update(record);
    }

    public void deleteRecord(Integer id) {
        medicalRecordMapper.deleteById(id);
    }
}
