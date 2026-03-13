package com.mcserver.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("server_status")
public class ServerStatus {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String serverIp;
    private Integer onlinePlayers;
    private Integer maxPlayers;
    private Boolean isOnline;
    private String version;
    private String motd;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime checkedAt;
}
