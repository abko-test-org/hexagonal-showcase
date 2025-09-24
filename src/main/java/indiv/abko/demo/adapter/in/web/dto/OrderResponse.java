package indiv.abko.demo.adapter.in.web.dto;

import indiv.abko.demo.application.domain.Order;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderResponse {
    private Long id;
    private String product;
    private int quantity;

    public static OrderResponse fromDomain(Order order) {
        return new OrderResponse(order.getId(), order.getProduct(), order.getQuantity());
    }
}