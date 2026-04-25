package com.ez.medical.mapper;

import com.ez.medical.entity.Medicine;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;
import java.util.Map;

@Mapper
public interface MedicineMapper {
    Medicine findById(Integer id);
    List<Medicine> findAll();
    List<Medicine> search(String keyword);
    int insert(Medicine medicine);
    int update(Medicine medicine);
    int updateStock(Integer id, Integer stock);
    int deleteById(Integer id);
    int countAll();
    List<Map<String, Object>> countGroupByType();
    List<Map<String, Object>> findLowStock();
}
