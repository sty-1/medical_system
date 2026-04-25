package com.ez.medical.controller;

import com.ez.medical.common.Result;
import com.ez.medical.entity.Prescription;
import com.ez.medical.entity.Doctor;
import com.ez.medical.entity.Patient;
import com.ez.medical.entity.User;
import com.ez.medical.service.PrescriptionService;
import com.ez.medical.mapper.DoctorMapper;
import com.ez.medical.mapper.PatientMapper;
import com.ez.medical.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/prescription")
@CrossOrigin
public class PrescriptionController {

    @Autowired
    private PrescriptionService prescriptionService;

    @Autowired
    private DoctorMapper doctorMapper;

    @Autowired
    private PatientMapper patientMapper;

    @Autowired
    private UserMapper userMapper;

    @GetMapping("/list")
    public Result<List<Prescription>> getAllPrescriptions(HttpServletRequest request) {
        try {
            Integer role = (Integer) request.getAttribute("role");
            Integer userId = (Integer) request.getAttribute("userId");
            List<Prescription> prescriptions;
            if (role == 1) {
                prescriptions = prescriptionService.getAllPrescriptions();
            } else if (role == 2) {
                prescriptions = prescriptionService.getPrescriptionsByDoctorId(userId);
            } else {
                prescriptions = prescriptionService.getPrescriptionsByPatientId(userId);
            }

            for (Prescription p : prescriptions) {
                if (p.getDoctorId() != null) {
                    Doctor doctor = doctorMapper.findById(p.getDoctorId());
                    if (doctor != null && doctor.getUserId() != null) {
                        User user = userMapper.findById(doctor.getUserId());
                        if (user != null) {
                            p.setDoctorName(user.getName());
                        }
                    }
                }
                if (p.getPatientId() != null) {
                    Patient patient = patientMapper.findById(p.getPatientId());
                    if (patient != null && patient.getUserId() != null) {
                        User user = userMapper.findById(patient.getUserId());
                        if (user != null) {
                            p.setPatientName(user.getName());
                        }
                    }
                }
            }
            return Result.success(prescriptions);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/{id}")
    public Result<Prescription> getPrescriptionById(@PathVariable Integer id) {
        try {
            return Result.success(prescriptionService.getPrescriptionById(id));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/create")
    public Result<?> createPrescription(@RequestBody Prescription prescription, HttpServletRequest request) {
        try {
            Integer userId = (Integer) request.getAttribute("userId");
            prescriptionService.createPrescription(prescription, userId);
            return Result.success("创建成功", null);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/update")
    public Result<?> updatePrescription(@RequestBody Prescription prescription) {
        try {
            prescriptionService.updatePrescription(prescription);
            return Result.success("更新成功", null);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/submit/{id}")
    public Result<?> submitForReview(@PathVariable Integer id) {
        try {
            prescriptionService.submitForReview(id);
            return Result.success("提交审核成功", null);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/review")
    public Result<?> reviewPrescription(@RequestBody Map<String, Object> params, HttpServletRequest request) {
        try {
            Integer id = (Integer) params.get("id");
            Integer reviewStatus = (Integer) params.get("reviewStatus");
            String reviewRemark = (String) params.get("reviewRemark");
            Integer reviewerId = (Integer) request.getAttribute("userId");
            prescriptionService.reviewPrescription(id, reviewStatus, reviewRemark, reviewerId);
            return Result.success("审核成功", null);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public Result<?> deletePrescription(@PathVariable Integer id) {
        try {
            prescriptionService.deletePrescription(id);
            return Result.success("删除成功", null);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
