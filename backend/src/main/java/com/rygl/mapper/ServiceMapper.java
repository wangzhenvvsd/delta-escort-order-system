package com.rygl.mapper;

import com.rygl.entity.ServiceItem;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ServiceMapper {

    List<ServiceItem> selectList(@Param("category") String category, @Param("keyword") String keyword);

    ServiceItem selectById(@Param("id") Long id);

    List<ServiceItem> selectByCategory(@Param("category") String category);

    // 管理后台
    List<ServiceItem> selectAllForAdmin();

    int insert(ServiceItem service);

    int updateById(ServiceItem service);

    int updateStatus(@Param("id") Long id, @Param("status") Integer status);

    int deleteById(@Param("id") Long id);

    int deleteByIds(@Param("ids") List<Long> ids);
}
