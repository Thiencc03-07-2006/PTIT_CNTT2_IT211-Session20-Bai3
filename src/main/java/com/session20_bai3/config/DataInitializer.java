package com.session20_bai3.config;

import com.session20_bai3.entity.*;
import com.session20_bai3.repository.AppUserRepository;
import com.session20_bai3.repository.OrderItemRepository;
import com.session20_bai3.repository.ProductRepository;
import com.session20_bai3.repository.PurchaseOrderRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

    private final AppUserRepository userRepository;
    private final ProductRepository productRepository;
    private final PurchaseOrderRepository purchaseOrderRepository;
    private final OrderItemRepository orderItemRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(AppUserRepository userRepository,
                           ProductRepository productRepository,
                           PurchaseOrderRepository purchaseOrderRepository,
                           OrderItemRepository orderItemRepository,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.productRepository = productRepository;
        this.purchaseOrderRepository = purchaseOrderRepository;
        this.orderItemRepository = orderItemRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) throws Exception {
        if (userRepository.count() == 0) {
            // 1. Tạo người dùng mẫu
            AppUser testUser = AppUser.builder()
                    .username("testuser")
                    .password(passwordEncoder.encode("password123"))
                    .email("testuser@example.com")
                    .build();
            testUser = userRepository.save(testUser);

            // 2. Tạo sản phẩm mẫu
            Product productA = Product.builder().name("Sản phẩm A").price(100.0).build();
            Product productB = Product.builder().name("Sản phẩm B").price(200.0).build();
            Product productC = Product.builder().name("Sản phẩm C").price(150.0).build();
            
            productRepository.save(productA);
            productRepository.save(productB);
            productRepository.save(productC);

            // 3. Tạo các đơn hàng mẫu cho testUser

            // Đơn hàng 1: Trạng thái COMPLETED (Thành công)
            // Chi tiết: 2 Sản phẩm A (2 x 100 = 200), 1 Sản phẩm B (1 x 200 = 200). Tổng = 400
            PurchaseOrder order1 = PurchaseOrder.builder()
                    .orderDate(LocalDateTime.now().minusDays(5))
                    .status(OrderStatus.COMPLETED)
                    .user(testUser)
                    .build();
            order1 = purchaseOrderRepository.save(order1);

            OrderItem item1 = OrderItem.builder().order(order1).product(productA).quantity(2).unitPrice(100.0).build();
            OrderItem item2 = OrderItem.builder().order(order1).product(productB).quantity(1).unitPrice(200.0).build();
            orderItemRepository.saveAll(List.of(item1, item2));

            // Đơn hàng 2: Trạng thái COMPLETED (Thành công)
            // Chi tiết: 1 Sản phẩm C (1 x 150 = 150). Tổng = 150
            // Tổng tiêu dùng từ COMPLETED (order1 + order2) = 400 + 150 = 550.0
            // Các sản phẩm đã mua: Sản phẩm A, Sản phẩm B, Sản phẩm C
            PurchaseOrder order2 = PurchaseOrder.builder()
                    .orderDate(LocalDateTime.now().minusDays(3))
                    .status(OrderStatus.COMPLETED)
                    .user(testUser)
                    .build();
            order2 = purchaseOrderRepository.save(order2);

            OrderItem item3 = OrderItem.builder().order(order2).product(productC).quantity(1).unitPrice(150.0).build();
            orderItemRepository.save(item3);

            // Đơn hàng 3: Trạng thái PENDING (Đang xử lý) - Không được tính vào thống kê
            // Chi tiết: 3 Sản phẩm A (3 x 100 = 300)
            PurchaseOrder order3 = PurchaseOrder.builder()
                    .orderDate(LocalDateTime.now().minusDays(1))
                    .status(OrderStatus.PENDING)
                    .user(testUser)
                    .build();
            order3 = purchaseOrderRepository.save(order3);

            OrderItem item4 = OrderItem.builder().order(order3).product(productA).quantity(3).unitPrice(100.0).build();
            orderItemRepository.save(item4);

            // Đơn hàng 4: Trạng thái CANCELED (Đã hủy) - Không được tính vào thống kê
            // Chi tiết: 1 Sản phẩm B (1 x 200 = 200)
            PurchaseOrder order4 = PurchaseOrder.builder()
                    .orderDate(LocalDateTime.now())
                    .status(OrderStatus.CANCELED)
                    .user(testUser)
                    .build();
            order4 = purchaseOrderRepository.save(order4);

            OrderItem item5 = OrderItem.builder().order(order4).product(productB).quantity(1).unitPrice(200.0).build();
            orderItemRepository.save(item5);

            System.out.println("Khởi tạo dữ liệu mẫu thành công cho người dùng 'testuser'!");
        }
    }
}
