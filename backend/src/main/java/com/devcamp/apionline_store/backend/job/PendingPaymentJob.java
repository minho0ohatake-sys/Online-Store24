package com.devcamp.apionline_store.backend.job;

import com.devcamp.apionline_store.backend.service.PaymentService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class PendingPaymentJob {

    private static final Logger log = LoggerFactory.getLogger(PendingPaymentJob.class);
    private final PaymentService paymentService;

    public PendingPaymentJob(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @Scheduled(fixedDelayString = "${app.vnpay.cancel-job-delay-ms:300000}", initialDelay = 60000)
    public void cancelExpiredOrders() {
        try {
            paymentService.cancelExpiredVnPayOrders();
        } catch (Exception e) {
            log.error("Lỗi khi hủy đơn VNPAY quá hạn", e);
        }
    }
}
