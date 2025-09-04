
package bo.edu.ucb.sales.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.math.BigDecimal;

@FeignClient(name = "accounting-service", path = "/api")
public interface AccountingClient {

    @PostMapping("/journals")
    Object create(@RequestBody JournalReq req);

    @PostMapping("/journals/compensate/{saleNumber}")
    Object compensate(@PathVariable("saleNumber") String saleNumber);

    class JournalReq {
        public String saleNumber;
        public BigDecimal amount;
        public boolean forceError;
    }
}
