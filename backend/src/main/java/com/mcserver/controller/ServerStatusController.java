package com.mcserver.controller;

import com.mcserver.aop.OpLog;
import com.mcserver.dto.R;
import com.mcserver.dto.ServerStatusRequest;
import com.mcserver.exception.BizException;
import com.mcserver.service.ServerStatusService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/server")
@RequiredArgsConstructor
public class ServerStatusController {

    private final ServerStatusService serverStatusService;

    @GetMapping("/status")
    public R<?> getStatus() {
        return R.ok(serverStatusService.getStatus());
    }

    @PutMapping("/status")
    @OpLog(module = "服务器管理", action = "更新状态", detail = "更新服务器状态")
    public R<?> updateStatus(@Valid @RequestBody ServerStatusRequest req, HttpServletRequest request) {
        Integer role = (Integer) request.getAttribute("role");
        if (role == null || role != 1) throw new BizException(403, "无权限");
        return R.ok(serverStatusService.updateStatus(req));
    }
}
