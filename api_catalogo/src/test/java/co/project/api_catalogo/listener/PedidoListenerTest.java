package co.project.api_catalogo.listener;

import co.project.api_catalogo.dto.OrderCancelledEvent;
import co.project.api_catalogo.entity.ProcessedEvent;
import co.project.api_catalogo.entity.Product;
import co.project.api_catalogo.repository.ProcessedEventRepository;
import co.project.api_catalogo.repository.ProductRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

class PedidoListenerTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private ProcessedEventRepository processedEventRepository;

    @Mock
    private ObjectMapper objectMapper;

    @InjectMocks
    private PedidoListener pedidoListener;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testProcesarOrderCancelledExitoso() throws Exception {
        // Arrange
        String eventId = "order-123";
        String mensaje = "{\"order_id\":\"order-123\",\"items\":[{\"product_id\":1,\"quantity\":5}]}";
        
        OrderCancelledEvent evento = new OrderCancelledEvent();
        evento.setOrderId(eventId);
        evento.setItems(Arrays.asList(
            new OrderCancelledEvent.OrderItem(1L, 5)
        ));

        Product producto = new Product();
        producto.setId(1L);
        producto.setNombre("Producto Test");
        producto.setPrecio(BigDecimal.valueOf(100));

        when(objectMapper.readValue(mensaje, OrderCancelledEvent.class)).thenReturn(evento);
        when(processedEventRepository.findByEventId(eventId)).thenReturn(Optional.empty());
        when(productRepository.findById(1L)).thenReturn(Optional.of(producto));
        when(processedEventRepository.save(any())).thenReturn(new ProcessedEvent(eventId, "order.cancelled"));

        // Act
        pedidoListener.procesarOrderCancelled(mensaje);

        // Assert
        verify(processedEventRepository, times(1)).findByEventId(eventId);
        verify(productRepository, times(1)).findById(1L);
        verify(processedEventRepository, times(1)).save(any(ProcessedEvent.class));
        
        System.out.println("✅ Test exitoso: Evento order.cancelled procesado correctamente");
    }

    @Test
    void testProcesarOrderCancelledYaProcesado() throws Exception {
        // Arrange
        String eventId = "order-123";
        String mensaje = "{\"order_id\":\"order-123\",\"items\":[{\"product_id\":1,\"quantity\":5}]}";
        
        OrderCancelledEvent evento = new OrderCancelledEvent();
        evento.setOrderId(eventId);

        ProcessedEvent eventoYaProcesado = new ProcessedEvent(eventId, "order.cancelled");

        when(objectMapper.readValue(mensaje, OrderCancelledEvent.class)).thenReturn(evento);
        when(processedEventRepository.findByEventId(eventId)).thenReturn(Optional.of(eventoYaProcesado));

        // Act
        pedidoListener.procesarOrderCancelled(mensaje);

        // Assert
        verify(productRepository, never()).findById(any());
        verify(processedEventRepository, never()).save(any());
        
        System.out.println("✅ Test exitoso: Evento duplicado ignorado correctamente");
    }

    @Test
    void testProcesarOrderCancelledProductoNoEncontrado() throws Exception {
        // Arrange
        String eventId = "order-456";
        String mensaje = "{\"order_id\":\"order-456\",\"items\":[{\"product_id\":999,\"quantity\":3}]}";
        
        OrderCancelledEvent evento = new OrderCancelledEvent();
        evento.setOrderId(eventId);
        evento.setItems(Arrays.asList(
            new OrderCancelledEvent.OrderItem(999L, 3)
        ));

        when(objectMapper.readValue(mensaje, OrderCancelledEvent.class)).thenReturn(evento);
        when(processedEventRepository.findByEventId(eventId)).thenReturn(Optional.empty());
        when(productRepository.findById(999L)).thenReturn(Optional.empty());

        // Act
        pedidoListener.procesarOrderCancelled(mensaje);

        // Assert
        verify(productRepository, times(1)).findById(999L);
        
        System.out.println("✅ Test exitoso: Producto no encontrado manejado correctamente");
    }
}
