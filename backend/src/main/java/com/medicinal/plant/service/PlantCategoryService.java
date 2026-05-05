package com.medicinal.plant.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.medicinal.plant.entity.PlantCategory;

import java.util.List;

public interface PlantCategoryService extends IService<PlantCategory> {
    List<PlantCategory> getAllCategories();
}
