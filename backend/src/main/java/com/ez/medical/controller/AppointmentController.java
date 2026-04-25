package com.ez.medical.controller;

import com.ez.medical.common.Result;
import com.ez.medical.entity.Appointment;
import com.ez.medical.entity.Doctor;
import com.ez.medical.entity.Patient;
import com.ez.medical.entity.User;
import com.ez.medical.service.AppointmentService;
import com.ez.medical.service.PatientService;
import com.ez.medical.mapper.DoctorMapper;
import com.ez.medical.mapper.PatientMapper;
import com.ez.medical.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

@RestController
@RequestMapping("/api/appointment")
@CrossOrigin
public class AppointmentController {

    @Autowired
    private AppointmentService appointmentService;

    @Autowired
    private PatientService patientService;

    @Autowired
    private DoctorMapper doctorMapper;

    @Autowired
    private PatientMapper patientMapper;

    @Autowired
    private UserMapper userMapper;

    @GetMapping("/list")
    public Result<List<Appointment>> getAllAppointments(HttpServletRequest request) {
        try {
            Integer role = (Integer) request.getAttribute("role");
            Integer userId = (Integer) request.getAttribute("userId");
            List<Appointment> appointments;
            if (role == 1) {
                appointments = appointmentService.getAllAppointments();
            } else if (role == 2) {
                appointments = appointmentService.getAppointmentsByDoctorId(userId);
            } else {
                Patient patient = patientService.getPatientByUserId(userId);
                if (patient != null) {
                    appointments = appointmentService.getAppointmentsByPatientId(patient.getId());
                } else {
                    appointments = List.of();
                }
            }

            for (Appointment a : appointments) {
                if (a.getDoctorId() != null) {
                    Doctor doctor = doctorMapper.findById(a.getDoctorId());
                    if (doctor != null) {
                        if (doctor.getUserId() != null) {
                            User user = userMapper.findById(doctor.getUserId());
                            if (user != null) {
                                a.setDoctorName(user.getName());
                            }
                        }
                        if (doctor.getDepartment() != null) {
                            a.setDepartment(doctor.getDepartment());
                        }
                    }
                }
                if (a.getPatientId() != null) {
                    Patient patient = patientMapper.findById(a.getPatientId());
                    if (patient != null && patient.getUserId() != null) {
                        User user = userMapper.findById(patient.getUserId());
                        if (user != null) {
                            a.setPatientName(user.getName());
                        }
                    }
                }
            }
            return Result.success(appointments);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/{id}")
    public Result<Appointment> getAppointmentById(@PathVariable Integer id) {
        try {
            Appointment appointment = appointmentService.getAppointmentById(id);
            return Result.success(appointment);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/create")
    public Result<?> createAppointment(@RequestBody Appointment appointment) {
        try {
            appointmentService.createAppointment(appointment);
            return Result.success("预约成功", null);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/update")
    public Result<?> updateAppointment(@RequestBody Appointment appointment) {
        try {
            appointmentService.updateAppointment(appointment);
            return Result.success("更新成功", null);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/{id}/confirm")
    public Result<?> confirmAppointment(@PathVariable Integer id) {
        try {
            appointmentService.confirmAppointment(id);
            return Result.success("确认成功", null);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/{id}/complete")
    public Result<?> completeAppointment(@PathVariable Integer id) {
        try {
            appointmentService.completeAppointment(id);
            return Result.success("完成成功", null);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/{id}/cancel")
    public Result<?> cancelAppointment(@PathVariable Integer id) {
        try {
            appointmentService.cancelAppointment(id);
            return Result.success("取消成功", null);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/fee")
    public Result<?> updateFee(@RequestBody java.util.Map<String, Object> params) {
        try {
            Integer id = (Integer) params.get("id");
            Double fee = ((Number) params.get("fee")).doubleValue();
            appointmentService.updateFee(id, fee);
            return Result.success("费用修改成功", null);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
