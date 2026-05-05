package com.medicinal.plant.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("plant_upload")
public class PlantUpload {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String name;
    private String latinName;
    private String alias;
    private Long categoryId;
    private String image;
    private String morphology;
    private String medicinalParts;
    private String efficacy;
    private String usageMethod;
    private String attention;
    private Long submitterId;
    private String status;
    private String rejectReason;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    @TableLogic
    private Integer deleted;
}
