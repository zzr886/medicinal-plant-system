package com.medicinal.plant.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("medicinal_plant")
public class MedicinalPlant {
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
    private Integer viewCount;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    @TableLogic
    private Integer deleted;
}
