package com.medicinal.plant.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.medicinal.plant.entity.MedicinalPlant;

public interface MedicinalPlantService extends IService<MedicinalPlant> {
    Page<MedicinalPlant> getPlantPage(Integer pageNum, Integer pageSize, Long categoryId, String keyword, String sortField, String sortOrder);
    MedicinalPlant getPlantDetail(Long id);
    void incrementViewCount(Long id);
}
