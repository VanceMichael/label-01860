package com.mcserver.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mcserver.entity.OperationLog;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface OperationLogMapper extends BaseMapper<OperationLog> {
}
