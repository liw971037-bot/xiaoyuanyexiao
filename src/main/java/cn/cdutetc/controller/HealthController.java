package cn.cdutetc.controller;

import cn.cdutetc.common.result.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * 健康检查 / 测试接口（不鉴权）
 */
@Api(tags = "健康检查")
@RestController
@RequestMapping("/api")
public class HealthController {

    @ApiOperation("健康检查")
    @GetMapping("/health")
    public Result<Map<String, Object>> health() {
        Map<String, Object> data = new HashMap<>();
        data.put("status", "UP");
        data.put("app", "yexiaodinggou");
        return Result.ok(data);
    }
}
