package com.blac.lipas.model;

import com.blac.lipas.util.DateUtil;
import com.blac.lipas.util.MoneyUtil;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;

public class PremiumSchedule implements Serializable {
    private static final long serialVersionUID = 1L;
    private long scheduleId;
    private long policyId;
    private int installmentNo;
    private LocalDate dueDate;
    private BigDecimal basePremium;
    private BigDecimal loadingAmount;
    private BigDecimal taxAmount;
    private BigDecimal totalDue;
    private BigDecimal amountPaid;
    private BigDecimal balanceDue;
    private String status;
    private LocalDate paidDate;

    public String getFormattedDueDate() { return DateUtil.formatDisplay(dueDate); }
    public String getFormattedPaidDate() { return DateUtil.formatDisplay(paidDate); }
    public String getFormattedTotalDue() { return MoneyUtil.formatInr(totalDue); }
    public String getFormattedAmountPaid() { return MoneyUtil.formatInr(amountPaid); }
    public String getFormattedBalanceDue() { return MoneyUtil.formatInr(balanceDue); }

    public long getScheduleId() { return scheduleId; }
    public void setScheduleId(long scheduleId) { this.scheduleId = scheduleId; }
    public long getPolicyId() { return policyId; }
    public void setPolicyId(long policyId) { this.policyId = policyId; }
    public int getInstallmentNo() { return installmentNo; }
    public void setInstallmentNo(int installmentNo) { this.installmentNo = installmentNo; }
    public LocalDate getDueDate() { return dueDate; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }
    public BigDecimal getBasePremium() { return basePremium; }
    public void setBasePremium(BigDecimal basePremium) { this.basePremium = basePremium; }
    public BigDecimal getLoadingAmount() { return loadingAmount; }
    public void setLoadingAmount(BigDecimal loadingAmount) { this.loadingAmount = loadingAmount; }
    public BigDecimal getTaxAmount() { return taxAmount; }
    public void setTaxAmount(BigDecimal taxAmount) { this.taxAmount = taxAmount; }
    public BigDecimal getTotalDue() { return totalDue; }
    public void setTotalDue(BigDecimal totalDue) { this.totalDue = totalDue; }
    public BigDecimal getAmountPaid() { return amountPaid; }
    public void setAmountPaid(BigDecimal amountPaid) { this.amountPaid = amountPaid; }
    public BigDecimal getBalanceDue() { return balanceDue; }
    public void setBalanceDue(BigDecimal balanceDue) { this.balanceDue = balanceDue; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public LocalDate getPaidDate() { return paidDate; }
    public void setPaidDate(LocalDate paidDate) { this.paidDate = paidDate; }
}
