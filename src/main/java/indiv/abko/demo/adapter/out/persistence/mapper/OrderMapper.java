package indiv.abko.demo.adapter.out.persistence.mapper;

import indiv.abko.demo.adapter.out.persistence.entity.OrderJpaEntity;
import indiv.abko.demo.application.domain.Order;
import org.springframework.stereotype.Component;

@Component
public class OrderMapper {

    public OrderJpaEntity toEntity(Order order) {
        return new OrderJpaEntity(order.getId(), order.getProduct(), order.getQuantity());
    }

    public Order toDomain(OrderJpaEntity entity) {
        return new Order(entity.getId(), entity.getProduct(), entity.getQuantity());
    }
}