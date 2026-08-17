package com.rygl.mapper;

import com.rygl.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.List;

@Mapper
public interface UserMapper {

    User selectByOpenid(@Param("openid") String openid);

    User selectById(@Param("id") Long id);

    User selectByUsername(@Param("username") String username);

    User selectByUserNo(@Param("userNo") String userNo);

    int insert(User user);

    int updateById(User user);

    // 管理后台
    List<User> selectAllForAdmin(@Param("keyword") String keyword, @Param("userType") String userType);

    int updateStatus(@Param("id") Long id, @Param("status") Integer status);

    int updateBalance(@Param("id") Long id, @Param("balance") BigDecimal balance);

    // 余额原子增加（充值）
    int addBalance(@Param("id") Long id, @Param("amount") BigDecimal amount);
}
