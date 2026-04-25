package com.ez.medical.service;

import com.ez.medical.entity.Patient;
import com.ez.medical.mapper.PatientMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class PatientService {

    @Autowired
    private PatientMapper patientMapper;

    public Patient getPatientByUserId(Integer userId) {
        return patientMapper.findByUserId(userId);
    }

    public Patient getPatientById(Integer id) {
        return patientMapper.findById(id);
    }

    public void createPatient(Patient patient) {
        patient.setCreateTime(LocalDateTime.now());
        patient.setUpdateTime(LocalDateTime.now());
        patientMapper.insert(patient);
    }

    public void updatePatient(Patient patient) {
        patient.setUpdateTime(LocalDateTime.now());
        patientMapper.update(patient);
    }

    public List<Patient> getAllPatients() {
        return patientMapper.findAll();
    }

    public void deletePatient(Integer id) {
        patientMapper.deleteById(id);
    }
}
