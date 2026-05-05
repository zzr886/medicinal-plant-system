package com.medicinal.plant.controller;

import com.medicinal.plant.common.Result;
import com.medicinal.plant.entity.PlantCategory;
import com.medicinal.plant.service.PlantCategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/category")
public class PlantCategoryController {

    @Autowired
    private PlantCategoryService categoryService;

    @GetMapping("/list")
    public Result<List<PlantCategory>> getAllCategories() {
        List<PlantCategory> categories = categoryService.getAllCategories();
        return Result.success(categories);
    }

    @PostMapping
    public Result<PlantCategory> addCategory(@RequestBody PlantCategory category) {
        categoryService.save(category);
        return Result.success("添加成功", category);
    }

    @PutMapping("/{id}")
    public Result<PlantCategory> updateCategory(@PathVariable Long id, @RequestBody PlantCategory category) {
        category.setId(id);
        categoryService.updateById(category);
        return Result.success("更新成功", category);
    }

    @DeleteMapping("/{id}")
    public Result<String> deleteCategory(@PathVariable Long id) {
        categoryService.removeById(id);
        return Result.success("删除成功");
    }
}
