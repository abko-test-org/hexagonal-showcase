package indiv.abko.demo.configuration;

import indiv.abko.demo.application.port.in.CreateOrderUseCase;
import indiv.abko.demo.application.port.in.GetOrderQuery;
import indiv.abko.demo.application.port.out.LoadOrderPort;
import indiv.abko.demo.application.port.out.SaveOrderPort;
import indiv.abko.demo.application.service.OrderService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class BeanConfiguration {

    @Bean
    public CreateOrderUseCase createOrderUseCase(SaveOrderPort saveOrderPort, LoadOrderPort loadOrderPort) {
        return new OrderService(saveOrderPort, loadOrderPort);
    }

    @Bean
    public GetOrderQuery getOrderQuery(SaveOrderPort saveOrderPort, LoadOrderPort loadOrderPort) {
        return new OrderService(saveOrderPort, loadOrderPort);
    }
}