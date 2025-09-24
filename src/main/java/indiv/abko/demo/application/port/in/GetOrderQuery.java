package indiv.abko.demo.application.port.in;

import indiv.abko.demo.application.domain.Order;

import java.util.Optional;

public interface GetOrderQuery {
    Optional<Order> getOrder(Long id);
}