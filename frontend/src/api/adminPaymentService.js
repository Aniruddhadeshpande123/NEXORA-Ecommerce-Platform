import axiosClient from "./axiosClient";

export const getAdminPayments = async (status = "") => {
    const response = await axiosClient.get("/admin/payments");

    const payments = response.data;

    return status
        ? payments.filter(payment => payment.status === status)
        : payments;
};

export const getAdminPaymentSummary = async () => {
    const payments = await getAdminPayments();

    const paid = payments.filter(p => p.status === "PAID");
    const refunded = payments.filter(p => p.status === "REFUNDED");

    return {
        totalPayments: payments.length,

        paidPayments: paid.length,

        pendingPayments: payments.filter(
            p => p.status === "PENDING"
        ).length,

        failedPayments: payments.filter(
            p => p.status === "FAILED"
        ).length,

        totalPaidAmount: paid.reduce(
            (sum, p) => sum + Number(p.amount),
            0
        ),

        totalRefundedAmount: refunded.reduce(
            (sum, p) => sum + Number(p.amount),
            0
        )
    };
};
