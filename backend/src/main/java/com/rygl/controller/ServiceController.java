package com.rygl.controller;

import com.rygl.dto.Result;
import com.rygl.entity.ServiceItem;
import com.rygl.service.ServiceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/service")
public class ServiceController {

    @Autowired
    private ServiceService serviceService;

    /**
     * 获取服务列表
     */
    @GetMapping("/list")
    public Result<?> getServiceList(@RequestParam(required = false) String category,
                                    @RequestParam(required = false) String keyword) {
        try {
            List<ServiceItem> list = serviceService.getServiceList(category, keyword);
            return Result.success(list);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取服务详情
     */
    @GetMapping("/{id}")
    public Result<?> getServiceDetail(@PathVariable Long id) {
        try {
            ServiceItem service = serviceService.getServiceById(id);
            if (service == null) {
                return Result.error("服务不存在");
            }
            return Result.success(service);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
