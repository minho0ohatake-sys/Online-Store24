package com.devcamp.apionline_store.backend.util;

import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class VnPayUtilsTest {

    private static final String SECRET = "0123456789abcdef0123456789abcdef";

    @Test
    void signAndVerify() {
        Map<String, String> params = new LinkedHashMap<>();
        params.put("vnp_Version", "2.1.0");
        params.put("vnp_Command", "pay");
        params.put("vnp_TmnCode", "DEMO1234");
        params.put("vnp_Amount", "202000000");
        params.put("vnp_TxnRef", "ORD-1");

        String hash = VnPayUtils.sign(params, SECRET);
        params.put("vnp_SecureHash", hash);

        assertTrue(VnPayUtils.verify(params, SECRET, hash));
        assertFalse(VnPayUtils.verify(params, SECRET, "deadbeef"));
    }

    @Test
    void buildsDataInAlphabeticalOrder() {
        Map<String, String> params = new LinkedHashMap<>();
        params.put("b", "2");
        params.put("a", "1");
        assertEquals("a=1&b=2", VnPayUtils.buildHashData(params));
    }

    @Test
    void removesVietnameseDiacritics() {
        assertEquals("Thanh toan don hang ORD-1", VnPayUtils.ascii("Thanh toán đơn hàng ORD-1"));
        assertEquals("", VnPayUtils.ascii(null));
    }
}
