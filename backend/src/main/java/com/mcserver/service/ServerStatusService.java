package com.mcserver.service;

import com.mcserver.dto.ServerStatusRequest;
import com.mcserver.entity.ServerStatus;
import com.mcserver.mapper.ServerStatusMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class ServerStatusService {

    private final ServerStatusMapper serverStatusMapper;

    public ServerStatus getStatus() {
        ServerStatus status = serverStatusMapper.selectById(1L);
        if (status == null) {
            status = new ServerStatus();
            status.setId(1L);
            status.setServerIp("play.mcserver.com");
            status.setOnlinePlayers(0);
            status.setMaxPlayers(100);
            status.setIsOnline(false);
            status.setVersion("1.20.4");
            status.setMotd("欢迎来到MC服务器");
            status.setCheckedAt(LocalDateTime.now());
            serverStatusMapper.insert(status);
        }
        return status;
    }

    public ServerStatus updateStatus(ServerStatusRequest req) {
        ServerStatus status = getStatus();
        status.setServerIp(req.getServerIp());
        status.setOnlinePlayers(req.getOnlinePlayers());
        status.setMaxPlayers(req.getMaxPlayers());
        status.setIsOnline(req.getIsOnline());
        status.setVersion(req.getVersion());
        status.setMotd(req.getMotd());
        status.setCheckedAt(LocalDateTime.now());
        serverStatusMapper.updateById(status);
        log.info("服务器状态更新: online={}, players={}/{}", req.getIsOnline(), req.getOnlinePlayers(), req.getMaxPlayers());
        return status;
    }
}
