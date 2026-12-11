package com.blac.lipas.form;

import org.apache.struts.action.ActionForm;

public class AdminForm extends ActionForm {
    private static final long serialVersionUID = 1L;
    // User
    private String username;
    private String fullName;
    private String employeeCode;
    private long branchId = 1L;
    private long roleId = 1L;
    private String initialPassword;

    // Branch
    private String branchCode;
    private String branchName;
    private String regionName;
    private String city;
    private String state;
    private String addressLine;
    private String phone;

    // Product / Rate
    private long productId = 1L;
    private String productCode;
    private String productName;
    private String planType = "PARTICIPATING_ENDOWMENT";
    private String minEntryAge = "18";
    private String maxEntryAge = "55";
    private String minTermYears = "10";
    private String maxTermYears = "30";
    private String minSumAssured = "50000";
    private String maxSumAssured = "5000000";
    private boolean partialPaymentAllowed;
    private String taxLevyPct = "0";
    private String effectiveFrom;

    private String minAge = "18";
    private String maxAge = "55";
    private String minTerm = "10";
    private String maxTerm = "30";
    private String minSa = "50000";
    private String maxSa = "5000000";
    private String ratePerThousand = "50.0000";
    private String halfYearlyFactor = "0.5100";
    private String quarterlyFactor = "0.2600";
    private String monthlyFactor = "0.0875";
    private String rateVersion = "TARIFF-2005-V1";

    // Business Parameter
    private String paramKey;
    private String paramValue;

    // Audit / Batch
    private String eventType;
    private String businessRef;
    private int page = 1;
    private String jobName;
    private String batchDate;

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getEmployeeCode() { return employeeCode; }
    public void setEmployeeCode(String employeeCode) { this.employeeCode = employeeCode; }
    public long getBranchId() { return branchId; }
    public void setBranchId(long branchId) { this.branchId = branchId; }
    public long getRoleId() { return roleId; }
    public void setRoleId(long roleId) { this.roleId = roleId; }
    public String getInitialPassword() { return initialPassword; }
    public void setInitialPassword(String initialPassword) { this.initialPassword = initialPassword; }
    public String getBranchCode() { return branchCode; }
    public void setBranchCode(String branchCode) { this.branchCode = branchCode; }
    public String getBranchName() { return branchName; }
    public void setBranchName(String branchName) { this.branchName = branchName; }
    public String getRegionName() { return regionName; }
    public void setRegionName(String regionName) { this.regionName = regionName; }
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
    public String getState() { return state; }
    public void setState(String state) { this.state = state; }
    public String getAddressLine() { return addressLine; }
    public void setAddressLine(String addressLine) { this.addressLine = addressLine; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public long getProductId() { return productId; }
    public void setProductId(long productId) { this.productId = productId; }
    public String getProductCode() { return productCode; }
    public void setProductCode(String productCode) { this.productCode = productCode; }
    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }
    public String getPlanType() { return planType; }
    public void setPlanType(String planType) { this.planType = planType; }
    public String getMinEntryAge() { return minEntryAge; }
    public void setMinEntryAge(String minEntryAge) { this.minEntryAge = minEntryAge; }
    public String getMaxEntryAge() { return maxEntryAge; }
    public void setMaxEntryAge(String maxEntryAge) { this.maxEntryAge = maxEntryAge; }
    public String getMinTermYears() { return minTermYears; }
    public void setMinTermYears(String minTermYears) { this.minTermYears = minTermYears; }
    public String getMaxTermYears() { return maxTermYears; }
    public void setMaxTermYears(String maxTermYears) { this.maxTermYears = maxTermYears; }
    public String getMinSumAssured() { return minSumAssured; }
    public void setMinSumAssured(String minSumAssured) { this.minSumAssured = minSumAssured; }
    public String getMaxSumAssured() { return maxSumAssured; }
    public void setMaxSumAssured(String maxSumAssured) { this.maxSumAssured = maxSumAssured; }
    public boolean isPartialPaymentAllowed() { return partialPaymentAllowed; }
    public void setPartialPaymentAllowed(boolean partialPaymentAllowed) { this.partialPaymentAllowed = partialPaymentAllowed; }
    public String getTaxLevyPct() { return taxLevyPct; }
    public void setTaxLevyPct(String taxLevyPct) { this.taxLevyPct = taxLevyPct; }
    public String getEffectiveFrom() { return effectiveFrom; }
    public void setEffectiveFrom(String effectiveFrom) { this.effectiveFrom = effectiveFrom; }
    public String getMinAge() { return minAge; }
    public void setMinAge(String minAge) { this.minAge = minAge; }
    public String getMaxAge() { return maxAge; }
    public void setMaxAge(String maxAge) { this.maxAge = maxAge; }
    public String getMinTerm() { return minTerm; }
    public void setMinTerm(String minTerm) { this.minTerm = minTerm; }
    public String getMaxTerm() { return maxTerm; }
    public void setMaxTerm(String maxTerm) { this.maxTerm = maxTerm; }
    public String getMinSa() { return minSa; }
    public void setMinSa(String minSa) { this.minSa = minSa; }
    public String getMaxSa() { return maxSa; }
    public void setMaxSa(String maxSa) { this.maxSa = maxSa; }
    public String getRatePerThousand() { return ratePerThousand; }
    public void setRatePerThousand(String ratePerThousand) { this.ratePerThousand = ratePerThousand; }
    public String getHalfYearlyFactor() { return halfYearlyFactor; }
    public void setHalfYearlyFactor(String halfYearlyFactor) { this.halfYearlyFactor = halfYearlyFactor; }
    public String getQuarterlyFactor() { return quarterlyFactor; }
    public void setQuarterlyFactor(String quarterlyFactor) { this.quarterlyFactor = quarterlyFactor; }
    public String getMonthlyFactor() { return monthlyFactor; }
    public void setMonthlyFactor(String monthlyFactor) { this.monthlyFactor = monthlyFactor; }
    public String getRateVersion() { return rateVersion; }
    public void setRateVersion(String rateVersion) { this.rateVersion = rateVersion; }
    public String getParamKey() { return paramKey; }
    public void setParamKey(String paramKey) { this.paramKey = paramKey; }
    public String getParamValue() { return paramValue; }
    public void setParamValue(String paramValue) { this.paramValue = paramValue; }
    public String getEventType() { return eventType; }
    public void setEventType(String eventType) { this.eventType = eventType; }
    public String getBusinessRef() { return businessRef; }
    public void setBusinessRef(String businessRef) { this.businessRef = businessRef; }
    public int getPage() { return page; }
    public void setPage(int page) { this.page = page; }
    public String getJobName() { return jobName; }
    public void setJobName(String jobName) { this.jobName = jobName; }
    public String getBatchDate() { return batchDate; }
    public void setBatchDate(String batchDate) { this.batchDate = batchDate; }
}
