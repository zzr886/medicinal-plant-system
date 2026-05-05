package com.medicinal.plant.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.medicinal.plant.entity.StoryUpload;

public interface StoryUploadService extends IService<StoryUpload> {
    void submitStory(StoryUpload story, Long submitterId);
    void submitStoryDirect(StoryUpload story, Long submitterId);
    Page<StoryUpload> getPendingPage(Integer pageNum, Integer pageSize);
    void approveStory(Long id);
    void rejectStory(Long id, String reason);
}
