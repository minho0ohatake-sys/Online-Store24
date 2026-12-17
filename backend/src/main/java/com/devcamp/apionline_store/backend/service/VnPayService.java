package com.devcamp.apionline_store.backend.service;

import com.devcamp.apionline_store.backend.config.VnPayConfig;
import com.devcamp.apionline_store.backend.entity.Order;
import com.devcamp.apionline_store.backend.exception.ApiException;
import com.devcamp.apionline_store.backend.util.VnPayUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class VnPayService {

    private static final ZoneId VN_ZONE = ZoneId.of("Asia/Ho_Chi_Minh");
    private static final DateTimeFormatter VNP_DATE = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    private final VnPayConfig config;

    public VnPayService(VnPayConfig config) {
        this.config = config;
    }

    public boolean isConfigured() {
        return config.isConfigured();
    }

    public String createPaymentUrl(Order order, String ipAddress) {
        if (!config.isConfigured()) {
            throw ApiException.badRequest("Chưa cấu hình VNPay (VNP_TMN_CODE / VNP_HASH_SECRET)");
        }

        LocalDateTime now = LocalDateTime.now(VN_ZONE);
        Map<String, String> params = new LinkedHashMap<>();
        params.put("vnp_Version", config.getVersion());
        params.put("vnp_Command", "pay");
        params.put("vnp_TmnCode", config.getTmnCode());
        params.put("vnp_Amount", amountInCents(order.getTotalAmount()));
        params.put("vnp_CurrCode", "VND");
        params.put("vnp_TxnRef", order.getOrderCode());
        params.put("vnp_OrderInfo", VnPayUtils.ascii("Thanh toan don hang " + order.getOrderCode()));
        params.put("vnp_OrderType", "other");
        params.put("vnp_Locale", "vn");
        params.put("vnp_ReturnUrl", config.getReturnUrl());
        params.put("vnp_IpAddr", StringUtils.hasText(ipAddress) ? ipAddress : "127.0.0.1");
        params.put("vnp_CreateDate", now.format(VNP_DATE));
        params.put("vnp_ExpireDate", now.plusMinutes(config.getExpireMinutes()).format(VNP_DATE));

        String secureHash = VnPayUtils.sign(params, config.getHashSecret());
        return config.getPayUrl() + "?" + VnPayUtils.buildQuery(params)
                + "&vnp_SecureHash=" + secureHash;
    }

    public boolean verifyCallback(Map<String, String> params) {
        if (!config.isConfigured()) {
            return false;
        }
        return VnPayUtils.verify(params, config.getHashSecret(), params.get("vnp_SecureHash"));
    }

    private String amountInCents(BigDecimal amount) {
        return amount.multiply(BigDecimal.valueOf(100))
                .setScale(0, RoundingMode.HALF_UP)
                .toPlainString();
    }
}
