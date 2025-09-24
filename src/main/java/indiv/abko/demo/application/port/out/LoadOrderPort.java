package indiv.abko.demo.application.port.out;

import indiv.abko.demo.application.domain.Order;

import java.util.Optional;

public interface LoadOrderPort {
    Optional<Order> findById(Long id);
}