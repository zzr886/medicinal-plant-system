package com.medicinal.plant.controller;

import com.medicinal.plant.common.Result;
import com.medicinal.plant.service.AiService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/ai")
public class AiController {

    @Autowired
    private AiService aiService;

    @PostMapping("/chat")
    public Result<String> chat(@RequestBody Map<String, String> request) {
        String message = request.get("message");
        if (message == null || message.trim().isEmpty()) {
            return Result.error("消息内容不能为空");
        }
        String reply = aiService.chat(message.trim());
        return Result.success("获取回复成功", reply);
    }
}
