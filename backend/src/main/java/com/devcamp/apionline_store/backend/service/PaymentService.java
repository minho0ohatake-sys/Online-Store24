package com.devcamp.apionline_store.backend.service;

import com.devcamp.apionline_store.backend.dto.order.PaymentResultResponse;
import com.devcamp.apionline_store.backend.entity.*;
import com.devcamp.apionline_store.backend.exception.ApiException;
import com.devcamp.apionline_store.backend.repository.*;
import com.devcamp.apionline_store.backend.security.UserPrincipal;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class PaymentService {

    private static final Logger log = LoggerFactory.getLogger(PaymentService.class);

    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;
    private final OrderStatusHistoryRepository historyRepository;
    private final ProductRepository productRepository;
    private final VnPayService vnPayService;
    private final int expireMinutes;

    public PaymentService(PaymentRepository paymentRepository, OrderRepository orderRepository,
                          OrderStatusHistoryRepository historyRepository, ProductRepository productRepository,
                          VnPayService vnPayService,
                          @Value("${app.vnpay.expire-minutes}") int expireMinutes) {
        this.paymentRepository = paymentRepository;
        this.orderRepository = orderRepository;
        this.historyRepository = historyRepository;
        this.productRepository = productRepository;
        this.vnPayService = vnPayService;
        this.expireMinutes = expireMinutes;
    }

    @Transactional(readOnly = true)
    public PaymentResultResponse verifyReturnOnly(Map<String, String> params) {
        if (!vnPayService.isConfigured()) {
            return new PaymentResultResponse(false, "99", params.get("vnp_TxnRef"), null, null,
                    "Chưa cấu hình VNPay", null);
        }
        if (!vnPayService.verifyCallback(params)) {
            return new PaymentResultResponse(false, "04", params.get("vnp_TxnRef"), null, null,
                    "Chữ ký không hợp lệ", null);
        }
        boolean success = "00".equals(params.get("vnp_ResponseCode"))
                && "00".equals(params.get("vnp_TransactionStatus"));
        return new PaymentResultResponse(success, "00", params.get("vnp_TxnRef"),
                params.get("vnp_ResponseCode"), params.get("vnp_TransactionStatus"),
                success ? "Thanh toán thành công" : "Thanh toán thất bại", null);
    }

    @Transactional
    public PaymentResultResponse processCallback(Map<String, String> params) {
        if (!vnPayService.isConfigured()) {
            return new PaymentResultResponse(false, "99", null, null, null,
                    "Chưa cấu hình VNPay", null);
        }
        if (!vnPayService.verifyCallback(params)) {
            return new PaymentResultResponse(false, "04", params.get("vnp_TxnRef"), null, null,
                    "Chữ ký không hợp lệ", null);
        }

        String txnRef = params.get("vnp_TxnRef");
        Payment payment = paymentRepository.findByCheckNumberForUpdate(txnRef).orElse(null);
        if (payment == null) {
            return new PaymentResultResponse(false, "01", txnRef, params.get("vnp_ResponseCode"),
                    params.get("vnp_TransactionStatus"), "Không tìm thấy giao dịch", null);
        }

        BigDecimal callbackAmount = parseAmount(params.get("vnp_Amount"));
        if (callbackAmount == null
                || callbackAmount.compareTo(payment.getAmount().multiply(BigDecimal.valueOf(100))) != 0) {
            return new PaymentResultResponse(false, "03", txnRef, params.get("vnp_ResponseCode"),
                    params.get("vnp_TransactionStatus"), "Số tiền không khớp", payment.getAmount());
        }

        if (payment.getStatus() == PaymentTxnStatus.SUCCESS) {
            return new PaymentResultResponse(true, "02", txnRef, params.get("vnp_ResponseCode"),
                    params.get("vnp_TransactionStatus"), "Giao dịch đã được xác nhận trước đó",
                    payment.getAmount());
        }

        String responseCode = params.get("vnp_ResponseCode");
        String transactionStatus = params.get("vnp_TransactionStatus");
        boolean success = "00".equals(responseCode) && "00".equals(transactionStatus);

        Order order = payment.getOrder();
        payment.setRawResponse(toJson(params));
        payment.setVnpTransactionNo(params.get("vnp_TransactionNo"));
        payment.setVnpBankCode(params.get("vnp_BankCode"));
        payment.setVnpResponseCode(responseCode);
        payment.setOrderInfo(params.get("vnp_OrderInfo"));

        if (success) {
            payment.setStatus(PaymentTxnStatus.SUCCESS);
            payment.setPaymentDate(LocalDateTime.now());

            if (order.getStatus() == OrderStatus.PENDING) {
                order.setPaymentStatus(OrderPaymentStatus.PAID);
                order.setStatus(OrderStatus.CONFIRMED);
                historyRepository.save(history(order, OrderStatus.PENDING, OrderStatus.CONFIRMED,
                        "VNPAY thanh toán thành công", null));
            } else if (order.getStatus() == OrderStatus.CANCELLED) {
                log.warn("VNPAY thanh toán cho đơn đã hủy: {}", order.getOrderCode());
                historyRepository.save(history(order, null, OrderStatus.CANCELLED,
                        "Thanh toán VNPAY đến sau khi đơn đã hủy - cần hoàn tiền", null));
            } else {
                order.setPaymentStatus(OrderPaymentStatus.PAID);
            }
            orderRepository.save(order);
        } else {
            payment.setStatus(PaymentTxnStatus.FAILED);
            order.setPaymentStatus(OrderPaymentStatus.FAILED);
            orderRepository.save(order);
        }

        paymentRepository.save(payment);
        return new PaymentResultResponse(success, "00", txnRef, responseCode, transactionStatus,
                success ? "Thanh toán thành công" : "Thanh toán thất bại", payment.getAmount());
    }

    @Transactional
    public String createRetryUrl(Long orderId, UserPrincipal principal, String ipAddress) {
        Order order = orderRepository.findByIdAndCustomerUserId(orderId, principal.getId())
                .orElseThrow(() -> ApiException.notFound("Không tìm thấy đơn hàng"));
        if (order.getPaymentMethod() != PaymentMethod.VNPAY) {
            throw ApiException.badRequest("Đơn hàng không thanh toán bằng VNPAY");
        }
        if (order.getPaymentStatus() == OrderPaymentStatus.PAID) {
            throw ApiException.badRequest("Đơn hàng đã được thanh toán");
        }
        if (order.getStatus() != OrderStatus.PENDING) {
            throw ApiException.badRequest("Đơn hàng không ở trạng thái chờ thanh toán");
        }

        Payment payment = new Payment();
        payment.setOrder(order);
        payment.setCustomer(order.getCustomer());
        payment.setProvider(PaymentMethod.VNPAY);
        payment.setCheckNumber(order.getOrderCode() + "-R" + System.currentTimeMillis());
        payment.setAmount(order.getTotalAmount());
        payment.setStatus(PaymentTxnStatus.PENDING);
        payment.setOrderInfo("Thanh toan lai don hang " + order.getOrderCode());
        paymentRepository.save(payment);
        return vnPayService.createPaymentUrl(order, ipAddress);
    }

    @Transactional
    public int cancelExpiredVnPayOrders() {
        LocalDateTime cutoff = LocalDateTime.now().minusMinutes(expireMinutes);
        List<Order> orders = orderRepository
                .findByPaymentMethodAndPaymentStatusAndStatusAndOrderDateBefore(
                        PaymentMethod.VNPAY, OrderPaymentStatus.UNPAID, OrderStatus.PENDING, cutoff);
        int cancelled = 0;
        for (Order order : orders) {
            restoreStock(order);
            order.setStatus(OrderStatus.CANCELLED);
            orderRepository.save(order);
            for (Payment payment : paymentRepository.findByOrderIdOrderByIdDesc(order.getId())) {
                if (payment.getStatus() == PaymentTxnStatus.PENDING) {
                    payment.setStatus(PaymentTxnStatus.CANCELLED);
                    paymentRepository.save(payment);
                }
            }
            historyRepository.save(history(order, OrderStatus.PENDING, OrderStatus.CANCELLED,
                    "Hủy tự động do quá hạn thanh toán VNPAY", null));
            cancelled++;
        }
        if (cancelled > 0) {
            log.info("Đã hủy {} đơn VNPAY quá hạn thanh toán", cancelled);
        }
        return cancelled;
    }

    @Transactional
    public void restoreStock(Order order) {
        Map<Long, Integer> quantities = new HashMap<>();
        for (OrderDetail detail : order.getDetails()) {
            quantities.merge(detail.getProduct().getId(), detail.getQuantityOrder(), Integer::sum);
        }
        if (quantities.isEmpty()) {
            return;
        }
        List<Product> products = productRepository.findAllByIdForUpdate(new ArrayList<>(quantities.keySet()));
        for (Product product : products) {
            product.setQuantityInStock(product.getQuantityInStock() + quantities.getOrDefault(product.getId(), 0));
        }
        productRepository.saveAll(products);
    }

    private OrderStatusHistory history(Order order, OrderStatus from, OrderStatus to, String note, User user) {
        OrderStatusHistory history = new OrderStatusHistory();
        history.setOrder(order);
        history.setFromStatus(from);
        history.setToStatus(to);
        history.setNote(note);
        history.setChangedBy(user);
        return history;
    }

    private BigDecimal parseAmount(String raw) {
        try {
            return raw == null ? null : new BigDecimal(raw);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private String toJson(Map<String, String> params) {
        StringBuilder sb = new StringBuilder("{");
        boolean first = true;
        for (Map.Entry<String, String> entry : new TreeMap<>(params).entrySet()) {
            if (!first) {
                sb.append(',');
            }
            first = false;
            sb.append('"').append(escape(entry.getKey())).append("\":\"")
                    .append(escape(entry.getValue())).append('"');
        }
        return sb.append('}').toString();
    }

    private String escape(String value) {
        if (value == null) {
            return "";
        }
        return value.replace("\\", "\\\\").replace("\"", "\\\"")
                .replace("\n", "\\n").replace("\r", "\\r").replace("\t", "\\t");
    }
}
