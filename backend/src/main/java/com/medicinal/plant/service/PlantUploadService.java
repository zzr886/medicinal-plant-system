package com.medicinal.plant.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.medicinal.plant.entity.PlantUpload;

public interface PlantUploadService extends IService<PlantUpload> {
    void submitPlant(PlantUpload plant, Long submitterId);
    void submitPlantDirect(PlantUpload plant, Long submitterId);
    Page<PlantUpload> getPendingPage(Integer pageNum, Integer pageSize);
    void approvePlant(Long id);
    void rejectPlant(Long id, String reason);
}
