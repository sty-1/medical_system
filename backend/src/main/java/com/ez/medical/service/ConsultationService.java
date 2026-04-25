package com.ez.medical.service;

import com.ez.medical.entity.Consultation;
import com.ez.medical.entity.Doctor;
import com.ez.medical.entity.Patient;
import com.ez.medical.mapper.ConsultationMapper;
import com.ez.medical.mapper.DoctorMapper;
import com.ez.medical.mapper.PatientMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ConsultationService {

    @Autowired
    private ConsultationMapper consultationMapper;

    @Autowired
    private DoctorMapper doctorMapper;

    @Autowired
    private PatientMapper patientMapper;

    public List<Consultation> getAllConsultations() {
        return consultationMapper.findAll();
    }

    public List<Consultation> getConsultationsByPatientId(Integer userId) {
        Patient patient = patientMapper.findByUserId(userId);
        if (patient != null) {
            return consultationMapper.findByPatientId(patient.getId());
        }
        return List.of();
    }

    public List<Consultation> getConsultationsByDoctorId(Integer userId) {
        Doctor doctor = doctorMapper.findByUserId(userId);
        if (doctor != null) {
            return consultationMapper.findByDoctorId(doctor.getId());
        }
        return List.of();
    }

    public List<Consultation> getConsultationsByStatus(String status) {
        return consultationMapper.findByStatus(status);
    }

    public List<Consultation> getPendingConsultations(Integer doctorId) {
        return consultationMapper.findPendingByDoctorId(doctorId);
    }

    public List<Consultation> getActiveConsultationsByDoctorUserId(Integer userId) {
        Doctor doctor = doctorMapper.findByUserId(userId);
        if (doctor != null) {
            return consultationMapper.findActiveByDoctorId(doctor.getId());
        }
        return List.of();
    }

    public List<Consultation> getActiveConsultationsByPatientUserId(Integer userId) {
        Patient patient = patientMapper.findByUserId(userId);
        if (patient != null) {
            return consultationMapper.findActiveByPatientId(patient.getId());
        }
        return List.of();
    }

    public Consultation getConsultationById(Integer id) {
        return consultationMapper.findById(id);
    }

    public void updateRating(Integer id, Integer rating, String comment) {
        Consultation consultation = consultationMapper.findById(id);
        consultation.setRating(rating);
        consultation.setComment(comment);
        consultation.setUpdateTime(LocalDateTime.now());
        consultationMapper.update(consultation);
    }

    public void deleteConsultation(Integer id) {
        consultationMapper.deleteById(id);
    }
}
