package com.blac.lipas.form;

import org.apache.struts.action.ActionForm;

public class CustomerForm extends ActionForm {
    private static final long serialVersionUID = 1L;
    private long customerId;
    private String customerNo;
    private String fullName;
    private String dateOfBirth;
    private String gender;
    private String maritalStatus;
    private String occupation;
    private String employerName;
    private String annualIncome;
    private String phonePrimary;
    private String email;
    private String idDocType;
    private String idDocRef;
    private String status;
    private boolean confirmDuplicate;
    private String changeReason;

    // Address fields
    private String addressType = "RESIDENTIAL";
    private String line1;
    private String line2;
    private String city;
    private String state;
    private String pinCode;

    // Search pagination
    private int page = 1;
    private String actionMode;

    public long getCustomerId() { return customerId; }
    public void setCustomerId(long customerId) { this.customerId = customerId; }
    public String getCustomerNo() { return customerNo; }
    public void setCustomerNo(String customerNo) { this.customerNo = customerNo; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getDateOfBirth() { return dateOfBirth; }
    public void setDateOfBirth(String dateOfBirth) { this.dateOfBirth = dateOfBirth; }
    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }
    public String getMaritalStatus() { return maritalStatus; }
    public void setMaritalStatus(String maritalStatus) { this.maritalStatus = maritalStatus; }
    public String getOccupation() { return occupation; }
    public void setOccupation(String occupation) { this.occupation = occupation; }
    public String getEmployerName() { return employerName; }
    public void setEmployerName(String employerName) { this.employerName = employerName; }
    public String getAnnualIncome() { return annualIncome; }
    public void setAnnualIncome(String annualIncome) { this.annualIncome = annualIncome; }
    public String getPhonePrimary() { return phonePrimary; }
    public void setPhonePrimary(String phonePrimary) { this.phonePrimary = phonePrimary; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getIdDocType() { return idDocType; }
    public void setIdDocType(String idDocType) { this.idDocType = idDocType; }
    public String getIdDocRef() { return idDocRef; }
    public void setIdDocRef(String idDocRef) { this.idDocRef = idDocRef; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public boolean isConfirmDuplicate() { return confirmDuplicate; }
    public void setConfirmDuplicate(boolean confirmDuplicate) { this.confirmDuplicate = confirmDuplicate; }
    public String getChangeReason() { return changeReason; }
    public void setChangeReason(String changeReason) { this.changeReason = changeReason; }
    public String getAddressType() { return addressType; }
    public void setAddressType(String addressType) { this.addressType = addressType; }
    public String getLine1() { return line1; }
    public void setLine1(String line1) { this.line1 = line1; }
    public String getLine2() { return line2; }
    public void setLine2(String line2) { this.line2 = line2; }
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
    public String getState() { return state; }
    public void setState(String state) { this.state = state; }
    public String getPinCode() { return pinCode; }
    public void setPinCode(String pinCode) { this.pinCode = pinCode; }
    public int getPage() { return page; }
    public void setPage(int page) { this.page = page; }
    public String getActionMode() { return actionMode; }
    public void setActionMode(String actionMode) { this.actionMode = actionMode; }
}
