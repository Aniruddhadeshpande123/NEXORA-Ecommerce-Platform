package com.nexora.backend.dto;

import java.math.BigDecimal;

public record AdminPaymentSummaryResponse(

        long totalPayments,

        long paidPayments,

        long pendingPayments,

        long failedPayments,

        long refundPendingPayments,

        long refundedPayments,

        BigDecimal totalPaidAmount,

        BigDecimal totalRefundedAmount

) {
}
