package indiv.abko.demo.adapter.in.web;

import indiv.abko.demo.adapter.in.web.dto.CreateOrderRequest;
import indiv.abko.demo.adapter.in.web.dto.OrderResponse;
import indiv.abko.demo.application.domain.Order;
import indiv.abko.demo.application.port.in.CreateOrderUseCase;
import indiv.abko.demo.application.port.in.GetOrderQuery;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequiredArgsConstructor
@RequestMapping("/orders")
public class OrderController {

    private final CreateOrderUseCase createOrderUseCase;
    private final GetOrderQuery getOrderQuery;

    @PostMapping
    public ResponseEntity<OrderResponse> createOrder(@RequestBody CreateOrderRequest request) {
        Order order = createOrderUseCase.createOrder(request.getProduct(), request.getQuantity());
        return ResponseEntity.ok(OrderResponse.fromDomain(order));
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrderResponse> getOrder(@PathVariable Long id) {
        Optional<Order> orderOpt = getOrderQuery.getOrder(id);
        if (orderOpt.isPresent()) {
            return ResponseEntity.ok(OrderResponse.fromDomain(orderOpt.get()));
        } else {
            return ResponseEntity.notFound().build();
        }
    }
}