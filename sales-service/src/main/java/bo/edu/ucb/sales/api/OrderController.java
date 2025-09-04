
package bo.edu.ucb.sales.api;

import bo.edu.ucb.sales.api.dto.CreateOrderRequest;
import bo.edu.ucb.sales.entity.Order;
import bo.edu.ucb.sales.service.OrderSagaService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderSagaService saga;

    public OrderController(OrderSagaService saga) {
        this.saga = saga;
    }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody CreateOrderRequest req,
                                    @RequestParam(name="forceAccountingError", defaultValue = "false") boolean forceAccError) {
        try {
            Order order = saga.createOrder(req, forceAccError);
            return ResponseEntity.ok(order);
        } catch (RuntimeException ex) {
            return ResponseEntity.status(500).body(ex.getMessage());
        }
    }

    @GetMapping("/{saleNumber}")
    public ResponseEntity<?> get(@PathVariable String saleNumber) {
        Order o = saga.findBySaleNumber(saleNumber);
        if (o == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(o);
    }
}
