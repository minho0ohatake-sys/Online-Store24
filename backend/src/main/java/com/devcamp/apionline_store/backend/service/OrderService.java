package com.devcamp.apionline_store.backend.service;

import com.devcamp.apionline_store.backend.dto.common.PageResponse;
import com.devcamp.apionline_store.backend.dto.order.*;
import com.devcamp.apionline_store.backend.entity.*;
import com.devcamp.apionline_store.backend.exception.ApiException;
import com.devcamp.apionline_store.backend.repository.*;
import com.devcamp.apionline_store.backend.security.UserPrincipal;
import com.devcamp.apionline_store.backend.util.OrderCodeGenerator;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class OrderService {

    private static final BigDecimal FREE_SHIPPING_THRESHOLD = new BigDecimal("5000000");
    private static final BigDecimal SHIPPING_FEE = new BigDecimal("30000");

    private final OrderRepository orderRepository;
    private final OrderDetailRepository orderDetailRepository;
    private final OrderStatusHistoryRepository historyRepository;
    private final PaymentRepository paymentRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final CustomerService customerService;
    private final PaymentService paymentService;
    private final VnPayService vnPayService;
    private final OrderCodeGenerator codeGenerator;

    public OrderService(OrderRepository orderRepository, OrderDetailRepository orderDetailRepository,
                        OrderStatusHistoryRepository historyRepository, PaymentRepository paymentRepository,
                        ProductRepository productRepository, UserRepository userRepository,
                        CustomerService customerService, PaymentService paymentService,
                        VnPayService vnPayService, OrderCodeGenerator codeGenerator) {
        this.orderRepository = orderRepository;
        this.orderDetailRepository = orderDetailRepository;
        this.historyRepository = historyRepository;
        this.paymentRepository = paymentRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
        this.customerService = customerService;
        this.paymentService = paymentService;
        this.vnPayService = vnPayService;
        this.codeGenerator = codeGenerator;
    }

    @Transactional
    public CreateOrderResponse create(OrderCreateRequest request, UserPrincipal principal, String ipAddress) {
        Map<Long, Integer> quantities = new LinkedHashMap<>();
        for (OrderItemRequest item : request.items()) {
            if (item.quantity() == null || item.quantity() <= 0) {
                throw ApiException.badRequest("Số lượng sản phẩm phải lớn hơn 0");
            }
            quantities.merge(item.productId(), item.quantity(), Integer::sum);
        }
        if (quantities.isEmpty()) {
            throw ApiException.badRequest("Giỏ hàng không được để trống");
        }

        List<Long> ids = new ArrayList<>(quantities.keySet());
        Collections.sort(ids);
        List<Product> products = productRepository.findAllByIdForUpdate(ids);
        if (products.size() != ids.size()) {
            throw ApiException.badRequest("Có sản phẩm không tồn tại");
        }

        Map<Long, Product> productMap = new HashMap<>();
        BigDecimal subtotal = BigDecimal.ZERO;
        for (Product product : products) {
            if (Boolean.TRUE.equals(product.getDeleted())) {
                throw ApiException.badRequest("Sản phẩm đã ngừng bán: " + product.getProductName());
            }
            int quantity = quantities.get(product.getId());
            if (product.getQuantityInStock() < quantity) {
                throw ApiException.badRequest("Sản phẩm " + product.getProductName()
                        + " chỉ còn " + product.getQuantityInStock() + " sản phẩm");
            }
            BigDecimal unitPrice = effectivePrice(product);
            subtotal = subtotal.add(unitPrice.multiply(BigDecimal.valueOf(quantity)));
            productMap.put(product.getId(), product);
        }

        BigDecimal shippingFee = subtotal.compareTo(FREE_SHIPPING_THRESHOLD) >= 0 ? BigDecimal.ZERO : SHIPPING_FEE;
        BigDecimal total = subtotal.add(shippingFee);

        Customer customer = customerService.upsertForOrder(request.customer(), principal);

        Order order = new Order();
        order.setOrderCode(generateUniqueCode());
        order.setCustomer(customer);
        order.setOrderDate(LocalDateTime.now());
        order.setRequiredDate(LocalDateTime.now().plusDays(3));
        order.setStatus(OrderStatus.PENDING);
        order.setPaymentMethod(request.paymentMethod());
        order.setPaymentStatus(OrderPaymentStatus.UNPAID);
        order.setSubtotal(subtotal);
        order.setShippingFee(shippingFee);
        order.setDiscountAmount(BigDecimal.ZERO);
        order.setTotalAmount(total);
        order.setComments(request.comments());
        orderRepository.save(order);

        for (Map.Entry<Long, Integer> entry : quantities.entrySet()) {
            Product product = productMap.get(entry.getKey());
            int quantity = entry.getValue();

            OrderDetail detail = new OrderDetail();
            detail.setOrder(order);
            detail.setProduct(product);
            detail.setProductName(product.getProductName());
            detail.setQuantityOrder(quantity);
            detail.setPriceEach(effectivePrice(product));
            orderDetailRepository.save(detail);
            order.getDetails().add(detail);

            product.setQuantityInStock(product.getQuantityInStock() - quantity);
            productRepository.save(product);
        }

        historyRepository.save(history(order, null, OrderStatus.PENDING, "Khách đặt hàng", null));

        Payment payment = new Payment();
        payment.setOrder(order);
        payment.setCustomer(customer);
        payment.setProvider(request.paymentMethod());
        payment.setCheckNumber(order.getOrderCode());
        payment.setAmount(total);
        payment.setStatus(PaymentTxnStatus.PENDING);
        payment.setOrderInfo("Thanh toan don hang " + order.getOrderCode());
        paymentRepository.save(payment);

        String paymentUrl = null;
        if (request.paymentMethod() == PaymentMethod.VNPAY) {
            paymentUrl = vnPayService.createPaymentUrl(order, ipAddress);
        }

        return new CreateOrderResponse(toResponse(order), paymentUrl);
    }

    @Transactional(readOnly = true)
    public PageResponse<OrderResponse> myOrders(UserPrincipal principal, int page, int size) {
        Pageable pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 50),
                Sort.by(Sort.Direction.DESC, "orderDate"));
        Page<Order> orders = orderRepository.findByCustomerUserId(principal.getId(), pageable);
        return PageResponse.of(orders.map(this::toResponse));
    }

    @Transactional(readOnly = true)
    public OrderResponse myOrder(Long id, UserPrincipal principal) {
        Order order = orderRepository.findByIdAndCustomerUserId(id, principal.getId())
                .orElseThrow(() -> ApiException.notFound("Không tìm thấy đơn hàng"));
        return toResponse(order);
    }

    @Transactional(readOnly = true)
    public PageResponse<OrderResponse> adminSearch(OrderStatus status, OrderPaymentStatus paymentStatus,
                                                   LocalDate from, LocalDate to, int page, int size) {
        LocalDateTime fromTime = from == null ? null : from.atStartOfDay();
        LocalDateTime toTime = to == null ? null : to.plusDays(1).atStartOfDay();
        Pageable pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 100),
                Sort.by(Sort.Direction.DESC, "orderDate"));
        Page<Order> orders = orderRepository.searchAdmin(status, paymentStatus, fromTime, toTime, pageable);
        return PageResponse.of(orders.map(this::toResponse));
    }

    @Transactional(readOnly = true)
    public OrderResponse adminDetail(Long id) {
        Order order = orderRepository.findDetailedById(id)
                .orElseThrow(() -> ApiException.notFound("Không tìm thấy đơn hàng"));
        return toResponse(order);
    }

    @Transactional
    public OrderResponse updateStatus(Long id, OrderStatusUpdateRequest request, UserPrincipal principal) {
        Order order = orderRepository.findByIdForUpdate(id)
                .orElseThrow(() -> ApiException.notFound("Không tìm thấy đơn hàng"));
        OrderStatus current = order.getStatus();
        OrderStatus target = request.status();
        if (current == target) {
            throw ApiException.badRequest("Trạng thái đơn hàng không thay đổi");
        }
        if (!isAllowedTransition(current, target)) {
            throw ApiException.badRequest("Không thể chuyển từ " + current + " sang " + target);
        }

        User admin = userRepository.getReferenceById(principal.getId());

        if (target == OrderStatus.CANCELLED) {
            paymentService.restoreStock(order);
            if (order.getPaymentStatus() == OrderPaymentStatus.PAID) {
                order.setPaymentStatus(OrderPaymentStatus.REFUNDED);
                paymentRepository.findByOrderIdAndStatus(order.getId(), PaymentTxnStatus.SUCCESS)
                        .forEach(p -> {
                            p.setStatus(PaymentTxnStatus.REFUNDED);
                            paymentRepository.save(p);
                        });
            }
        }

        if (target == OrderStatus.SHIPPING || target == OrderStatus.COMPLETED) {
            order.setShippedDate(LocalDateTime.now());
        }

        if (target == OrderStatus.COMPLETED && order.getPaymentMethod() == PaymentMethod.COD) {
            order.setPaymentStatus(OrderPaymentStatus.PAID);
            paymentRepository.findByOrderIdAndStatus(order.getId(), PaymentTxnStatus.PENDING)
                    .forEach(p -> {
                        p.setStatus(PaymentTxnStatus.SUCCESS);
                        p.setPaymentDate(LocalDateTime.now());
                        paymentRepository.save(p);
                    });
        }

        order.setStatus(target);
        orderRepository.save(order);
        historyRepository.save(history(order, current, target,
                request.note() == null || request.note().isBlank() ? "Cập nhật bởi quản trị viên" : request.note(),
                admin));
        return toResponse(order);
    }

    private boolean isAllowedTransition(OrderStatus from, OrderStatus to) {
        return switch (from) {
            case PENDING -> to == OrderStatus.CONFIRMED || to == OrderStatus.CANCELLED;
            case CONFIRMED -> to == OrderStatus.SHIPPING || to == OrderStatus.CANCELLED;
            case SHIPPING -> to == OrderStatus.COMPLETED || to == OrderStatus.CANCELLED;
            case COMPLETED, CANCELLED -> false;
        };
    }

    private String generateUniqueCode() {
        for (int i = 0; i < 5; i++) {
            String code = codeGenerator.generate();
            if (!orderRepository.existsByOrderCode(code)) {
                return code;
            }
        }
        throw new ApiException(org.springframework.http.HttpStatus.INTERNAL_SERVER_ERROR,
                "Không sinh được mã đơn hàng");
    }

    private BigDecimal effectivePrice(Product product) {
        return product.getSalePrice() == null ? product.getPrice() : product.getSalePrice();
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

    public OrderResponse toResponse(Order order) {
        List<OrderDetailResponse> items = order.getDetails().stream()
                .map(d -> {
                    BigDecimal lineTotal = d.getLineTotal() != null
                            ? d.getLineTotal()
                            : d.getPriceEach().multiply(BigDecimal.valueOf(d.getQuantityOrder()));
                    return new OrderDetailResponse(d.getProduct().getId(), d.getProduct().getProductCode(),
                            d.getProductName(), d.getProduct().getImageUrl(), d.getQuantityOrder(),
                            d.getPriceEach(), lineTotal);
                })
                .toList();
        Customer customer = order.getCustomer();
        return new OrderResponse(order.getId(), order.getOrderCode(),
                customer.getLastName() + " " + customer.getFirstName(), customer.getPhoneNumber(),
                order.getStatus(), order.getPaymentMethod(), order.getPaymentStatus(),
                order.getSubtotal(), order.getShippingFee(), order.getDiscountAmount(), order.getTotalAmount(),
                order.getComments(), order.getOrderDate(), order.getRequiredDate(), order.getShippedDate(), items);
    }
}
