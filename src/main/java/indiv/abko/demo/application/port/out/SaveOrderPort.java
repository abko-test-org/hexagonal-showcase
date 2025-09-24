package indiv.abko.demo.application.port.out;

import indiv.abko.demo.application.domain.Order;

public interface SaveOrderPort {
    Order save(Order order);
}