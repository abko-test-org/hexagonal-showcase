package indiv.abko.demo.adapter.out.persistence;

import indiv.abko.demo.adapter.out.persistence.entity.OrderJpaEntity;
import indiv.abko.demo.adapter.out.persistence.mapper.OrderMapper;
import indiv.abko.demo.adapter.out.persistence.repository.OrderJpaRepository;
import indiv.abko.demo.application.domain.Order;
import indiv.abko.demo.application.port.out.LoadOrderPort;
import indiv.abko.demo.application.port.out.SaveOrderPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class OrderPersistenceAdapter implements SaveOrderPort, LoadOrderPort {

    private final OrderJpaRepository orderJpaRepository;
    private final OrderMapper orderMapper;

    @Override
    public Order save(Order order) {
        OrderJpaEntity entity = orderMapper.toEntity(order);
        OrderJpaEntity savedEntity = orderJpaRepository.save(entity);
        return orderMapper.toDomain(savedEntity);
    }

    @Override
    public Optional<Order> findById(Long id) {
        return orderJpaRepository.findById(id)
                .map(orderMapper::toDomain);
    }
}