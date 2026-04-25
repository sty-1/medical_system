package com.ez.medical.controller;

import com.ez.medical.common.Result;
import com.ez.medical.entity.Supplier;
import com.ez.medical.service.SupplierService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/supplier")
@CrossOrigin
public class SupplierController {

    @Autowired
    private SupplierService supplierService;

    @GetMapping("/list")
    public Result<List<Supplier>> getAllSuppliers() {
        try {
            return Result.success(supplierService.getAllSuppliers());
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/search")
    public Result<List<Supplier>> searchSuppliers(@RequestParam String keyword) {
        try {
            return Result.success(supplierService.searchSuppliers(keyword));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/{id}")
    public Result<Supplier> getSupplierById(@PathVariable Integer id) {
        try {
            return Result.success(supplierService.getSupplierById(id));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/create")
    public Result<?> createSupplier(@RequestBody Supplier supplier) {
        try {
            supplierService.createSupplier(supplier);
            return Result.success("创建成功", null);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/update")
    public Result<?> updateSupplier(@RequestBody Supplier supplier) {
        try {
            supplierService.updateSupplier(supplier);
            return Result.success("更新成功", null);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public Result<?> deleteSupplier(@PathVariable Integer id) {
        try {
            supplierService.deleteSupplier(id);
            return Result.success("删除成功", null);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
