package com.medicinal.plant.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.medicinal.plant.common.AuthContext;
import com.medicinal.plant.common.PageResult;
import com.medicinal.plant.common.Result;
import com.medicinal.plant.dto.RejectRequest;
import com.medicinal.plant.entity.StoryUpload;
import com.medicinal.plant.service.StoryUploadService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/story-upload")
public class StoryUploadController {

    @Autowired
    private StoryUploadService storyUploadService;

    @PostMapping("/submit")
    public Result<String> submitStory(@RequestBody StoryUpload story) {
        Long userId = AuthContext.getUserId();
        if (userId == null) {
            return Result.error(401, "请先登录");
        }
        if (story.getTitle() == null || story.getTitle().trim().isEmpty()) {
            return Result.error("故事标题不能为空");
        }
        if (story.getContent() == null || story.getContent().trim().isEmpty()) {
            return Result.error("故事内容不能为空");
        }
        if (AuthContext.isAdmin()) {
            storyUploadService.submitStoryDirect(story, userId);
            return Result.success("发布成功，故事已上线");
        } else {
            storyUploadService.submitStory(story, userId);
            return Result.success("提交成功，等待管理员审核");
        }
    }

    @GetMapping("/pending")
    public Result<PageResult<StoryUpload>> getPendingPage(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        if (!AuthContext.isAdmin()) {
            return Result.error(403, "仅管理员可访问");
        }
        Page<StoryUpload> page = storyUploadService.getPendingPage(pageNum, pageSize);
        return Result.success(PageResult.of(page.getTotal(), page.getRecords()));
    }

    @PostMapping("/approve/{id}")
    public Result<String> approveStory(@PathVariable Long id) {
        if (!AuthContext.isAdmin()) {
            return Result.error(403, "仅管理员可访问");
        }
        try {
            storyUploadService.approveStory(id);
            return Result.success("审核通过，故事已上线");
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/reject")
    public Result<String> rejectStory(@RequestBody RejectRequest req) {
        if (!AuthContext.isAdmin()) {
            return Result.error(403, "仅管理员可访问");
        }
        if (req.getReason() == null || req.getReason().trim().isEmpty()) {
            return Result.error("请填写拒绝原因");
        }
        try {
            storyUploadService.rejectStory(req.getId(), req.getReason());
            return Result.success("已拒绝");
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }
}
