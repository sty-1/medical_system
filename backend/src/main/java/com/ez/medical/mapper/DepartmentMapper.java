package com.ez.medical.mapper;

import com.ez.medical.entity.Department;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface DepartmentMapper {
    Department findById(Integer id);
    List<Department> findAll();
    List<Department> findByParentId(Integer parentId);
    int insert(Department department);
    int update(Department department);
    int deleteById(Integer id);
    int countByParentId(@Param("parentId") Integer parentId);
}
