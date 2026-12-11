package com.blac.lipas.model;

import com.blac.lipas.util.DateUtil;
import java.io.Serializable;
import java.time.LocalDate;

public class ProductRule implements Serializable {
    private static final long serialVersionUID = 1L;
    private long ruleId;
    private long productId;
    private String ruleCode;
    private String ruleValue;
    private String description;
    private LocalDate effectiveFrom;
    private boolean active;

    public String getFormattedEffectiveFrom() { return DateUtil.formatDisplay(effectiveFrom); }
    public long getRuleId() { return ruleId; }
    public void setRuleId(long ruleId) { this.ruleId = ruleId; }
    public long getProductId() { return productId; }
    public void setProductId(long productId) { this.productId = productId; }
    public String getRuleCode() { return ruleCode; }
    public void setRuleCode(String ruleCode) { this.ruleCode = ruleCode; }
    public String getRuleValue() { return ruleValue; }
    public void setRuleValue(String ruleValue) { this.ruleValue = ruleValue; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public LocalDate getEffectiveFrom() { return effectiveFrom; }
    public void setEffectiveFrom(LocalDate effectiveFrom) { this.effectiveFrom = effectiveFrom; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}
