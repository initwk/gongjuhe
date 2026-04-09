package com.toolbox.mapper;

import com.toolbox.entity.VipOrder;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface VipOrderMapper {
    int insert(VipOrder order);
    VipOrder selectByOrderNo(@Param("orderNo") String orderNo);
    int updatePayStatus(@Param("orderNo") String orderNo, @Param("payStatus") int payStatus, @Param("transactionId") String transactionId, @Param("payTime") java.time.LocalDateTime payTime);
    List<VipOrder> selectExpiredOrders();
}
