package com.medicinal.plant.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.medicinal.plant.entity.MedicinalPlant;
import com.medicinal.plant.entity.PlantUpload;
import com.medicinal.plant.mapper.MedicinalPlantMapper;
import com.medicinal.plant.mapper.PlantUploadMapper;
import com.medicinal.plant.service.PlantUploadService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PlantUploadServiceImpl extends ServiceImpl<PlantUploadMapper, PlantUpload> implements PlantUploadService {

    private final MedicinalPlantMapper plantMapper;

    public PlantUploadServiceImpl(MedicinalPlantMapper plantMapper) {
        this.plantMapper = plantMapper;
    }

    @Override
    public void submitPlant(PlantUpload plant, Long submitterId) {
        plant.setSubmitterId(submitterId);
        plant.setStatus("pending");
        this.save(plant);
    }

    @Override
    public void submitPlantDirect(PlantUpload plant, Long submitterId) {
        plant.setSubmitterId(submitterId);
        plant.setStatus("pending");
        this.save(plant);
        this.approvePlant(plant.getId());
    }

    @Override
    public Page<PlantUpload> getPendingPage(Integer pageNum, Integer pageSize) {
        Page<PlantUpload> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<PlantUpload> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PlantUpload::getStatus, "pending")
               .eq(PlantUpload::getDeleted, 0)
               .orderByAsc(PlantUpload::getId);
        return this.page(page, wrapper);
    }

    @Override
    @Transactional
    public void approvePlant(Long id) {
        PlantUpload upload = this.getById(id);
        if (upload == null || !"pending".equals(upload.getStatus())) {
            throw new RuntimeException("记录不存在或状态不允许");
        }
        MedicinalPlant plant = new MedicinalPlant();
        BeanUtils.copyProperties(upload, plant);
        plant.setId(null);
        plant.setViewCount(0);
        plantMapper.insert(plant);
        upload.setStatus("approved");
        this.updateById(upload);
    }

    @Override
    public void rejectPlant(Long id, String reason) {
        PlantUpload upload = this.getById(id);
        if (upload == null || !"pending".equals(upload.getStatus())) {
            throw new RuntimeException("记录不存在或状态不允许");
        }
        upload.setStatus("rejected");
        upload.setRejectReason(reason);
        this.updateById(upload);
    }
}
