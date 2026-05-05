package com.medicinal.plant.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.medicinal.plant.entity.MedicinalPlant;
import com.medicinal.plant.mapper.MedicinalPlantMapper;
import com.medicinal.plant.service.MedicinalPlantService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class MedicinalPlantServiceImpl extends ServiceImpl<MedicinalPlantMapper, MedicinalPlant> implements MedicinalPlantService {

    @Override
    public Page<MedicinalPlant> getPlantPage(Integer pageNum, Integer pageSize, Long categoryId, String keyword, String sortField, String sortOrder) {
        Page<MedicinalPlant> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<MedicinalPlant> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MedicinalPlant::getDeleted, 0)
               .eq(categoryId != null, MedicinalPlant::getCategoryId, categoryId)
               .and(StringUtils.hasText(keyword), w -> w
                       .like(StringUtils.hasText(keyword), MedicinalPlant::getName, keyword)
                       .or()
                       .like(StringUtils.hasText(keyword), MedicinalPlant::getLatinName, keyword));

        // 根据 sortField 和 sortOrder 添加排序
        if ("id".equals(sortField)) {
            if ("asc".equalsIgnoreCase(sortOrder)) {
                wrapper.orderByAsc(MedicinalPlant::getId);
            } else {
                wrapper.orderByDesc(MedicinalPlant::getId);
            }
        } else if ("createTime".equals(sortField)) {
            if ("asc".equalsIgnoreCase(sortOrder)) {
                wrapper.orderByAsc(MedicinalPlant::getCreateTime);
            } else {
                wrapper.orderByDesc(MedicinalPlant::getCreateTime);
            }
        } else if ("viewCount".equals(sortField)) {
            if ("asc".equalsIgnoreCase(sortOrder)) {
                wrapper.orderByAsc(MedicinalPlant::getViewCount);
            } else {
                wrapper.orderByDesc(MedicinalPlant::getViewCount);
            }
        } else if ("name".equals(sortField)) {
            if ("asc".equalsIgnoreCase(sortOrder)) {
                wrapper.orderByAsc(MedicinalPlant::getName);
            } else {
                wrapper.orderByDesc(MedicinalPlant::getName);
            }
        } else {
            wrapper.orderByAsc(MedicinalPlant::getId); // 默认按ID升序
        }

        return this.page(page, wrapper);
    }

    @Override
    public MedicinalPlant getPlantDetail(Long id) {
        MedicinalPlant plant = this.getById(id);
        if (plant != null) {
            plant.setViewCount(plant.getViewCount() == null ? 1 : plant.getViewCount() + 1);
            this.updateById(plant);
        }
        return plant;
    }

    @Override
    public void incrementViewCount(Long id) {
        MedicinalPlant plant = this.getById(id);
        if (plant != null) {
            plant.setViewCount(plant.getViewCount() == null ? 1 : plant.getViewCount() + 1);
            this.updateById(plant);
        }
    }
}
