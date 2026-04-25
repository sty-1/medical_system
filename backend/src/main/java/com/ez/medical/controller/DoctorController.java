package com.ez.medical.controller;

import com.ez.medical.common.Result;
import com.ez.medical.entity.Doctor;
import com.ez.medical.service.DoctorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

@RestController
@RequestMapping("/api/doctor")
@CrossOrigin
public class DoctorController {

    @Autowired
    private DoctorService doctorService;

    @GetMapping("/info")
    public Result<Doctor> getDoctorInfo(HttpServletRequest request) {
        try {
            Integer userId = (Integer) request.getAttribute("userId");
            Doctor doctor = doctorService.getDoctorByUserId(userId);
            return Result.success(doctor);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/list")
    public Result<List<Doctor>> getAllDoctors() {
        try {
            List<Doctor> doctors = doctorService.getAllDoctors();
            return Result.success(doctors);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/{id}")
    public Result<Doctor> getDoctorById(@PathVariable Integer id) {
        try {
            Doctor doctor = doctorService.getDoctorById(id);
            return Result.success(doctor);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/create")
    public Result<?> createDoctor(@RequestBody Doctor doctor) {
        try {
            doctorService.createDoctor(doctor);
            return Result.success("创建成功", null);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/update")
    public Result<?> updateDoctor(@RequestBody Doctor doctor) {
        try {
            doctorService.updateDoctor(doctor);
            return Result.success("更新成功", null);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public Result<?> deleteDoctor(@PathVariable Integer id) {
        try {
            doctorService.deleteDoctor(id);
            return Result.success("删除成功", null);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
