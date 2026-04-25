package com.ez.medical.controller;

import com.ez.medical.common.Result;
import com.ez.medical.entity.Consultation;
import com.ez.medical.entity.ConsultationMessage;
import com.ez.medical.entity.Doctor;
import com.ez.medical.entity.Patient;
import com.ez.medical.entity.User;
import com.ez.medical.service.ConsultationService;
import com.ez.medical.mapper.ConsultationMessageMapper;
import com.ez.medical.mapper.DoctorMapper;
import com.ez.medical.mapper.PatientMapper;
import com.ez.medical.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/consultation")
@CrossOrigin
public class ConsultationController {

    @Autowired
    private ConsultationService consultationService;

    @Autowired
    private ConsultationMessageMapper consultationMessageMapper;

    @Autowired
    private DoctorMapper doctorMapper;

    @Autowired
    private PatientMapper patientMapper;

    @Autowired
    private UserMapper userMapper;

    @GetMapping("/list")
    public Result<List<Consultation>> getAllConsultations(HttpServletRequest request) {
        try {
            Integer role = (Integer) request.getAttribute("role");
            Integer userId = (Integer) request.getAttribute("userId");
            List<Consultation> consultations;
            if (role == 1) {
                consultations = consultationService.getAllConsultations();
            } else if (role == 2) {
                consultations = consultationService.getConsultationsByDoctorId(userId);
            } else {
                consultations = consultationService.getConsultationsByPatientId(userId);
            }

            for (Consultation c : consultations) {
                fillConsultationNames(c);
            }
            return Result.success(consultations);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/{id}")
    public Result<Consultation> getConsultationById(@PathVariable Integer id) {
        try {
            Consultation c = consultationService.getConsultationById(id);
            if (c != null) {
                fillConsultationNames(c);
            }
            return Result.success(c);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/{consultationId}/messages")
    public Result<List<ConsultationMessage>> getMessages(@PathVariable Integer consultationId) {
        try {
            List<ConsultationMessage> messages = consultationMessageMapper.findByConsultationId(consultationId);
            for (ConsultationMessage msg : messages) {
                User sender = userMapper.findById(msg.getSenderId());
                if (sender != null) {
                    msg.setSenderName(sender.getName());
                }
            }
            return Result.success(messages);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/doctors")
    public Result<List<Doctor>> getAvailableDoctors() {
        try {
            List<Doctor> doctors = doctorMapper.findAll();
            for (Doctor d : doctors) {
                if (d.getUserId() != null) {
                    User user = userMapper.findById(d.getUserId());
                    if (user != null) {
                        d.setName(user.getName());
                    }
                }
            }
            return Result.success(doctors);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/pending")
    public Result<List<Consultation>> getPendingConsultations(HttpServletRequest request) {
        try {
            Integer userId = (Integer) request.getAttribute("userId");
            Doctor doctor = doctorMapper.findByUserId(userId);
            if (doctor == null) {
                return Result.success(List.of());
            }
            List<Consultation> consultations = consultationService.getPendingConsultations(doctor.getId());
            for (Consultation c : consultations) {
                fillConsultationNames(c);
            }
            return Result.success(consultations);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/active")
    public Result<List<Consultation>> getActiveConsultations(HttpServletRequest request) {
        try {
            Integer role = (Integer) request.getAttribute("role");
            Integer userId = (Integer) request.getAttribute("userId");
            List<Consultation> consultations;
            if (role == 2) {
                consultations = consultationService.getActiveConsultationsByDoctorUserId(userId);
            } else if (role == 3) {
                consultations = consultationService.getActiveConsultationsByPatientUserId(userId);
            } else {
                consultations = consultationService.getConsultationsByStatus("1");
            }
            for (Consultation c : consultations) {
                fillConsultationNames(c);
            }
            return Result.success(consultations);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/online")
    public Result<?> setOnlineStatus(@RequestBody Map<String, Object> params, HttpServletRequest request) {
        try {
            Integer userId = (Integer) request.getAttribute("userId");
            Integer onlineStatus = (Integer) params.get("onlineStatus");
            Doctor doctor = doctorMapper.findByUserId(userId);
            if (doctor != null) {
                doctor.setOnlineStatus(onlineStatus);
                doctorMapper.update(doctor);
            }
            return Result.success("状态已更新", null);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/rate")
    public Result<?> rateConsultation(@RequestBody Map<String, Object> params) {
        try {
            Integer id = (Integer) params.get("id");
            Integer rating = (Integer) params.get("rating");
            String comment = (String) params.get("comment");
            consultationService.updateRating(id, rating, comment);
            return Result.success("评价成功", null);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error(e.getMessage());
        }
    }

    private void fillConsultationNames(Consultation c) {
        if (c.getDoctorId() != null) {
            Doctor doctor = doctorMapper.findById(c.getDoctorId());
            if (doctor != null && doctor.getUserId() != null) {
                User user = userMapper.findById(doctor.getUserId());
                if (user != null) {
                    c.setDoctorName(user.getName());
                }
            }
        }
        if (c.getPatientId() != null) {
            Patient patient = patientMapper.findById(c.getPatientId());
            if (patient != null && patient.getUserId() != null) {
                User user = userMapper.findById(patient.getUserId());
                if (user != null) {
                    c.setPatientName(user.getName());
                }
            }
        }
    }
}
