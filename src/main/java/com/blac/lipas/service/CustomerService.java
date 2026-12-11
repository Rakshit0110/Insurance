package com.blac.lipas.service;

import com.blac.lipas.dao.CustomerDAO;
import com.blac.lipas.exception.BusinessRuleException;
import com.blac.lipas.model.Customer;
import com.blac.lipas.model.CustomerAddress;
import com.blac.lipas.security.RoleCode;
import com.blac.lipas.security.UserSession;
import com.blac.lipas.util.PaginatedResult;
import com.blac.lipas.validation.ValidationUtil;
import java.time.LocalDate;
import java.util.List;

public class CustomerService {
    private final CustomerDAO customerDao = new CustomerDAO();

    public PaginatedResult<Customer> searchCustomers(String customerNo, String fullName, String phone, int page, int pageSize) {
        return customerDao.search(customerNo, fullName, phone, page, pageSize);
    }

    public Customer getCustomer(long customerId) {
        Customer c = customerDao.findById(customerId);
        if (c == null) {
            throw new BusinessRuleException("Customer record not found.");
        }
        return c;
    }

    public List<CustomerAddress> getAddresses(long customerId) {
        return customerDao.listAddresses(customerId);
    }

    public List<Customer> checkPotentialDuplicates(String fullName, LocalDate dob, String phone) {
        if (ValidationUtil.isBlank(fullName) || dob == null || ValidationUtil.isBlank(phone)) {
            return java.util.Collections.emptyList();
        }
        return customerDao.findPotentialDuplicates(fullName, dob, phone);
    }

    public Customer registerCustomer(Customer customer, CustomerAddress address, boolean confirmDuplicate, UserSession user) {
        validateCustomerFields(customer, user.getBusinessDate());
        validateAddress(address);

        List<Customer> potentialDuplicates = customerDao.findPotentialDuplicates(
                customer.getFullName(), customer.getDateOfBirth(), customer.getPhonePrimary());
        if (!potentialDuplicates.isEmpty() && !confirmDuplicate) {
            throw new BusinessRuleException("DUPLICATE_DETECTED",
                    "Potential duplicate customer found matching Name/DOB/Phone ("
                    + potentialDuplicates.get(0).getCustomerNo() + " - " + potentialDuplicates.get(0).getFullName()
                    + "). Review existing record or authorize duplicate override.");
        }
        if (!potentialDuplicates.isEmpty() && confirmDuplicate) {
            if (!user.hasAnyRole(RoleCode.BRANCH_CLERK, RoleCode.BRANCH_MANAGER, RoleCode.SERVICING_OFFICER, RoleCode.SYS_ADMIN)) {
                throw new BusinessRuleException("Only authorized branch staff may confirm registration of a flagged potential duplicate.");
            }
        }

        customer.setBranchId(user.getBranchId());
        return customerDao.createCustomer(customer, address, !potentialDuplicates.isEmpty(), user.getUsername());
    }

    public void updateCustomer(Customer updated, String changeReason, UserSession user) {
        Customer existing = getCustomer(updated.getCustomerId());
        validateCustomerFields(updated, user.getBusinessDate());
        if (ValidationUtil.isBlank(changeReason)) {
            throw new BusinessRuleException("Change reason is mandatory for updating customer details.");
        }
        customerDao.updateCustomer(existing, updated, changeReason.trim(), user.getUsername(), user.getBranchId());
    }

    public void saveAddress(long customerId, CustomerAddress address, String reason, UserSession user) {
        Customer existing = getCustomer(customerId);
        validateAddress(address);
        customerDao.saveAddress(customerId, existing.getCustomerNo(), address, reason, user.getUsername(), user.getBranchId());
    }

    private void validateCustomerFields(Customer c, LocalDate businessDate) {
        if (ValidationUtil.isBlank(c.getFullName())) {
            throw new BusinessRuleException("Full Name is required.");
        }
        if (c.getDateOfBirth() == null) {
            throw new BusinessRuleException("Date of Birth is required.");
        }
        LocalDate refDate = businessDate != null ? businessDate : LocalDate.now();
        if (c.getDateOfBirth().isAfter(refDate)) {
            throw new BusinessRuleException("Date of Birth cannot be in the future.");
        }
        if (ValidationUtil.isBlank(c.getGender()) || ValidationUtil.isBlank(c.getMaritalStatus())) {
            throw new BusinessRuleException("Gender and Marital Status are required.");
        }
        if (ValidationUtil.isBlank(c.getOccupation())) {
            throw new BusinessRuleException("Occupation is required.");
        }
        if (!ValidationUtil.isValidPhone(c.getPhonePrimary())) {
            throw new BusinessRuleException("A valid primary phone number (7-20 digits) is required.");
        }
        if (!ValidationUtil.isValidEmail(c.getEmail())) {
            throw new BusinessRuleException("Email address format is invalid.");
        }
        if (ValidationUtil.isBlank(c.getIdDocType()) || ValidationUtil.isBlank(c.getIdDocRef())) {
            throw new BusinessRuleException("Identity document type and synthetic reference are required.");
        }
    }

    private void validateAddress(CustomerAddress a) {
        if (a == null || ValidationUtil.isBlank(a.getLine1()) || ValidationUtil.isBlank(a.getCity())
                || ValidationUtil.isBlank(a.getState()) || ValidationUtil.isBlank(a.getPinCode())) {
            throw new BusinessRuleException("Address Line 1, City, State, and PIN Code are required.");
        }
    }
}
