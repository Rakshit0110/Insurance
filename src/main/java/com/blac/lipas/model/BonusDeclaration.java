package com.blac.lipas.model;

import com.blac.lipas.util.DateUtil;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;

public class BonusDeclaration implements Serializable {
    private static final long serialVersionUID = 1L;
    private long declarationId;
    private String declarationRef;
    private long productId;
    private String productCode;
    private String productName;
    private String financialYear;
    private long bonusRateId;
    private BigDecimal ratePerThousand;
    private LocalDate declarationDate;
    private String status;
    private String declaredBy;

    public String getFormattedDeclarationDate() { return DateUtil.formatDisplay(declarationDate); }
    public long getDeclarationId() { return declarationId; }
    public void setDeclarationId(long declarationId) { this.declarationId = declarationId; }
    public String getDeclarationRef() { return declarationRef; }
    public void setDeclarationRef(String declarationRef) { this.declarationRef = declarationRef; }
    public long getProductId() { return productId; }
    public void setProductId(long productId) { this.productId = productId; }
    public String getProductCode() { return productCode; }
    public void setProductCode(String productCode) { this.productCode = productCode; }
    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }
    public String getFinancialYear() { return financialYear; }
    public void setFinancialYear(String financialYear) { this.financialYear = financialYear; }
    public long getBonusRateId() { return bonusRateId; }
    public void setBonusRateId(long bonusRateId) { this.bonusRateId = bonusRateId; }
    public BigDecimal getRatePerThousand() { return ratePerThousand; }
    public void setRatePerThousand(BigDecimal ratePerThousand) { this.ratePerThousand = ratePerThousand; }
    public LocalDate getDeclarationDate() { return declarationDate; }
    public void setDeclarationDate(LocalDate declarationDate) { this.declarationDate = declarationDate; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getDeclaredBy() { return declaredBy; }
    public void setDeclaredBy(String declaredBy) { this.declaredBy = declaredBy; }
}
