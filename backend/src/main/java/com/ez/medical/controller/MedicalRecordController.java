package com.ez.medical.controller;

import com.ez.medical.common.Result;
import com.ez.medical.entity.MedicalRecord;
import com.ez.medical.entity.Patient;
import com.ez.medical.entity.Doctor;
import com.ez.medical.entity.User;
import com.ez.medical.service.MedicalRecordService;
import com.ez.medical.service.PatientService;
import com.ez.medical.mapper.DoctorMapper;
import com.ez.medical.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

@RestController
@RequestMapping("/api/record")
@CrossOrigin
public class MedicalRecordController {

    @Autowired
    private MedicalRecordService medicalRecordService;

    @Autowired
    private PatientService patientService;

    @Autowired
    private DoctorMapper doctorMapper;

    @Autowired
    private UserMapper userMapper;

    @GetMapping("/list")
    public Result<List<MedicalRecord>> getRecords(HttpServletRequest request) {
        try {
            Integer role = (Integer) request.getAttribute("role");
            Integer userId = (Integer) request.getAttribute("userId");
            List<MedicalRecord> records;
            
            if (role == 1) {
                records = medicalRecordService.getAllRecords();
            } else if (role == 2) {
                Doctor doctor = doctorMapper.findByUserId(userId);
                if (doctor != null) {
                    records = medicalRecordService.getRecordsByDoctorId(doctor.getId());
                } else {
                    records = List.of();
                }
            } else {
                Patient patient = patientService.getPatientByUserId(userId);
                if (patient != null) {
                    records = medicalRecordService.getRecordsByPatientId(patient.getId());
                } else {
                    records = List.of();
                }
            }
            
            for (MedicalRecord record : records) {
                if (record.getDoctorId() != null) {
                    Doctor doctor = doctorMapper.findById(record.getDoctorId());
                    if (doctor != null && doctor.getUserId() != null) {
                        User user = userMapper.findById(doctor.getUserId());
                        if (user != null) {
                            record.setDoctorName(user.getName());
                        }
                    }
                }
            }
            
            return Result.success(records);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/{id}")
    public Result<MedicalRecord> getRecordById(@PathVariable Integer id) {
        try {
            MedicalRecord record = medicalRecordService.getRecordById(id);
            if (record != null && record.getDoctorId() != null) {
                Doctor doctor = doctorMapper.findById(record.getDoctorId());
                if (doctor != null && doctor.getUserId() != null) {
                    User user = userMapper.findById(doctor.getUserId());
                    if (user != null) {
                        record.setDoctorName(user.getName());
                    }
                }
            }
            return Result.success(record);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/create")
    public Result<?> createRecord(@RequestBody MedicalRecord record, HttpServletRequest request) {
        try {
            Integer userId = (Integer) request.getAttribute("userId");
            medicalRecordService.createRecord(record, userId);
            return Result.success("创建成功", null);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/update")
    public Result<?> updateRecord(@RequestBody MedicalRecord record) {
        try {
            medicalRecordService.updateRecord(record);
            return Result.success("更新成功", null);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public Result<?> deleteRecord(@PathVariable Integer id) {
        try {
            medicalRecordService.deleteRecord(id);
            return Result.success("删除成功", null);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
