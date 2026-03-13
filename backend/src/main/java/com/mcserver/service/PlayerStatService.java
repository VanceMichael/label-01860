package com.mcserver.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mcserver.entity.PlayerStat;
import com.mcserver.mapper.PlayerStatMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class PlayerStatService {

    private final PlayerStatMapper playerStatMapper;

    public Page<PlayerStat> ranking(int page, int size, String sortBy) {
        LambdaQueryWrapper<PlayerStat> wrapper = new LambdaQueryWrapper<>();
        switch (sortBy != null ? sortBy : "playTime") {
            case "achievements" -> wrapper.orderByDesc(PlayerStat::getAchievements);
            case "blocks" -> wrapper.orderByDesc(PlayerStat::getBlocksPlaced);
            case "mobs" -> wrapper.orderByDesc(PlayerStat::getMobsKilled);
            default -> wrapper.orderByDesc(PlayerStat::getPlayTimeMinutes);
        }
        return playerStatMapper.selectPage(new Page<>(page, size), wrapper);
    }

    public Map<String, Object> stats() {
        Map<String, Object> map = new HashMap<>();
        map.put("totalPlayers", playerStatMapper.selectCount(null));
        return map;
    }
}
