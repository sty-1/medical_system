package com.ez.medical.service;

import com.ez.medical.entity.Supplier;
import com.ez.medical.mapper.SupplierMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class SupplierService {

    @Autowired
    private SupplierMapper supplierMapper;

    public List<Supplier> getAllSuppliers() {
        return supplierMapper.findAll();
    }

    public List<Supplier> searchSuppliers(String keyword) {
        return supplierMapper.search(keyword);
    }

    public Supplier getSupplierById(Integer id) {
        return supplierMapper.findById(id);
    }

    public void createSupplier(Supplier supplier) {
        supplier.setCreateTime(LocalDateTime.now());
        supplier.setUpdateTime(LocalDateTime.now());
        supplier.setStatus(1);
        supplierMapper.insert(supplier);
    }

    public void updateSupplier(Supplier supplier) {
        supplier.setUpdateTime(LocalDateTime.now());
        supplierMapper.update(supplier);
    }

    public void deleteSupplier(Integer id) {
        supplierMapper.deleteById(id);
    }
}
