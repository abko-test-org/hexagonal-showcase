package indiv.abko.demo.application.port.in;

import indiv.abko.demo.application.domain.Order;

public interface CreateOrderUseCase {
    Order createOrder(String product, int quantity);
}