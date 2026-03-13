package com.mcserver.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ServerStatusRequest {
    @NotBlank(message = "服务器IP不能为空")
    private String serverIp;
    @NotNull(message = "在线人数不能为空")
    private Integer onlinePlayers;
    @NotNull(message = "最大人数不能为空")
    private Integer maxPlayers;
    private Boolean isOnline = true;
    private String version;
    private String motd;
}
