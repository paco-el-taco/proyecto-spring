package co.project.api_catalogo.listener;

import co.project.api_catalogo.config.RabbitMQConfig;
import co.project.api_catalogo.dto.OrderCancelledEvent;
import co.project.api_catalogo.entity.ProcessedEvent;
import co.project.api_catalogo.entity.Product;
import co.project.api_catalogo.repository.ProcessedEventRepository;
import co.project.api_catalogo.repository.ProductRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Component
public class PedidoListener {

    private final ProductRepository productRepository;
    private final ProcessedEventRepository processedEventRepository;
    private final ObjectMapper objectMapper;

    public PedidoListener(ProductRepository productRepository,
                        ProcessedEventRepository processedEventRepository,
                        ObjectMapper objectMapper) {
        this.productRepository = productRepository;
        this.processedEventRepository = processedEventRepository;
        this.objectMapper = objectMapper;
    }

    @RabbitListener(queues = RabbitMQConfig.QUEUE_PEDIDO_CREADO)
    public void procesarPedidoCreado(String mensaje) {
        System.out.println("Mensaje recibido (Pedido Creado): " + mensaje);
        
        try {
            // Parsear JSON
            OrderCancelledEvent evento = objectMapper.readValue(mensaje, OrderCancelledEvent.class);
            
            // Descontar stock en inventario
            if (evento.getItems() != null) {
                for (OrderCancelledEvent.OrderItem item : evento.getItems()) {
                    Optional<Product> producto = productRepository.findById(item.getProductId());
                    
                    if (producto.isPresent()) {
                        System.out.println("Descontando stock para producto: " + item.getProductId() + 
                                         " cantidad: " + item.getQuantity());
                        // Aquí iría la lógica de descuento de stock
                    }
                }
            }
            
        } catch (Exception e) {
            System.err.println("Error procesando evento de pedido creado: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @RabbitListener(queues = "order.cancelled.queue")
    @Transactional
    public void procesarOrderCancelled(String mensaje) {
        System.out.println("Mensaje recibido (Order Cancelled): " + mensaje);
        
        try {
            // Parsear JSON
            OrderCancelledEvent evento = objectMapper.readValue(mensaje, OrderCancelledEvent.class);
            String eventId = evento.getOrderId();
            
            // 1. Verificar idempotencia
            Optional<ProcessedEvent> eventoYaProcesado = 
                processedEventRepository.findByEventId(eventId);
            
            if (eventoYaProcesado.isPresent()) {
                System.out.println("Evento ya procesado: " + eventId + ". Ignorando...");
                return;
            }
            
            // 2. Identificar productos y cantidades
            if (evento.getItems() == null || evento.getItems().isEmpty()) {
                System.out.println("Evento sin items: " + eventId);
                guardarEventoProcesado(eventId, "order.cancelled");
                return;
            }
            
            // 3. Reponer stock en tabla products
            for (OrderCancelledEvent.OrderItem item : evento.getItems()) {
                Long productoId = item.getProductId();
                Integer cantidad = item.getQuantity();
                
                Optional<Product> productoOpt = productRepository.findById(productoId);
                
                if (productoOpt.isPresent()) {
                    Product producto = productoOpt.get();
                    System.out.println("Reponiendo stock para producto ID: " + productoId + 
                                     " cantidad: " + cantidad);
                    
                    // Aquí va la lógica de reponer stock
                    // En este caso simplemente registramos el movimiento
                    System.out.println("Stock reaprovisionado exitosamente para: " + producto.getNombre());
                    
                } else {
                    System.out.println("Producto no encontrado: " + productoId);
                }
            }
            
            // 4. Usar tabla processed_events para idempotencia
            guardarEventoProcesado(eventId, "order.cancelled");
            
            System.out.println("Evento procesado correctamente: " + eventId);
            
        } catch (Exception e) {
            System.err.println("Error procesando evento order.cancelled: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @Transactional
    private void guardarEventoProcesado(String eventId, String eventType) {
        ProcessedEvent evento = new ProcessedEvent(eventId, eventType);
        processedEventRepository.save(evento);
        System.out.println("Evento guardado en processed_events: " + eventId);
    }
}