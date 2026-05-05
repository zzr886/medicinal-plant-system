package com.medicinal.plant.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.medicinal.plant.common.AuthContext;
import com.medicinal.plant.common.PageResult;
import com.medicinal.plant.common.Result;
import com.medicinal.plant.dto.RejectRequest;
import com.medicinal.plant.entity.PlantUpload;
import com.medicinal.plant.service.PlantUploadService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/plant-upload")
public class PlantUploadController {

    @Autowired
    private PlantUploadService plantUploadService;

    @PostMapping("/submit")
    public Result<String> submitPlant(@RequestBody PlantUpload plant) {
        Long userId = AuthContext.getUserId();
        if (userId == null) {
            return Result.error(401, "请先登录");
        }
        if (plant.getName() == null || plant.getName().trim().isEmpty()) {
            return Result.error("植物名称不能为空");
        }
        if (AuthContext.isAdmin()) {
            plantUploadService.submitPlantDirect(plant, userId);
            return Result.success("发布成功，植物已上线");
        } else {
            plantUploadService.submitPlant(plant, userId);
            return Result.success("提交成功，等待管理员审核");
        }
    }

    @GetMapping("/pending")
    public Result<PageResult<PlantUpload>> getPendingPage(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        if (!AuthContext.isAdmin()) {
            return Result.error(403, "仅管理员可访问");
        }
        Page<PlantUpload> page = plantUploadService.getPendingPage(pageNum, pageSize);
        return Result.success(PageResult.of(page.getTotal(), page.getRecords()));
    }

    @PostMapping("/approve/{id}")
    public Result<String> approvePlant(@PathVariable Long id) {
        if (!AuthContext.isAdmin()) {
            return Result.error(403, "仅管理员可访问");
        }
        try {
            plantUploadService.approvePlant(id);
            return Result.success("审核通过，植物已上线");
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/reject")
    public Result<String> rejectPlant(@RequestBody RejectRequest req) {
        if (!AuthContext.isAdmin()) {
            return Result.error(403, "仅管理员可访问");
        }
        if (req.getReason() == null || req.getReason().trim().isEmpty()) {
            return Result.error("请填写拒绝原因");
        }
        try {
            plantUploadService.rejectPlant(req.getId(), req.getReason());
            return Result.success("已拒绝");
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }
}
