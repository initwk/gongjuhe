package com.toolbox.common;

public interface Constants {

    interface PayStatus {
        int PENDING = 0;
        int PAID = 1;
        int REFUNDED = 2;
        int CLOSED = 3;
    }

    interface PayType {
        int WECHAT = 1;
        int ALIPAY = 2;
    }

    interface PlanType {
        int MONTHLY = 1;
        int YEARLY = 2;
    }

    interface Amount {
        double MONTHLY = 9.9;
        double YEARLY = 69.9;
    }
}
