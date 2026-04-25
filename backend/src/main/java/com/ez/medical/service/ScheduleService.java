package com.ez.medical.service;

import com.ez.medical.entity.Schedule;
import com.ez.medical.mapper.ScheduleMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class ScheduleService {

    @Autowired
    private ScheduleMapper scheduleMapper;

    public List<Schedule> getAllSchedules() {
        return scheduleMapper.findAll();
    }

    public List<Schedule> getSchedulesByDoctorId(Integer doctorId) {
        return scheduleMapper.findByDoctorId(doctorId);
    }

    public List<Schedule> getSchedulesByDoctorIdAndDateRange(Integer doctorId, LocalDate startDate, LocalDate endDate) {
        return scheduleMapper.findByDoctorIdAndDateRange(doctorId, startDate, endDate);
    }

    public Schedule getScheduleById(Integer id) {
        return scheduleMapper.findById(id);
    }

    public void createSchedule(Schedule schedule) {
        schedule.setUsedSlots(0);
        schedule.setStatus(1);
        schedule.setCreateTime(LocalDateTime.now());
        schedule.setUpdateTime(LocalDateTime.now());
        scheduleMapper.insert(schedule);
    }

    public void updateSchedule(Schedule schedule) {
        schedule.setUpdateTime(LocalDateTime.now());
        scheduleMapper.update(schedule);
    }

    public void deleteSchedule(Integer id) {
        scheduleMapper.deleteById(id);
    }

    public void useSlot(Integer id) {
        Schedule schedule = scheduleMapper.findById(id);
        if (schedule.getUsedSlots() < schedule.getTotalSlots()) {
            schedule.setUsedSlots(schedule.getUsedSlots() + 1);
            schedule.setUpdateTime(LocalDateTime.now());
            scheduleMapper.update(schedule);
        } else {
            throw new RuntimeException("号源已满");
        }
    }

    public void releaseSlot(Integer id) {
        Schedule schedule = scheduleMapper.findById(id);
        if (schedule.getUsedSlots() > 0) {
            schedule.setUsedSlots(schedule.getUsedSlots() - 1);
            schedule.setUpdateTime(LocalDateTime.now());
            scheduleMapper.update(schedule);
        }
    }
}
