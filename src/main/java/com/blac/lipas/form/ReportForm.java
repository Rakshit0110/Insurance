package com.blac.lipas.form;

import org.apache.struts.action.ActionForm;

public class ReportForm extends ActionForm {
    private static final long serialVersionUID = 1L;
    private String fromDate;
    private String toDate;
    private long branchId;
    private long productId;
    private String statusFilter;
    private String usernameFilter;
    private String exportCsv;

    public String getFromDate() { return fromDate; }
    public void setFromDate(String fromDate) { this.fromDate = fromDate; }
    public String getToDate() { return toDate; }
    public void setToDate(String toDate) { this.toDate = toDate; }
    public long getBranchId() { return branchId; }
    public void setBranchId(long branchId) { this.branchId = branchId; }
    public long getProductId() { return productId; }
    public void setProductId(long productId) { this.productId = productId; }
    public String getStatusFilter() { return statusFilter; }
    public void setStatusFilter(String statusFilter) { this.statusFilter = statusFilter; }
    public String getUsernameFilter() { return usernameFilter; }
    public void setUsernameFilter(String usernameFilter) { this.usernameFilter = usernameFilter; }
    public String getExportCsv() { return exportCsv; }
    public void setExportCsv(String exportCsv) { this.exportCsv = exportCsv; }
}
