package co.project.api_catalogo.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

public class OrderCancelledEvent {

    @JsonProperty("order_id")
    private String orderId;

    @JsonProperty("items")
    private List<OrderItem> items;

    public OrderCancelledEvent() {}

    public OrderCancelledEvent(String orderId, List<OrderItem> items) {
        this.orderId = orderId;
        this.items = items;
    }

    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public List<OrderItem> getItems() {
        return items;
    }

    public void setItems(List<OrderItem> items) {
        this.items = items;
    }

    public static class OrderItem {
        @JsonProperty("product_id")
        private Long productId;

        @JsonProperty("quantity")
        private Integer quantity;

        public OrderItem() {}

        public OrderItem(Long productId, Integer quantity) {
            this.productId = productId;
            this.quantity = quantity;
        }

        public Long getProductId() {
            return productId;
        }

        public void setProductId(Long productId) {
            this.productId = productId;
        }

        public Integer getQuantity() {
            return quantity;
        }

        public void setQuantity(Integer quantity) {
            this.quantity = quantity;
        }
    }
}
