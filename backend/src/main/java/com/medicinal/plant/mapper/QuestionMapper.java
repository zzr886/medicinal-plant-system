package com.medicinal.plant.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.medicinal.plant.entity.Question;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface QuestionMapper extends BaseMapper<Question> {
}
