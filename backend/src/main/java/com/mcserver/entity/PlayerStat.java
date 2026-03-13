package com.mcserver.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("player_stat")
public class PlayerStat {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String playerName;
    private String uuid;
    private Long playTimeMinutes;
    private Integer achievements;
    private Integer blocksPlaced;
    private Integer mobsKilled;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime lastOnline;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
}
