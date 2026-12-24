
import { useEffect, useState } from "react";

import {
    getAdminPayments,
    getAdminPaymentSummary
} from "../api/adminPaymentService";

import "./AdminPaymentManager.css";

const formatMoney = (amount) =>
    new Intl.NumberFormat("en-IN", {
        style: "currency",
        currency: "INR"
    }).format(amount ?? 0);

const formatDate = (date) =>
    date
        ? new Date(date).toLocaleString("en-IN")
        : "—";

export default function AdminPaymentManager() {

    const [payments, setPayments] = useState([]);
    const [summary, setSummary] = useState(null);
    const [status, setStatus] = useState("");
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState("");
    const [refreshKey, setRefreshKey] = useState(0);

    useEffect(() => {

        let active = true;

        async function loadPayments() {

            setLoading(true);
            setError("");

            try {

                const [paymentData, summaryData] =
                    await Promise.all([
                        getAdminPayments(status),
                        getAdminPaymentSummary()
                    ]);

                if (active) {
                    setPayments(paymentData);
                    setSummary(summaryData);
                }

            } catch (err) {

                if (active) {
                    setError(
                        err.response?.data?.message ||
                        "Unable to load payment records."
                    );
                }

            } finally {

                if (active) {
                    setLoading(false);
                }
            }
        }

        loadPayments();

        return () => {
            active = false;
        };

    }, [status, refreshKey]);

    const stats = summary ? [

        {
            label: "Total Paid Amount",
            value: formatMoney(summary.totalPaidAmount),
            type: "paid"
        },
        {
            label: "Total Payments",
            value: summary.totalPayments,
            type: "total"
        },
        {
            label: "Successful Payments",
            value: summary.paidPayments,
            type: "paid"
        },
        {
            label: "Pending Payments",
            value: summary.pendingPayments,
            type: "pending"
        },
        {
            label: "Failed Payments",
            value: summary.failedPayments,
            type: "failed"
        },
        {
            label: "Refunded Amount",
            value: formatMoney(summary.totalRefundedAmount),
            type: "total"
        }

    ] : [];

    return (

        <section className="apm-container">

            {/* Payment Management Header */}

            <div className="apm-header">

                <div>
                    <h2>Payment Management</h2>
                    <p>
                        Monitor customer payment records
                        and transaction statistics.
                    </p>
                </div>

                <span className="apm-test-mode">
                    Test Mode
                </span>

            </div>

            {/* Test Mode Notice */}

            <div className="apm-notice">
                Razorpay test transactions only.
                These amounts do not represent real revenue.
            </div>

            {/* Error Message */}

            {error && (
                <div className="apm-error" role="alert">
                    {error}
                </div>
            )}

            {/* Payment Statistics */}

            {!error && (
                <div className="apm-stats">

                    {stats.map((stat) => (

                        <div
                            key={stat.label}
                            className={`apm-stat ${stat.type}`}
                        >
                            <p>{stat.label}</p>
                            <h3>{stat.value}</h3>
                        </div>

                    ))}

                </div>
            )}

            {/* Payment Filters */}

            <div className="apm-toolbar">

                <h3>Payment Records</h3>

                <div className="apm-actions">

                    <select
                        aria-label="Filter payment status"
                        value={status}
                        onChange={(e) =>
                            setStatus(e.target.value)
                        }
                    >
                        <option value="">
                            All Statuses
                        </option>

                        <option value="PAID">
                            Paid
                        </option>

                        <option value="PENDING">
                            Pending
                        </option>

                        <option value="FAILED">
                            Failed
                        </option>

                        <option value="REFUND_PENDING">
                            Refund Pending
                        </option>

                        <option value="REFUNDED">
                            Refunded
                        </option>

                    </select>

                    <button
                        type="button"
                        disabled={loading}
                        onClick={() =>
                            setRefreshKey((key) => key + 1)
                        }
                    >
                        {loading ? "Loading..." : "Refresh"}
                    </button>

                </div>

            </div>

            {/* Payment Records Table */}

            {loading ? (

                <div className="apm-empty">
                    Loading payment records...
                </div>

            ) : error ? (

                <div className="apm-empty">
                    Please refresh to try again.
                </div>

            ) : payments.length === 0 ? (

                <div className="apm-empty">
                    No payment records found.
                </div>

            ) : (

                <div className="apm-table-wrapper">

                    <table className="apm-table">

                        <thead>

                            <tr>
                                <th>Payment ID</th>
                                <th>Order ID</th>
                                <th>Customer</th>
                                <th>Amount</th>
                                <th>Status</th>
                                <th>Razorpay Order ID</th>
                                <th>Razorpay Payment ID</th>
                                <th>Created At</th>
                            </tr>

                        </thead>

                        <tbody>

                            {payments.map((payment) => (

                                <tr key={payment.id}>

                                    <td>
                                        #{payment.id}
                                    </td>

                                    <td>
                                        #{payment.orderId}
                                    </td>

                                    <td>
                                        <strong>
                                            Customer #{payment.userId}
                                        </strong>

                                        <small>
                                            {payment.orderSynchronized ? "Order synchronized" : "Order not synchronized"}
                                        </small>
                                    </td>

                                    <td className="apm-amount">
                                        {formatMoney(payment.amount)}
                                    </td>

                                    <td>

                                        <span
                                            className={
                                                `apm-status ${
                                                    payment.status.toLowerCase()
                                                }`
                                            }
                                        >
                                            {payment.status.replaceAll(
                                                "_", " "
                                            )}
                                        </span>

                                    </td>

                                    <td className="apm-provider-id">
                                        {payment.razorpayOrderId || "—"}
                                    </td>

                                    <td className="apm-provider-id">
                                        {payment.razorpayPaymentId || "—"}
                                    </td>

                                    <td>
                                        {formatDate(payment.createdAt)}
                                    </td>

                                </tr>

                            ))}

                        </tbody>

                    </table>

                </div>

            )}

            {/* Total Displayed Records */}

            {!loading && !error && (

                <p className="apm-record-count">
                    Showing {payments.length} payment records
                </p>

            )}

        </section>
    );
}
