package com.ez.medical.service;

import com.ez.medical.entity.Department;
import com.ez.medical.mapper.DepartmentMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class DepartmentService {

    @Autowired
    private DepartmentMapper departmentMapper;

    public List<Department> getAllDepartments() {
        return departmentMapper.findAll();
    }

    public List<Department> getDepartmentsByParentId(Integer parentId) {
        return departmentMapper.findByParentId(parentId);
    }

    public Department getDepartmentById(Integer id) {
        return departmentMapper.findById(id);
    }

    public void createDepartment(Department department) {
        department.setCreateTime(LocalDateTime.now());
        department.setUpdateTime(LocalDateTime.now());
        department.setStatus(1);
        departmentMapper.insert(department);
    }

    public void updateDepartment(Department department) {
        department.setUpdateTime(LocalDateTime.now());
        departmentMapper.update(department);
    }

    public void deleteDepartment(Integer id) {
        int childCount = departmentMapper.countByParentId(id);
        if (childCount > 0) {
            throw new RuntimeException("该科室下有子科室，无法删除");
        }
        departmentMapper.deleteById(id);
    }
}
