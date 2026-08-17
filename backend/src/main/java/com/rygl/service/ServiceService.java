package com.rygl.service;

import com.rygl.entity.ServiceItem;
import com.rygl.mapper.ServiceMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ServiceService {

    @Autowired
    private ServiceMapper serviceMapper;

    /**
     * 获取服务列表
     */
    public List<ServiceItem> getServiceList(String category, String keyword) {
        return serviceMapper.selectList(category, keyword);
    }

    /**
     * 获取服务详情
     */
    public ServiceItem getServiceById(Long id) {
        return serviceMapper.selectById(id);
    }

    /**
     * 按分类获取服务
     */
    public List<ServiceItem> getServicesByCategory(String category) {
        return serviceMapper.selectByCategory(category);
    }
}
