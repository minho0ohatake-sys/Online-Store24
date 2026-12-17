package com.devcamp.apionline_store.backend.service;

import com.devcamp.apionline_store.backend.dto.common.PageResponse;
import com.devcamp.apionline_store.backend.dto.customer.CustomerRequest;
import com.devcamp.apionline_store.backend.dto.customer.CustomerResponse;
import com.devcamp.apionline_store.backend.dto.order.CustomerInfoRequest;
import com.devcamp.apionline_store.backend.entity.Customer;
import com.devcamp.apionline_store.backend.entity.User;
import com.devcamp.apionline_store.backend.exception.ApiException;
import com.devcamp.apionline_store.backend.repository.CustomerRepository;
import com.devcamp.apionline_store.backend.repository.UserRepository;
import com.devcamp.apionline_store.backend.security.UserPrincipal;
import com.devcamp.apionline_store.backend.util.PhoneUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final UserRepository userRepository;

    public CustomerService(CustomerRepository customerRepository, UserRepository userRepository) {
        this.customerRepository = customerRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public CustomerResponse getMyProfile(UserPrincipal principal) {
        Customer customer = customerRepository.findByUserId(principal.getId())
                .orElseThrow(() -> ApiException.notFound("Tài khoản chưa có hồ sơ khách hàng"));
        return toResponse(customer);
    }

    @Transactional
    public Customer upsertForOrder(CustomerInfoRequest info, UserPrincipal principal) {
        String phone = PhoneUtils.normalize(info.phone());
        if (!PhoneUtils.isValid(phone)) {
            throw ApiException.badRequest("Số điện thoại không hợp lệ");
        }

        Customer customer = customerRepository.findByPhoneNumber(phone).orElse(null);
        if (customer == null && principal != null) {
            customer = customerRepository.findByUserId(principal.getId()).orElse(null);
            if (customer != null && !customer.getPhoneNumber().equals(phone)) {
                if (customerRepository.existsByPhoneNumberAndIdNot(phone, customer.getId())) {
                    throw ApiException.conflict("Số điện thoại đã thuộc về khách hàng khác");
                }
            }
        }

        if (customer == null) {
            customer = new Customer();
            customer.setCreditLimit(BigDecimal.ZERO);
        }

        apply(customer, info, phone);
        if (principal != null && customer.getUser() == null) {
            User user = userRepository.findByIdAndDeletedFalse(principal.getId())
                    .orElseThrow(() -> ApiException.notFound("Không tìm thấy tài khoản"));
            customer.setUser(user);
        }
        return customerRepository.save(customer);
    }

    public void apply(Customer customer, CustomerInfoRequest info, String phone) {
        customer.setLastName(info.lastName().trim());
        customer.setFirstName(info.firstName().trim());
        customer.setPhoneNumber(phone);
        customer.setEmail(info.email() == null || info.email().isBlank() ? null : info.email().trim());
        customer.setAddress(info.address().trim());
        customer.setCity(info.city().trim());
        customer.setDistrict(info.district().trim());
        customer.setWard(info.ward().trim());
        customer.setCountry(info.country() == null || info.country().isBlank()
                ? "Việt Nam" : info.country().trim());
        customer.setDeleted(false);
    }

    @Transactional
    public CustomerResponse updateMyProfile(UserPrincipal principal, CustomerInfoRequest info) {
        String phone = PhoneUtils.normalize(info.phone());
        if (!PhoneUtils.isValid(phone)) {
            throw ApiException.badRequest("Số điện thoại không hợp lệ");
        }
        Customer customer = customerRepository.findByUserId(principal.getId()).orElse(null);
        Customer byPhone = customerRepository.findByPhoneNumber(phone).orElse(null);
        if (byPhone != null && byPhone.getUser() != null
                && !byPhone.getUser().getId().equals(principal.getId())) {
            throw ApiException.conflict("Số điện thoại đã thuộc về khách hàng khác");
        }
        if (customer == null) {
            customer = byPhone != null ? byPhone : new Customer();
            customer.setCreditLimit(customer.getCreditLimit() == null ? BigDecimal.ZERO : customer.getCreditLimit());
        }
        if (customer.getUser() == null) {
            User user = userRepository.findByIdAndDeletedFalse(principal.getId())
                    .orElseThrow(() -> ApiException.notFound("Không tìm thấy tài khoản"));
            customer.setUser(user);
        }
        apply(customer, info, phone);
        return toResponse(customerRepository.save(customer));
    }

    @Transactional(readOnly = true)
    public PageResponse<CustomerResponse> adminSearch(String search, int page, int size) {
        Pageable pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 100),
                Sort.by(Sort.Direction.DESC, "createdAt"));
        String keyword = search == null || search.isBlank() ? null : search.trim();
        Page<Customer> customers = customerRepository.search(keyword, pageable);
        return PageResponse.of(customers.map(this::toResponse));
    }

    @Transactional
    public CustomerResponse adminCreate(CustomerRequest request) {
        String phone = PhoneUtils.normalize(request.phoneNumber());
        if (!PhoneUtils.isValid(phone)) {
            throw ApiException.badRequest("Số điện thoại không hợp lệ");
        }
        if (customerRepository.existsByPhoneNumber(phone)) {
            throw ApiException.conflict("Số điện thoại đã tồn tại");
        }
        Customer customer = new Customer();
        customer.setCreditLimit(BigDecimal.ZERO);
        applyAdmin(customer, request, phone);
        return toResponse(customerRepository.save(customer));
    }

    @Transactional
    public CustomerResponse adminUpdate(Long id, CustomerRequest request) {
        Customer customer = customerRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> ApiException.notFound("Không tìm thấy khách hàng"));
        String phone = PhoneUtils.normalize(request.phoneNumber());
        if (!PhoneUtils.isValid(phone)) {
            throw ApiException.badRequest("Số điện thoại không hợp lệ");
        }
        if (customerRepository.existsByPhoneNumberAndIdNot(phone, id)) {
            throw ApiException.conflict("Số điện thoại đã thuộc khách hàng khác");
        }
        applyAdmin(customer, request, phone);
        return toResponse(customerRepository.save(customer));
    }

    @Transactional
    public void adminDelete(Long id) {
        Customer customer = customerRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> ApiException.notFound("Không tìm thấy khách hàng"));
        customer.setDeleted(true);
        customerRepository.save(customer);
    }

    private void applyAdmin(Customer customer, CustomerRequest request, String phone) {
        customer.setLastName(request.lastName().trim());
        customer.setFirstName(request.firstName().trim());
        customer.setPhoneNumber(phone);
        customer.setEmail(request.email() == null || request.email().isBlank() ? null : request.email().trim());
        customer.setAddress(request.address().trim());
        customer.setCity(request.city().trim());
        customer.setDistrict(request.district().trim());
        customer.setWard(request.ward().trim());
        customer.setCountry(request.country() == null || request.country().isBlank()
                ? "Việt Nam" : request.country().trim());
        customer.setDeleted(false);
    }

    public CustomerResponse toResponse(Customer customer) {
        User user = customer.getUser();
        return new CustomerResponse(customer.getId(), user == null ? null : user.getId(),
                user == null ? null : user.getUsername(), customer.getLastName(), customer.getFirstName(),
                customer.getLastName() + " " + customer.getFirstName(), customer.getPhoneNumber(),
                customer.getEmail(), customer.getAddress(), customer.getCity(), customer.getDistrict(),
                customer.getWard(), customer.getCountry(), customer.getCreatedAt());
    }
}
