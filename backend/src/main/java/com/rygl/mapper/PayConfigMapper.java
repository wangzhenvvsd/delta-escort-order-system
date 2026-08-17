package com.rygl.mapper;

import com.rygl.entity.PayConfig;

public interface PayConfigMapper {
    PayConfig selectById(Long id);

    int update(PayConfig config);
}
