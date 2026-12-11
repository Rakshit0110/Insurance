package com.blac.lipas.model;

import com.blac.lipas.util.DateUtil;
import java.io.Serializable;
import java.time.LocalDate;

public class BusinessParameter implements Serializable {
    private static final long serialVersionUID = 1L;
    private long paramId;
    private String paramKey;
    private String paramValue;
    private String description;
    private LocalDate effectiveFrom;
    private String updatedBy;

    public String getFormattedEffectiveFrom() { return DateUtil.formatDisplay(effectiveFrom); }
    public long getParamId() { return paramId; }
    public void setParamId(long paramId) { this.paramId = paramId; }
    public String getParamKey() { return paramKey; }
    public void setParamKey(String paramKey) { this.paramKey = paramKey; }
    public String getParamValue() { return paramValue; }
    public void setParamValue(String paramValue) { this.paramValue = paramValue; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public LocalDate getEffectiveFrom() { return effectiveFrom; }
    public void setEffectiveFrom(LocalDate effectiveFrom) { this.effectiveFrom = effectiveFrom; }
    public String getUpdatedBy() { return updatedBy; }
    public void setUpdatedBy(String updatedBy) { this.updatedBy = updatedBy; }
}
