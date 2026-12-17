package com.devcamp.apionline_store.backend.util;

import java.util.regex.Pattern;

public final class PhoneUtils {

    private static final Pattern VALID = Pattern.compile("^(0[0-9]{9}|[+]84[0-9]{9})$");

    private PhoneUtils() {
    }

    /**
     * Chuẩn hóa số điện thoại Việt Nam về dạng 0xxxxxxxxx.
     * Chấp nhận khoảng trắng, dấu chấm, gạch ngang và tiền tố +84.
     */
    public static String normalize(String raw) {
        if (raw == null) {
            return null;
        }
        String value = raw.trim().replaceAll("[\\s.\\-()]", "");
        if (value.startsWith("+84")) {
            value = "0" + value.substring(3);
        } else if (value.startsWith("84") && value.length() == 11) {
            value = "0" + value.substring(2);
        }
        return value;
    }

    public static boolean isValid(String raw) {
        String value = normalize(raw);
        return value != null && VALID.matcher(value).matches();
    }
}
