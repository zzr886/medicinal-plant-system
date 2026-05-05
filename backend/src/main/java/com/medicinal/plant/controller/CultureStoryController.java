package com.medicinal.plant.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.medicinal.plant.common.PageResult;
import com.medicinal.plant.common.Result;
import com.medicinal.plant.entity.CultureStory;
import com.medicinal.plant.service.CultureStoryService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/culture")
public class CultureStoryController {

    private static final Logger log = LoggerFactory.getLogger(CultureStoryController.class);

    @Autowired
    private CultureStoryService cultureStoryService;

    @GetMapping("/list")
    public Result<PageResult<CultureStory>> getStoryPage(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Long plantId,
            @RequestParam(required = false) String sortField,
            @RequestParam(required = false) String sortOrder) {
        Page<CultureStory> page = cultureStoryService.getStoryPage(pageNum, pageSize, plantId, sortField, sortOrder);
        return Result.success(PageResult.of(page.getTotal(), page.getRecords()));
    }

    @GetMapping("/home/recommend")
    public Result<List<CultureStory>> getHomeRecommendStories() {
        log.info("=== /api/culture/home/recommend called ===");
        List<CultureStory> stories = cultureStoryService.getHomeRecommendStories();
        log.info("Returning {} stories", stories.size());
        return Result.success(stories);
    }

    @GetMapping("/{id}")
    public Result<CultureStory> getStoryDetail(@PathVariable Long id) {
        CultureStory story = cultureStoryService.getStoryDetail(id);
        if (story == null) {
            return Result.error("文化故事不存在");
        }
        return Result.success(story);
    }

    @PostMapping
    public Result<CultureStory> addStory(@RequestBody CultureStory story) {
        if (story.getPlantId() == null) {
            return Result.error("请选择关联植物");
        }
        cultureStoryService.save(story);
        return Result.success("添加成功", story);
    }

    @PutMapping("/{id}")
    public Result<CultureStory> updateStory(@PathVariable Long id, @RequestBody CultureStory story) {
        if (story.getPlantId() == null) {
            return Result.error("请选择关联植物");
        }
        story.setId(id);
        cultureStoryService.updateById(story);
        return Result.success("更新成功", story);
    }

    @DeleteMapping("/{id}")
    public Result<String> deleteStory(@PathVariable Long id) {
        cultureStoryService.removeById(id);
        return Result.success("删除成功");
    }
}
