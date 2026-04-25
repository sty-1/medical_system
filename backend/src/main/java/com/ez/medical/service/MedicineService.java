package com.ez.medical.service;

import com.ez.medical.entity.Medicine;
import com.ez.medical.mapper.MedicineMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class MedicineService {

    @Autowired
    private MedicineMapper medicineMapper;

    public List<Medicine> getAllMedicines() {
        return medicineMapper.findAll();
    }

    public List<Medicine> searchMedicines(String keyword) {
        return medicineMapper.search(keyword);
    }

    public Medicine getMedicineById(Integer id) {
        return medicineMapper.findById(id);
    }

    public void createMedicine(Medicine medicine) {
        medicine.setCreateTime(LocalDateTime.now());
        medicine.setUpdateTime(LocalDateTime.now());
        medicine.setStatus(1);
        medicineMapper.insert(medicine);
    }

    public void updateMedicine(Medicine medicine) {
        medicine.setUpdateTime(LocalDateTime.now());
        medicineMapper.update(medicine);
    }

    public void updateStock(Integer id, Integer stock) {
        medicineMapper.updateStock(id, stock);
        if (stock <= 0) {
            Medicine medicine = medicineMapper.findById(id);
            medicine.setStatus(0);
            medicineMapper.update(medicine);
        }
    }

    public void deleteMedicine(Integer id) {
        medicineMapper.deleteById(id);
    }
}
