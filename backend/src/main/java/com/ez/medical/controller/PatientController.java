package com.ez.medical.controller;

import com.ez.medical.common.Result;
import com.ez.medical.entity.Patient;
import com.ez.medical.service.PatientService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

@RestController
@RequestMapping("/api/patient")
@CrossOrigin
public class PatientController {

    @Autowired
    private PatientService patientService;

    @GetMapping("/info")
    public Result<Patient> getPatientInfo(HttpServletRequest request) {
        try {
            Integer userId = (Integer) request.getAttribute("userId");
            Patient patient = patientService.getPatientByUserId(userId);
            return Result.success(patient);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/create")
    public Result<?> createPatient(@RequestBody Patient patient) {
        try {
            patientService.createPatient(patient);
            return Result.success("创建成功", null);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/update")
    public Result<?> updatePatient(@RequestBody Patient patient) {
        try {
            patientService.updatePatient(patient);
            return Result.success("更新成功", null);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/list")
    public Result<List<Patient>> getAllPatients() {
        try {
            List<Patient> patients = patientService.getAllPatients();
            return Result.success(patients);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public Result<?> deletePatient(@PathVariable Integer id) {
        try {
            patientService.deletePatient(id);
            return Result.success("删除成功", null);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
