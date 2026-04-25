package com.ez.medical.controller;

import com.ez.medical.common.Result;
import com.ez.medical.entity.Schedule;
import com.ez.medical.entity.Doctor;
import com.ez.medical.entity.User;
import com.ez.medical.service.ScheduleService;
import com.ez.medical.mapper.DoctorMapper;
import com.ez.medical.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/schedule")
@CrossOrigin
public class ScheduleController {

    @Autowired
    private ScheduleService scheduleService;

    @Autowired
    private DoctorMapper doctorMapper;

    @Autowired
    private UserMapper userMapper;

    @GetMapping("/list")
    public Result<List<Schedule>> getAllSchedules(HttpServletRequest request) {
        try {
            Integer role = (Integer) request.getAttribute("role");
            Integer userId = (Integer) request.getAttribute("userId");
            List<Schedule> schedules;
            if (role == 1) {
                schedules = scheduleService.getAllSchedules();
            } else {
                schedules = scheduleService.getSchedulesByDoctorId(userId);
            }

            for (Schedule s : schedules) {
                if (s.getDoctorId() != null) {
                    Doctor doctor = doctorMapper.findById(s.getDoctorId());
                    if (doctor != null && doctor.getUserId() != null) {
                        User user = userMapper.findById(doctor.getUserId());
                        if (user != null) {
                            s.setDoctorName(user.getName());
                        }
                    }
                }
            }
            return Result.success(schedules);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/doctor/{doctorId}")
    public Result<List<Schedule>> getSchedulesByDoctorId(@PathVariable Integer doctorId) {
        try {
            return Result.success(scheduleService.getSchedulesByDoctorId(doctorId));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/doctor/{doctorId}/range")
    public Result<List<Schedule>> getSchedulesByDateRange(
            @PathVariable Integer doctorId,
            @RequestParam LocalDate startDate,
            @RequestParam LocalDate endDate) {
        try {
            return Result.success(scheduleService.getSchedulesByDoctorIdAndDateRange(doctorId, startDate, endDate));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/{id}")
    public Result<Schedule> getScheduleById(@PathVariable Integer id) {
        try {
            return Result.success(scheduleService.getScheduleById(id));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/create")
    public Result<?> createSchedule(@RequestBody Schedule schedule) {
        try {
            scheduleService.createSchedule(schedule);
            return Result.success("创建成功", null);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/update")
    public Result<?> updateSchedule(@RequestBody Schedule schedule) {
        try {
            scheduleService.updateSchedule(schedule);
            return Result.success("更新成功", null);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public Result<?> deleteSchedule(@PathVariable Integer id) {
        try {
            scheduleService.deleteSchedule(id);
            return Result.success("删除成功", null);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
