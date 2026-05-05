package com.medicinal.plant.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.medicinal.plant.entity.CultureStory;
import com.medicinal.plant.entity.StoryUpload;
import com.medicinal.plant.mapper.CultureStoryMapper;
import com.medicinal.plant.mapper.StoryUploadMapper;
import com.medicinal.plant.service.StoryUploadService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class StoryUploadServiceImpl extends ServiceImpl<StoryUploadMapper, StoryUpload> implements StoryUploadService {

    private final CultureStoryMapper cultureStoryMapper;

    public StoryUploadServiceImpl(CultureStoryMapper cultureStoryMapper) {
        this.cultureStoryMapper = cultureStoryMapper;
    }

    @Override
    public void submitStory(StoryUpload story, Long submitterId) {
        story.setSubmitterId(submitterId);
        story.setStatus("pending");
        this.save(story);
    }

    @Override
    public void submitStoryDirect(StoryUpload story, Long submitterId) {
        story.setSubmitterId(submitterId);
        story.setStatus("pending");
        this.save(story);
        this.approveStory(story.getId());
    }

    @Override
    public Page<StoryUpload> getPendingPage(Integer pageNum, Integer pageSize) {
        Page<StoryUpload> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<StoryUpload> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StoryUpload::getStatus, "pending")
               .eq(StoryUpload::getDeleted, 0)
               .orderByAsc(StoryUpload::getId);
        return this.page(page, wrapper);
    }

    @Override
    @Transactional
    public void approveStory(Long id) {
        StoryUpload upload = this.getById(id);
        if (upload == null || !"pending".equals(upload.getStatus())) {
            throw new RuntimeException("记录不存在或状态不允许");
        }
        CultureStory story = new CultureStory();
        BeanUtils.copyProperties(upload, story);
        story.setId(null);
        cultureStoryMapper.insert(story);
        upload.setStatus("approved");
        this.updateById(upload);
    }

    @Override
    public void rejectStory(Long id, String reason) {
        StoryUpload upload = this.getById(id);
        if (upload == null || !"pending".equals(upload.getStatus())) {
            throw new RuntimeException("记录不存在或状态不允许");
        }
        upload.setStatus("rejected");
        upload.setRejectReason(reason);
        this.updateById(upload);
    }
}
