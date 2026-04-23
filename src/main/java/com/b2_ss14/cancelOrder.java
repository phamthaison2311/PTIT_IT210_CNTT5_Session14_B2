package com.b2_ss14;

import jakarta.transaction.Transaction;
import jakarta.websocket.Session;
import org.springframework.core.annotation.Order;

public void cancelOrder(Long orderId) {
    Session session = HibernateUtils.getSessionFactory().openSession();
    // 1. Khởi tạo Transaction ở đây
    Transaction tx = null;

    try {
        tx = session.beginTransaction();

        Order order = session.get(Order.class, orderId);
        // Bẫy dữ liệu: Kiểm tra đơn hàng tồn tại
        if (order == null) {
            throw new Exception("Đơn hàng không tồn tại!");
        }

        // Bước 1: Hủy đơn hàng
        order.setStatus("CANCELLED");
        session.update(order);

        // Bước 2: Hoàn kho
        // Nếu getProductId() null, dòng tiếp theo sẽ gây lỗi và nhảy vào catch
        Product product = session.get(Product.class, order.getProductId());
        if (product == null) {
            throw new Exception("Sản phẩm không tồn tại trong hệ thống kho!");
        }

        product.setStock(product.getStock() + order.getQuantity());
        session.update(product);

        // 2. Xác nhận hoàn tất tất cả các bước trên
        tx.commit();
        System.out.println("Hủy đơn hàng và hoàn kho thành công!");

    } catch (Exception e) {
        // 3. Xử lý khôi phục dữ liệu (Rollback) nếu có bất kỳ bước nào thất bại
        if (tx != null) {
            tx.rollback();
        }
        System.out.println("Lỗi hệ thống: " + e.getMessage() + ". Toàn bộ thao tác đã được hủy bỏ.");
    } finally {
        session.close();
    }
}
