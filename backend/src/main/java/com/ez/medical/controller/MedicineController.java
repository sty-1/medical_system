package com.ez.medical.controller;

import com.ez.medical.common.Result;
import com.ez.medical.entity.Medicine;
import com.ez.medical.service.MedicineService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/medicine")
@CrossOrigin
public class MedicineController {

    @Autowired
    private MedicineService medicineService;

    @GetMapping("/list")
    public Result<List<Medicine>> getAllMedicines() {
        try {
            return Result.success(medicineService.getAllMedicines());
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/search")
    public Result<List<Medicine>> searchMedicines(@RequestParam String keyword) {
        try {
            return Result.success(medicineService.searchMedicines(keyword));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/{id}")
    public Result<Medicine> getMedicineById(@PathVariable Integer id) {
        try {
            return Result.success(medicineService.getMedicineById(id));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/create")
    public Result<?> createMedicine(@RequestBody Medicine medicine) {
        try {
            medicineService.createMedicine(medicine);
            return Result.success("创建成功", null);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/update")
    public Result<?> updateMedicine(@RequestBody Medicine medicine) {
        try {
            medicineService.updateMedicine(medicine);
            return Result.success("更新成功", null);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/stock")
    public Result<?> updateStock(@RequestBody Map<String, Integer> params) {
        try {
            Integer id = params.get("id");
            Integer stock = params.get("stock");
            medicineService.updateStock(id, stock);
            return Result.success("库存更新成功", null);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public Result<?> deleteMedicine(@PathVariable Integer id) {
        try {
            medicineService.deleteMedicine(id);
            return Result.success("删除成功", null);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
