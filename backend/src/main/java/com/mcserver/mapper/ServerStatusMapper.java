package com.mcserver.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mcserver.entity.ServerStatus;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ServerStatusMapper extends BaseMapper<ServerStatus> {
}
