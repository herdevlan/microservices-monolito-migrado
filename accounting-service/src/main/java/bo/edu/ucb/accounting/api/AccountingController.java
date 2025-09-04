package bo.edu.ucb.accounting.api;

import bo.edu.ucb.accounting.api.dto.JournalRequest;
import bo.edu.ucb.accounting.entity.Journal;
import bo.edu.ucb.accounting.repository.JournalRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

@RestController
@RequestMapping("/api")
public class AccountingController {

    private final JournalRepository repo;

    public AccountingController(JournalRepository repo) {
        this.repo = repo;
    }

    @GetMapping("/journals/{saleNumber}")
    public List<Journal> bySale(@PathVariable String saleNumber) {
        return repo.findBySourceDocument(saleNumber);
    }

    @PostMapping("/journals")
    @Transactional
    public ResponseEntity<?> create(@RequestBody JournalRequest req) {
        if (req.isForceError()) {
            return ResponseEntity.status(500).body("forced accounting error");
        }
        String base = req.getSaleNumber() == null ? UUID.randomUUID().toString() : req.getSaleNumber();
        // asiento doble: Debe/Caja, Haber/Ventas
        Journal debit = new Journal();
        debit.setJournalEntryNumber("JE-" + base + "-D");
        debit.setEntryDate(LocalDate.now());
        debit.setAccountCode("1010");
        debit.setDescription("Cobro por venta " + base);
        debit.setDebit(req.getAmount());
        debit.setCredit(BigDecimal.ZERO);
        debit.setSourceDocument(base);
        debit.setCreatedBy("system");
        repo.save(debit);

        Journal credit = new Journal();
        credit.setJournalEntryNumber("JE-" + base + "-C");
        credit.setEntryDate(LocalDate.now());
        credit.setAccountCode("4010");
        credit.setDescription("Ingreso por venta " + base);
        credit.setDebit(BigDecimal.ZERO);
        credit.setCredit(req.getAmount());
        credit.setSourceDocument(base);
        credit.setCreatedBy("system");
        repo.save(credit);

        Map<String, Object> response = new HashMap<>();
        response.put("status", "OK");
        response.put("saleNumber", base);

        return ResponseEntity.ok(response);
    }

    @PostMapping("/journals/compensate/{saleNumber}")
    @Transactional
    public ResponseEntity<?> compensate(@PathVariable String saleNumber) {
        repo.deleteBySourceDocument(saleNumber);

        Map<String, Object> response = new HashMap<>();
        response.put("status", "COMPENSATED");

        return ResponseEntity.ok(response);
    }
}
