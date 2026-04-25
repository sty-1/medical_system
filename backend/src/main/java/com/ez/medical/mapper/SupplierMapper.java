package com.ez.medical.mapper;

import com.ez.medical.entity.Supplier;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;

@Mapper
public interface SupplierMapper {
    Supplier findById(Integer id);
    List<Supplier> findAll();
    List<Supplier> search(String keyword);
    int insert(Supplier supplier);
    int update(Supplier supplier);
    int deleteById(Integer id);
}
