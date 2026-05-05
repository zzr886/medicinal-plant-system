package com.medicinal.plant.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.medicinal.plant.entity.PlantCategory;
import com.medicinal.plant.mapper.PlantCategoryMapper;
import com.medicinal.plant.service.PlantCategoryService;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class PlantCategoryServiceImpl extends ServiceImpl<PlantCategoryMapper, PlantCategory> implements PlantCategoryService {

    @Override
    public List<PlantCategory> getAllCategories() {
        LambdaQueryWrapper<PlantCategory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PlantCategory::getDeleted, 0)
               .orderByAsc(PlantCategory::getSort);
        return this.list(wrapper);
    }
}
