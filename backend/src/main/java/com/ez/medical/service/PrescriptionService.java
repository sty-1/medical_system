package com.ez.medical.service;

import com.ez.medical.entity.Prescription;
import com.ez.medical.entity.Doctor;
import com.ez.medical.entity.Patient;
import com.ez.medical.mapper.PrescriptionMapper;
import com.ez.medical.mapper.DoctorMapper;
import com.ez.medical.mapper.PatientMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class PrescriptionService {

    @Autowired
    private PrescriptionMapper prescriptionMapper;

    @Autowired
    private DoctorMapper doctorMapper;

    @Autowired
    private PatientMapper patientMapper;

    public List<Prescription> getAllPrescriptions() {
        return prescriptionMapper.findAll();
    }

    public List<Prescription> getPrescriptionsByPatientId(Integer userId) {
        Patient patient = patientMapper.findByUserId(userId);
        if (patient != null) {
            return prescriptionMapper.findByPatientId(patient.getId());
        }
        return List.of();
    }

    public List<Prescription> getPrescriptionsByDoctorId(Integer userId) {
        Doctor doctor = doctorMapper.findByUserId(userId);
        if (doctor != null) {
            return prescriptionMapper.findByDoctorId(doctor.getId());
        }
        return List.of();
    }

    public List<Prescription> getPrescriptionsByStatus(Integer status) {
        return prescriptionMapper.findByStatus(status);
    }

    public Prescription getPrescriptionById(Integer id) {
        return prescriptionMapper.findById(id);
    }

    public void createPrescription(Prescription prescription, Integer userId) {
        Doctor doctor = doctorMapper.findByUserId(userId);
        if (doctor != null) {
            prescription.setDoctorId(doctor.getId());
        }
        prescription.setPrescriptionNo("RX" + System.currentTimeMillis());
        prescription.setCreateTime(LocalDateTime.now());
        prescription.setUpdateTime(LocalDateTime.now());
        prescription.setStatus(1);
        prescription.setReviewStatus(0);
        prescriptionMapper.insert(prescription);
    }

    public void updatePrescription(Prescription prescription) {
        prescription.setUpdateTime(LocalDateTime.now());
        prescriptionMapper.update(prescription);
    }

    public void submitForReview(Integer id) {
        Prescription prescription = prescriptionMapper.findById(id);
        prescription.setStatus(2);
        prescription.setReviewStatus(0);
        prescription.setUpdateTime(LocalDateTime.now());
        prescriptionMapper.update(prescription);
    }

    public void reviewPrescription(Integer id, Integer reviewStatus, String reviewRemark, Integer reviewerId) {
        Prescription prescription = prescriptionMapper.findById(id);
        prescription.setReviewStatus(reviewStatus);
        prescription.setReviewRemark(reviewRemark);
        prescription.setReviewerId(reviewerId);
        prescription.setReviewTime(LocalDateTime.now());
        prescription.setUpdateTime(LocalDateTime.now());
        prescriptionMapper.update(prescription);
    }

    public void deletePrescription(Integer id) {
        prescriptionMapper.deleteById(id);
    }
}
