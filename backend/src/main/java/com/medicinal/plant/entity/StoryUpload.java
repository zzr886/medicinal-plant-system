package com.medicinal.plant.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("story_upload")
public class StoryUpload {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String title;         // 故事标题
    private String coverImage;     // 封面图片
    private String summary;        // 故事简介
    private String content;        // 故事内容
    private Long plantId;          // 关联的植物ID（可选）
    private String plantName;      // 植物名称（如果用户没有选择具体植物）
    private String source;         // 来源
    private Long submitterId;      // 提交者ID
    private String status;         // pending/approved/rejected
    private String rejectReason;   // 拒绝原因
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    @TableLogic
    private Integer deleted;
}
