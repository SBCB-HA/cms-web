package com.hanhbao.cms.dto;

import lombok.Data;

@Data
public class PaymentCallbackRequest {
    private String orderCode;         // mã đơn hàng của hệ thống
    private String transactionCode;   // mã giao dịch từ cổng
    private String status;            // success / failed / pending
    private Long amount;
    private String rawResponse;
}
