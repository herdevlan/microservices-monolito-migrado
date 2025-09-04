
package bo.edu.ucb.accounting.api.dto;

import java.math.BigDecimal;

public class JournalRequest {
    private String saleNumber; // referencia
    private BigDecimal amount; // total
    private boolean forceError;

    public String getSaleNumber() { return saleNumber; }
    public void setSaleNumber(String saleNumber) { this.saleNumber = saleNumber; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public boolean isForceError() { return forceError; }
    public void setForceError(boolean forceError) { this.forceError = forceError; }
}
