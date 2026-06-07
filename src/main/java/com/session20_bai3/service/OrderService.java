package com.session20_bai3.service;

import com.session20_bai3.dto.OrderSummaryDTO;
import com.session20_bai3.entity.OrderStatus;
import com.session20_bai3.entity.PurchaseOrder;
import com.session20_bai3.repository.PurchaseOrderRepository;
import com.session20_bai3.security.CustomUserDetails;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class OrderService {

    private final PurchaseOrderRepository purchaseOrderRepository;

    public OrderService(PurchaseOrderRepository purchaseOrderRepository) {
        this.purchaseOrderRepository = purchaseOrderRepository;
    }

    @Transactional(readOnly = true)
    public OrderSummaryDTO getMyOrderSummary() {
        // 1. Định danh: Lấy user_id hiện tại từ SecurityContextHolder
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (!(principal instanceof CustomUserDetails)) {
            throw new RuntimeException("Thông tin xác thực người dùng không hợp lệ.");
        }
        Long userId = ((CustomUserDetails) principal).getAppUser().getId();

        // 2. Truy xuất thô: Lấy toàn bộ danh sách PurchaseOrder thuộc về user này
        List<PurchaseOrder> allOrders = purchaseOrderRepository.findAllByUserId(userId);

        // 3. Xử lý dữ liệu bằng Stream API
        
        // Lọc dữ liệu: Chỉ giữ lại các đơn hàng có trạng thái là COMPLETED
        List<PurchaseOrder> completedOrders = allOrders.stream()
                .filter(order -> order.getStatus() == OrderStatus.COMPLETED)
                .collect(Collectors.toList());

        // Tính tổng tiền (Total Spent): flatMap sang OrderItem -> mapToDouble -> sum
        double totalSpent = completedOrders.stream()
                .flatMap(order -> order.getOrderItems().stream())
                .mapToDouble(item -> item.getQuantity() * item.getUnitPrice())
                .sum();

        // Chiết xuất danh sách sản phẩm: flatMap sang Product -> map lấy tên sản phẩm -> distinct -> collect
        List<String> purchasedItems = completedOrders.stream()
                .flatMap(order -> order.getOrderItems().stream())
                .map(item -> item.getProduct().getName())
                .distinct()
                .collect(Collectors.toList());

        // 4. Kết quả trả về: Trả về đối tượng OrderSummaryDTO
        return OrderSummaryDTO.builder()
                .totalSpent(totalSpent)
                .purchasedItems(purchasedItems)
                .build();
    }
}
