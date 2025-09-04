
package bo.edu.ucb.sales.service;

import bo.edu.ucb.sales.api.dto.CreateOrderRequest;
import bo.edu.ucb.sales.client.AccountingClient;
import bo.edu.ucb.sales.client.WarehouseClient;
import bo.edu.ucb.sales.entity.Order;
import bo.edu.ucb.sales.entity.OrderStatus;
import bo.edu.ucb.sales.repository.OrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

@Service
public class OrderSagaService {

    private final OrderRepository repo;
    private final WarehouseClient warehouse;
    private final AccountingClient accounting;

    public OrderSagaService(OrderRepository repo, WarehouseClient warehouse, AccountingClient accounting) {
        this.repo = repo;
        this.warehouse = warehouse;
        this.accounting = accounting;
    }

    @Transactional
    public Order createOrder(CreateOrderRequest req, boolean forceAccountingError) {
        // 1) Crear Order en estado PENDING
        Order o = new Order();
        o.setSaleNumber("S-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        o.setProductId(req.getProductId());
        o.setQuantity(req.getQuantity());
        o.setUnitPrice(req.getUnitPrice());
        o.setTotalAmount(req.getUnitPrice().multiply(new BigDecimal(req.getQuantity())));
        o.setCustomerName(req.getCustomerName());
        o.setStatus(OrderStatus.PENDING);
        repo.save(o);

        // 2) Reservar stock en Warehouse
        WarehouseClient.WarehouseReservation r = new WarehouseClient.WarehouseReservation();
        r.productId = req.getProductId();
        r.quantity = req.getQuantity();
        r.reference = o.getSaleNumber();
        try {
            warehouse.reserve(r);
        } catch (Exception ex) {
            o.setStatus(OrderStatus.CANCELLED);
            repo.save(o);
            throw new RuntimeException("Warehouse reservation failed: " + ex.getMessage());
        }

        // 3) Registrar asiento en Accounting
        AccountingClient.JournalReq j = new AccountingClient.JournalReq();
        j.saleNumber = o.getSaleNumber();
        j.amount = o.getTotalAmount();
        j.forceError = forceAccountingError;
        try {
            accounting.create(j);
        } catch (Exception ex) {
            // 3.1) Compensaciones
            try { accounting.compensate(o.getSaleNumber()); } catch (Exception ignore) {}
            try { warehouse.cancel(r); } catch (Exception ignore) {}
            o.setStatus(OrderStatus.CANCELLED);
            repo.save(o);
            throw new RuntimeException("Accounting failed (compensation applied): " + ex.getMessage());
        }

        // 4) Confirmar
        o.setStatus(OrderStatus.COMPLETED);
        repo.save(o);
        return o;
    }

    public Order findBySaleNumber(String saleNumber) {
        Optional<Order> op = repo.findBySaleNumber(saleNumber);
        return op.orElse(null);
    }
}
