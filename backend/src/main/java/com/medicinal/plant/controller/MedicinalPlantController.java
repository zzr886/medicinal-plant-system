package com.medicinal.plant.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.medicinal.plant.common.AuthContext;
import com.medicinal.plant.common.PageResult;
import com.medicinal.plant.common.Result;
import com.medicinal.plant.entity.MedicinalPlant;
import com.medicinal.plant.service.MedicinalPlantService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/plant")
public class MedicinalPlantController {

    @Autowired
    private MedicinalPlantService plantService;

    @GetMapping("/list")
    public Result<PageResult<MedicinalPlant>> getPlantPage(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "id") String sortField,
            @RequestParam(defaultValue = "asc") String sortOrder) {
        Page<MedicinalPlant> page = plantService.getPlantPage(pageNum, pageSize, categoryId, keyword, sortField, sortOrder);
        return Result.success(PageResult.of(page.getTotal(), page.getRecords()));
    }

    @GetMapping("/{id}")
    public Result<MedicinalPlant> getPlantDetail(@PathVariable Long id) {
        MedicinalPlant plant = plantService.getPlantDetail(id);
        if (plant == null) {
            return Result.error("药用植物不存在");
        }
        return Result.success(plant);
    }

    @PostMapping
    public Result<MedicinalPlant> addPlant(@RequestBody MedicinalPlant plant) {
        if (!AuthContext.isAdmin()) {
            return Result.error(403, "仅管理员可添加植物");
        }
        plantService.save(plant);
        return Result.success("添加成功", plant);
    }

    @PutMapping("/{id}")
    public Result<MedicinalPlant> updatePlant(@PathVariable Long id, @RequestBody MedicinalPlant plant) {
        if (!AuthContext.isAdmin()) {
            return Result.error(403, "仅管理员可编辑植物");
        }
        plant.setId(id);
        plantService.updateById(plant);
        return Result.success("更新成功", plant);
    }

    @DeleteMapping("/{id}")
    public Result<String> deletePlant(@PathVariable Long id) {
        if (!AuthContext.isAdmin()) {
            return Result.error(403, "仅管理员可删除植物");
        }
        plantService.removeById(id);
        return Result.success("删除成功");
    }

    @GetMapping("/home/recommend")
    public Result<PageResult<MedicinalPlant>> getRecommendPlants() {
        Page<MedicinalPlant> page = plantService.getPlantPage(1, 8, null, null, "id", "asc");
        return Result.success(PageResult.of(page.getTotal(), page.getRecords()));
    }
}
