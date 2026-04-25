package com.ez.medical.service;

import com.ez.medical.entity.Appointment;
import com.ez.medical.entity.Doctor;
import com.ez.medical.mapper.AppointmentMapper;
import com.ez.medical.mapper.DoctorMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class AppointmentService {

    @Autowired
    private AppointmentMapper appointmentMapper;

    @Autowired
    private DoctorMapper doctorMapper;

    public Appointment getAppointmentById(Integer id) {
        return appointmentMapper.findById(id);
    }

    public List<Appointment> getAppointmentsByPatientId(Integer patientId) {
        return appointmentMapper.findByPatientId(patientId);
    }

    public List<Appointment> getAppointmentsByDoctorId(Integer userId) {
        Doctor doctor = doctorMapper.findByUserId(userId);
        if (doctor != null) {
            return appointmentMapper.findByDoctorId(doctor.getId());
        }
        return List.of();
    }

    public List<Appointment> getAllAppointments() {
        return appointmentMapper.findAll();
    }

    public void createAppointment(Appointment appointment) {
        appointment.setStatus("0");
        appointment.setFee(new BigDecimal("50.00"));
        appointment.setCreateTime(LocalDateTime.now());
        appointment.setUpdateTime(LocalDateTime.now());
        appointmentMapper.insert(appointment);
    }

    public void updateAppointment(Appointment appointment) {
        appointment.setUpdateTime(LocalDateTime.now());
        appointmentMapper.update(appointment);
    }

    public void confirmAppointment(Integer id) {
        Appointment appointment = appointmentMapper.findById(id);
        appointment.setStatus("1");
        appointment.setUpdateTime(LocalDateTime.now());
        appointmentMapper.update(appointment);
    }

    public void completeAppointment(Integer id) {
        Appointment appointment = appointmentMapper.findById(id);
        appointment.setStatus("2");
        appointment.setUpdateTime(LocalDateTime.now());
        appointmentMapper.update(appointment);
    }

    public void cancelAppointment(Integer id) {
        Appointment appointment = appointmentMapper.findById(id);
        appointment.setStatus("3");
        appointment.setUpdateTime(LocalDateTime.now());
        appointmentMapper.update(appointment);
    }

    public void updateFee(Integer id, Double fee) {
        Appointment appointment = appointmentMapper.findById(id);
        appointment.setFee(new BigDecimal(fee.toString()));
        appointment.setUpdateTime(LocalDateTime.now());
        appointmentMapper.update(appointment);
    }
}
