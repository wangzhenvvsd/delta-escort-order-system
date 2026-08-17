package com.rygl.mapper;

import com.rygl.entity.Recharge;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface RechargeMapper {
    int insert(Recharge recharge);

    Recharge selectByRechargeNo(@Param("rechargeNo") String rechargeNo);

    List<Recharge> selectByUserId(@Param("userId") Long userId);

    int updateStatus(@Param("rechargeNo") String rechargeNo,
                     @Param("status") String status,
                     @Param("transactionId") String transactionId,
                     @Param("paidAt") LocalDateTime paidAt);
}
