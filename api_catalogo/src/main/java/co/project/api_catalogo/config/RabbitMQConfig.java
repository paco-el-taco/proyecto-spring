package co.project.api_catalogo.config;

import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String EXCHANGE = "pedidos.exchange";
    public static final String QUEUE_PEDIDO_CREADO = "pedido.creado.queue";
    public static final String ROUTING_KEY_PEDIDO_CREADO = "pedido.creado";
    
    // Nueva configuración para order.cancelled
    public static final String QUEUE_ORDER_CANCELLED = "order.cancelled.queue";
    public static final String ROUTING_KEY_ORDER_CANCELLED = "order.cancelled";

    @Bean
    public TopicExchange exchange() {
        return new TopicExchange(EXCHANGE);
    }

    @Bean
    public Queue queuePedidoCreado() {
        return new Queue(QUEUE_PEDIDO_CREADO, true);
    }

    @Bean
    public Queue queueOrderCancelled() {
        return new Queue(QUEUE_ORDER_CANCELLED, true);
    }

    @Bean
    public Binding bindingPedidoCreado() {
        return BindingBuilder
                .bind(queuePedidoCreado())
                .to(exchange())
                .with(ROUTING_KEY_PEDIDO_CREADO);
    }

    @Bean
    public Binding bindingOrderCancelled() {
        return BindingBuilder
                .bind(queueOrderCancelled())
                .to(exchange())
                .with(ROUTING_KEY_ORDER_CANCELLED);
    }
}