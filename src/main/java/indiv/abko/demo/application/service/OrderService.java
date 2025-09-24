package indiv.abko.demo.application.service;

import indiv.abko.demo.application.domain.Order;
import indiv.abko.demo.application.port.in.CreateOrderUseCase;
import indiv.abko.demo.application.port.in.GetOrderQuery;
import indiv.abko.demo.application.port.out.LoadOrderPort;
import indiv.abko.demo.application.port.out.SaveOrderPort;
import lombok.RequiredArgsConstructor;

import java.util.Optional;

@RequiredArgsConstructor
public class OrderService implements CreateOrderUseCase, GetOrderQuery {

    private final SaveOrderPort saveOrderPort;
    private final LoadOrderPort loadOrderPort;

    @Override
    public Order createOrder(String product, int quantity) {
        // 비즈니스 로직 (e.g., 재고 확인, 가격 계산 등)
        Order newOrder = new Order(product, quantity);
        return saveOrderPort.save(newOrder);
    }

    @Override
    public Optional<Order> getOrder(Long id) {
        return loadOrderPort.findById(id);
    }
}