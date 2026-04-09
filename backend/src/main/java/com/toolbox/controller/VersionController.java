package com.toolbox.controller;

import com.toolbox.common.Result;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/version")
public class VersionController {

    @GetMapping("/check")
    public Result<Map<String, Object>> check(@RequestParam(defaultValue = "android") String platform,
                                              @RequestParam(defaultValue = "0") int versionCode) {
        // MVP阶段返回固定版本信息，后续从数据库读取
        Map<String, Object> data = new HashMap<>();
        data.put("latestVersion", "1.0.0");
        data.put("latestCode", 100);
        data.put("downloadUrl", "");
        data.put("forceUpdate", false);
        data.put("updateLog", "初始版本");
        return Result.ok(data);
    }
}
