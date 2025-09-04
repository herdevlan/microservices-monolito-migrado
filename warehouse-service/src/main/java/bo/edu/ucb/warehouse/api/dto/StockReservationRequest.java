
package bo.edu.ucb.warehouse.api.dto;

public class StockReservationRequest {
    private Integer productId;
    private Integer quantity;
    private String reference; // e.g., saleNumber

    public Integer getProductId() { return productId; }
    public void setProductId(Integer productId) { this.productId = productId; }

    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }

    public String getReference() { return reference; }
    public void setReference(String reference) { this.reference = reference; }
}
