package com.devcamp.apionline_store.backend.dto.customer;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CustomerRequest(
        @NotBlank(message = "Họ không được để trống")
        @Size(max = 50, message = "Họ tối đa 50 ký tự")
        String lastName,

        @NotBlank(message = "Tên không được để trống")
        @Size(max = 50, message = "Tên tối đa 50 ký tự")
        String firstName,

        @NotBlank(message = "Số điện thoại không được để trống")
        @Pattern(regexp = "^(0[0-9]{9}|[+]84[0-9]{9})$", message = "Số điện thoại không hợp lệ")
        String phoneNumber,

        @Email(message = "Email không hợp lệ")
        @Size(max = 100, message = "Email tối đa 100 ký tự")
        String email,

        @NotBlank(message = "Địa chỉ không được để trống")
        @Size(max = 255, message = "Địa chỉ tối đa 255 ký tự")
        String address,

        @NotBlank(message = "Tỉnh/Thành phố không được để trống")
        @Size(max = 50, message = "Tỉnh/Thành phố tối đa 50 ký tự")
        String city,

        @NotBlank(message = "Quận/Huyện không được để trống")
        @Size(max = 50, message = "Quận/Huyện tối đa 50 ký tự")
        String district,

        @NotBlank(message = "Phường/Xã không được để trống")
        @Size(max = 50, message = "Phường/Xã tối đa 50 ký tự")
        String ward,

        @Size(max = 50, message = "Quốc gia tối đa 50 ký tự")
        String country
) {
}
