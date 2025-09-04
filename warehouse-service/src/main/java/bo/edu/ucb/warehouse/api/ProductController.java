package bo.edu.ucb.warehouse.api;

import bo.edu.ucb.warehouse.api.dto.StockReservationRequest;
import bo.edu.ucb.warehouse.entity.Product;
import bo.edu.ucb.warehouse.repository.ProductRepository;
import jakarta.transaction.Transactional;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api")
public class ProductController {

    private final ProductRepository repo;

    public ProductController(ProductRepository repo) {
        this.repo = repo;
    }

    @GetMapping("/products")
    public List<Product> all() {
        return repo.findAll();
    }

    @GetMapping("/products/{id}")
    public ResponseEntity<Product> byId(@PathVariable Integer id) {
        return repo.findById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/reservations")
    @Transactional
    public ResponseEntity<?> reserve(@RequestBody StockReservationRequest req) {
        Optional<Product> opt = repo.findById(req.getProductId());
        if (opt.isEmpty()) return ResponseEntity.notFound().build();
        Product p = opt.get();

        if (req.getQuantity() == null || req.getQuantity() <= 0)
            return ResponseEntity.badRequest().body("quantity>0");

        if (p.getStockQuantity() < req.getQuantity()) {
            return ResponseEntity.status(409).body("insufficient stock");
        }

        p.setStockQuantity(p.getStockQuantity() - req.getQuantity());
        repo.save(p);

        Map<String, String> response = new HashMap<>();
        response.put("status", "RESERVED");
        response.put("reference", req.getReference() == null ? "" : req.getReference());

        return ResponseEntity.ok(response);
    }

    @PostMapping("/reservations/cancel")
    @Transactional
    public ResponseEntity<?> cancel(@RequestBody StockReservationRequest req) {
        Optional<Product> opt = repo.findById(req.getProductId());
        if (opt.isEmpty()) return ResponseEntity.notFound().build();

        if (req.getQuantity() == null || req.getQuantity() <= 0)
            return ResponseEntity.badRequest().body("quantity>0");

        Product p = opt.get();
        p.setStockQuantity(p.getStockQuantity() + req.getQuantity());
        repo.save(p);

        Map<String, String> response = new HashMap<>();
        response.put("status", "CANCELLED");

        return ResponseEntity.ok(response);
    }
}
