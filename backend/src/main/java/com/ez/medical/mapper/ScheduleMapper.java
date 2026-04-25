package com.ez.medical.mapper;

import com.ez.medical.entity.Schedule;
import org.apache.ibatis.annotations.Mapper;
import java.time.LocalDate;
import java.util.List;

@Mapper
public interface ScheduleMapper {
    Schedule findById(Integer id);
    List<Schedule> findAll();
    List<Schedule> findByDoctorId(Integer doctorId);
    List<Schedule> findByDoctorIdAndDateRange(Integer doctorId, LocalDate startDate, LocalDate endDate);
    int insert(Schedule schedule);
    int update(Schedule schedule);
    int deleteById(Integer id);
}
