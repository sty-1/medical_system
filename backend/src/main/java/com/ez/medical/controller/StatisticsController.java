package com.ez.medical.controller;

import com.ez.medical.common.Result;
import com.ez.medical.mapper.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.text.SimpleDateFormat;
import java.util.*;

@RestController
@RequestMapping("/api/statistics")
@CrossOrigin
public class StatisticsController {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private DoctorMapper doctorMapper;

    @Autowired
    private AppointmentMapper appointmentMapper;

    @Autowired
    private ConsultationMapper consultationMapper;

    @Autowired
    private PrescriptionMapper prescriptionMapper;

    @Autowired
    private MedicineMapper medicineMapper;

    @Autowired
    private MedicalRecordMapper medicalRecordMapper;

    @Autowired
    private PatientMapper patientMapper;

    /**
     * 获取总览统计数据
     * @param type 时间范围类型: day/week/month/year
     * @return 统计数据Map
     */
    @GetMapping
    public Result<Map<String, Object>> getStatistics(@RequestParam(required = false, defaultValue = "week") String type) {
        try {
            Map<String, Object> stats = new HashMap<>();

            String[] dateRange = getDateRange(type);
            String startDate = dateRange[0];
            String endDate = dateRange[1];

            stats.put("totalUsers", userMapper.countAll());
            stats.put("totalPatients", patientMapper.countAll());
            stats.put("totalDoctors", doctorMapper.countAll());
            stats.put("totalAppointments", appointmentMapper.countAll());
            stats.put("totalConsultations", consultationMapper.countAll());
            stats.put("totalPrescriptions", prescriptionMapper.countAll());
            stats.put("totalMedicines", medicineMapper.countAll());
            stats.put("totalRecords", medicalRecordMapper.countAll());

            stats.put("newUsers", userMapper.countAllByDate(startDate, endDate));
            stats.put("newPatients", userMapper.countByRoleAndDate(3, startDate, endDate));
            stats.put("appointmentCount", appointmentMapper.countByDate(startDate, endDate));
            stats.put("consultationCount", consultationMapper.countByDate(startDate, endDate));
            stats.put("prescriptionCount", prescriptionMapper.countByDate(startDate, endDate));
            stats.put("recordCount", medicalRecordMapper.countByDate(startDate, endDate));

            return Result.success(stats);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取预约趋势数据
     * @param type 时间范围类型
     * @return 按日期分组的预约数量
     */
    @GetMapping("/appointment-trend")
    public Result<Map<String, Object>> getAppointmentTrend(@RequestParam(required = false, defaultValue = "week") String type) {
        try {
            String[] dateRange = getDateRange(type);
            List<Map<String, Object>> trendData = appointmentMapper.countGroupByDate(dateRange[0], dateRange[1]);
            Map<String, Object> result = new HashMap<>();
            result.put("data", trendData);
            return Result.success(result);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取问诊趋势数据
     * @param type 时间范围类型
     * @return 按日期分组的问诊数量
     */
    @GetMapping("/consultation-trend")
    public Result<Map<String, Object>> getConsultationTrend(@RequestParam(required = false, defaultValue = "week") String type) {
        try {
            String[] dateRange = getDateRange(type);
            List<Map<String, Object>> trendData = consultationMapper.countGroupByDate(dateRange[0], dateRange[1]);
            Map<String, Object> result = new HashMap<>();
            result.put("data", trendData);
            return Result.success(result);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取科室医生分布数据
     * @return 按科室分组的医生数量
     */
    @GetMapping("/department-distribution")
    public Result<Map<String, Object>> getDepartmentDistribution() {
        try {
            List<Map<String, Object>> departmentData = doctorMapper.countGroupByDepartment();
            Map<String, Object> result = new HashMap<>();
            result.put("data", departmentData);
            return Result.success(result);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取处方审核统计数据
     * @param type 时间范围类型
     * @return 各审核状态的处方数量
     */
    @GetMapping("/prescription-statistics")
    public Result<Map<String, Object>> getPrescriptionStatistics(@RequestParam(required = false, defaultValue = "week") String type) {
        try {
            String[] dateRange = getDateRange(type);
            Map<String, Object> result = new HashMap<>();

            int pending = prescriptionMapper.countByStatusAndDate(0, dateRange[0], dateRange[1]);
            int approved = prescriptionMapper.countByStatusAndDate(1, dateRange[0], dateRange[1]);
            int rejected = prescriptionMapper.countByStatusAndDate(2, dateRange[0], dateRange[1]);

            if (pending == 0 && approved == 0 && rejected == 0) {
                pending = prescriptionMapper.countByStatus(0);
                approved = prescriptionMapper.countByStatus(1);
                rejected = prescriptionMapper.countByStatus(2);
            }

            result.put("pending", pending);
            result.put("approved", approved);
            result.put("rejected", rejected);

            return Result.success(result);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取预约状态分布数据
     * @return 各状态的预约数量
     */
    @GetMapping("/appointment-status")
    public Result<Map<String, Object>> getAppointmentStatusDistribution() {
        try {
            List<Map<String, Object>> statusData = appointmentMapper.countGroupByStatus();
            Map<String, Object> result = new HashMap<>();
            result.put("data", statusData);
            return Result.success(result);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取患者性别分布数据
     * @return 各性别的患者数量
     */
    @GetMapping("/patient-gender")
    public Result<Map<String, Object>> getPatientGenderDistribution() {
        try {
            List<Map<String, Object>> genderData = patientMapper.countGroupByGender();
            Map<String, Object> result = new HashMap<>();
            result.put("data", genderData);
            return Result.success(result);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取药品类型分布数据
     * @return 各类型的药品数量
     */
    @GetMapping("/medicine-type")
    public Result<Map<String, Object>> getMedicineTypeDistribution() {
        try {
            List<Map<String, Object>> typeData = medicineMapper.countGroupByType();
            Map<String, Object> result = new HashMap<>();
            result.put("data", typeData);
            return Result.success(result);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取药品库存预警数据
     * @return 库存低于预警值的药品列表
     */
    @GetMapping("/medicine-stock-warning")
    public Result<Map<String, Object>> getMedicineStockWarning() {
        try {
            List<Map<String, Object>> lowStockData = medicineMapper.findLowStock();
            Map<String, Object> result = new HashMap<>();
            result.put("data", lowStockData);
            result.put("total", lowStockData.size());
            return Result.success(result);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error(e.getMessage());
        }
    }

    /**
     * 根据类型计算日期范围
     * @param type day/week/month/year
     * @return 起止日期字符串数组
     */
    private String[] getDateRange(String type) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        Calendar cal = Calendar.getInstance();

        cal.set(Calendar.HOUR_OF_DAY, 23);
        cal.set(Calendar.MINUTE, 59);
        cal.set(Calendar.SECOND, 59);
        cal.set(Calendar.MILLISECOND, 999);
        Date endDate = cal.getTime();

        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);

        Date startDate;
        switch (type) {
            case "day":
                startDate = cal.getTime();
                break;
            case "week":
                cal.add(Calendar.DAY_OF_MONTH, -7);
                startDate = cal.getTime();
                break;
            case "month":
                cal.add(Calendar.MONTH, -1);
                startDate = cal.getTime();
                break;
            case "year":
                cal.add(Calendar.YEAR, -1);
                startDate = cal.getTime();
                break;
            default:
                cal.add(Calendar.DAY_OF_MONTH, -7);
                startDate = cal.getTime();
        }

        return new String[]{sdf.format(startDate), sdf.format(endDate)};
    }
}
