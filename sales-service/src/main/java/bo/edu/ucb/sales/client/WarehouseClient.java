
package bo.edu.ucb.sales.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "warehouse-service", path = "/api")
public interface WarehouseClient {

    @PostMapping("/reservations")
    Object reserve(@RequestBody WarehouseReservation req);

    @PostMapping("/reservations/cancel")
    Object cancel(@RequestBody WarehouseReservation req);

    class WarehouseReservation {
        public Integer productId;
        public Integer quantity;
        public String reference;
    }
}
