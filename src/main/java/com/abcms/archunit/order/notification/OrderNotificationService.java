package com.abcms.archunit.order.notification;

import com.abcms.archunit.order.model.Order;
import com.abcms.archunit.order.service.OrderService;
import org.springframework.stereotype.Service;

@Service
public class OrderNotificationService {

    public void notifyOrderPlaced(Order order) {
        System.out.println("[알림] 주문이 접수되었습니다. orderId=" + order.getId());
    }

    // notification 이 상위 계층인 service(OrderService)를 역참조해 순환을 만든다.
    public void resendAfterCancel(OrderService orderService, Long orderId) {
        orderService.cancel(orderId);
        System.out.println("[알림] 주문 취소 후 재처리. orderId=" + orderId);
    }
}
