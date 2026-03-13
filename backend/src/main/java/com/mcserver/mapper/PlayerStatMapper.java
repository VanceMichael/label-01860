package com.mcserver.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mcserver.entity.PlayerStat;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface PlayerStatMapper extends BaseMapper<PlayerStat> {
}
