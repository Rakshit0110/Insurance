package com.blac.lipas.model;

import com.blac.lipas.util.DateUtil;
import com.blac.lipas.util.MoneyUtil;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;

public class SurrenderCalculation implements Serializable {
    private static final long serialVersionUID = 1L;
    private long surrenderCalcId;
    private long surrenderId;
    private long policyId;
    private LocalDate calcDate;
    private int elapsedYears;
    private BigDecimal eligiblePremPaid;
    private BigDecimal gsvFactor;
    private BigDecimal guaranteedSurrVal;
    private BigDecimal vestedBonus;
    private BigDecimal bsvFactor;
    private BigDecimal bonusSurrVal;
    private BigDecimal deductions;
    private BigDecimal netSurrenderValue;
    private String formulaVersion;
    private String calculatedBy;

    public String getFormattedCalcDate() { return DateUtil.formatDisplay(calcDate); }
    public String getFormattedEligiblePremPaid() { return MoneyUtil.formatInr(eligiblePremPaid); }
    public String getFormattedGuaranteedSurrVal() { return MoneyUtil.formatInr(guaranteedSurrVal); }
    public String getFormattedVestedBonus() { return MoneyUtil.formatInr(vestedBonus); }
    public String getFormattedBonusSurrVal() { return MoneyUtil.formatInr(bonusSurrVal); }
    public String getFormattedDeductions() { return MoneyUtil.formatInr(deductions); }
    public String getFormattedNetSurrenderValue() { return MoneyUtil.formatInr(netSurrenderValue); }

    public long getSurrenderCalcId() { return surrenderCalcId; }
    public void setSurrenderCalcId(long surrenderCalcId) { this.surrenderCalcId = surrenderCalcId; }
    public long getSurrenderId() { return surrenderId; }
    public void setSurrenderId(long surrenderId) { this.surrenderId = surrenderId; }
    public long getPolicyId() { return policyId; }
    public void setPolicyId(long policyId) { this.policyId = policyId; }
    public LocalDate getCalcDate() { return calcDate; }
    public void setCalcDate(LocalDate calcDate) { this.calcDate = calcDate; }
    public int getElapsedYears() { return elapsedYears; }
    public void setElapsedYears(int elapsedYears) { this.elapsedYears = elapsedYears; }
    public BigDecimal getEligiblePremPaid() { return eligiblePremPaid; }
    public void setEligiblePremPaid(BigDecimal eligiblePremPaid) { this.eligiblePremPaid = eligiblePremPaid; }
    public BigDecimal getGsvFactor() { return gsvFactor; }
    public void setGsvFactor(BigDecimal gsvFactor) { this.gsvFactor = gsvFactor; }
    public BigDecimal getGuaranteedSurrVal() { return guaranteedSurrVal; }
    public void setGuaranteedSurrVal(BigDecimal guaranteedSurrVal) { this.guaranteedSurrVal = guaranteedSurrVal; }
    public BigDecimal getVestedBonus() { return vestedBonus; }
    public void setVestedBonus(BigDecimal vestedBonus) { this.vestedBonus = vestedBonus; }
    public BigDecimal getBsvFactor() { return bsvFactor; }
    public void setBsvFactor(BigDecimal bsvFactor) { this.bsvFactor = bsvFactor; }
    public BigDecimal getBonusSurrVal() { return bonusSurrVal; }
    public void setBonusSurrVal(BigDecimal bonusSurrVal) { this.bonusSurrVal = bonusSurrVal; }
    public BigDecimal getDeductions() { return deductions; }
    public void setDeductions(BigDecimal deductions) { this.deductions = deductions; }
    public BigDecimal getNetSurrenderValue() { return netSurrenderValue; }
    public void setNetSurrenderValue(BigDecimal netSurrenderValue) { this.netSurrenderValue = netSurrenderValue; }
    public String getFormulaVersion() { return formulaVersion; }
    public void setFormulaVersion(String formulaVersion) { this.formulaVersion = formulaVersion; }
    public String getCalculatedBy() { return calculatedBy; }
    public void setCalculatedBy(String calculatedBy) { this.calculatedBy = calculatedBy; }
}
