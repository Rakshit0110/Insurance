package com.blac.lipas.action;

import com.blac.lipas.dao.PolicyDAO;
import com.blac.lipas.exception.BusinessRuleException;
import com.blac.lipas.form.CustomerForm;
import com.blac.lipas.model.Customer;
import com.blac.lipas.model.CustomerAddress;
import com.blac.lipas.security.RoleCode;
import com.blac.lipas.security.UserSession;
import com.blac.lipas.service.CustomerService;
import com.blac.lipas.util.DateUtil;
import com.blac.lipas.validation.ValidationUtil;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.apache.struts.action.ActionForm;
import org.apache.struts.action.ActionForward;
import org.apache.struts.action.ActionMapping;

public class CustomerAction extends BaseAction {
    private static final int PAGE_SIZE = 10;
    private final CustomerService customerService = new CustomerService();
    private final PolicyDAO policyDao = new PolicyDAO();

    @Override
    public ActionForward execute(ActionMapping mapping, ActionForm form,
            HttpServletRequest request, HttpServletResponse response) throws Exception {
        String op = mapping.getParameter();
        CustomerForm cf = (CustomerForm) form;

        if ("search".equals(op)) {
            authorize(request, RoleCode.BRANCH_CLERK, RoleCode.AGENT_DESK, RoleCode.UNDERWRITER,
                    RoleCode.CASHIER, RoleCode.SERVICING_OFFICER, RoleCode.CLAIMS_OFFICER,
                    RoleCode.BRANCH_MANAGER, RoleCode.SYS_ADMIN);
            int page = Math.max(1, parseIntParam(request, "page", cf.getPage()));
            request.setAttribute("resultPage",
                    customerService.searchCustomers(cf.getCustomerNo(), cf.getFullName(), cf.getPhonePrimary(), page, PAGE_SIZE));
            return mapping.findForward("search");
        }

        if ("register".equals(op)) {
            UserSession user = authorize(request, RoleCode.BRANCH_CLERK, RoleCode.AGENT_DESK,
                    RoleCode.SERVICING_OFFICER, RoleCode.BRANCH_MANAGER, RoleCode.SYS_ADMIN);
            if ("GET".equalsIgnoreCase(request.getMethod())) {
                saveToken(request);
                return mapping.findForward("register");
            }
            if (!isTokenValid(request, true)) {
                saveToken(request);
                addError(request, "Duplicate or expired submission. Please review and submit again.");
                return mapping.findForward("register");
            }
            saveToken(request);

            try {
                Customer c = mapCustomerFromForm(cf);
                CustomerAddress addr = mapAddressFromForm(cf);
                List<Customer> dupes = customerService.checkPotentialDuplicates(
                        c.getFullName(), c.getDateOfBirth(), c.getPhonePrimary());
                if (!dupes.isEmpty() && !cf.isConfirmDuplicate()) {
                    request.setAttribute("potentialDuplicates", dupes);
                    addError(request, "Potential duplicate customer record(s) found. Review matches below or check 'Confirm authorized duplicate registration' to proceed.");
                    return mapping.findForward("register");
                }
                Customer saved = customerService.registerCustomer(c, addr, cf.isConfirmDuplicate(), user);
                addSuccess(request, "Customer registered successfully. Customer No: " + saved.getCustomerNo());
                request.setAttribute("customer", customerService.getCustomer(saved.getCustomerId()));
                request.setAttribute("addresses", customerService.getAddresses(saved.getCustomerId()));
                request.setAttribute("policies", policyDao.listPoliciesByCustomer(saved.getCustomerId()));
                return mapping.findForward("details");
            } catch (BusinessRuleException ex) {
                addError(request, ex.getMessage());
                return mapping.findForward("register");
            }
        }

        if ("details".equals(op)) {
            authorize(request, RoleCode.BRANCH_CLERK, RoleCode.AGENT_DESK, RoleCode.UNDERWRITER,
                    RoleCode.CASHIER, RoleCode.SERVICING_OFFICER, RoleCode.CLAIMS_OFFICER,
                    RoleCode.BRANCH_MANAGER, RoleCode.SYS_ADMIN);
            long customerId = parseLongParam(request, "customerId", cf.getCustomerId());
            request.setAttribute("customer", customerService.getCustomer(customerId));
            request.setAttribute("addresses", customerService.getAddresses(customerId));
            request.setAttribute("policies", policyDao.listPoliciesByCustomer(customerId));
            return mapping.findForward("details");
        }

        if ("edit".equals(op)) {
            UserSession user = authorize(request, RoleCode.BRANCH_CLERK, RoleCode.SERVICING_OFFICER,
                    RoleCode.BRANCH_MANAGER, RoleCode.SYS_ADMIN);
            long customerId = parseLongParam(request, "customerId", cf.getCustomerId());
            Customer existing = customerService.getCustomer(customerId);
            if ("GET".equalsIgnoreCase(request.getMethod())) {
                populateFormFromCustomer(cf, existing);
                return mapping.findForward("edit");
            }
            try {
                Customer updated = mapCustomerFromForm(cf);
                updated.setCustomerId(existing.getCustomerId());
                updated.setDateOfBirth(existing.getDateOfBirth());
                updated.setGender(existing.getGender());
                if (ValidationUtil.isBlank(updated.getStatus())) {
                    updated.setStatus(existing.getStatus());
                }
                customerService.updateCustomer(updated, cf.getChangeReason(), user);
                addSuccess(request, "Customer details updated and audited.");
                request.setAttribute("customer", customerService.getCustomer(customerId));
                request.setAttribute("addresses", customerService.getAddresses(customerId));
                request.setAttribute("policies", policyDao.listPoliciesByCustomer(customerId));
                return mapping.findForward("details");
            } catch (BusinessRuleException ex) {
                addError(request, ex.getMessage());
                request.setAttribute("customer", existing);
                return mapping.findForward("edit");
            }
        }

        if ("address".equals(op)) {
            UserSession user = authorize(request, RoleCode.BRANCH_CLERK, RoleCode.SERVICING_OFFICER,
                    RoleCode.BRANCH_MANAGER, RoleCode.SYS_ADMIN);
            long customerId = parseLongParam(request, "customerId", cf.getCustomerId());
            Customer existing = customerService.getCustomer(customerId);
            request.setAttribute("customer", existing);
            request.setAttribute("addresses", customerService.getAddresses(customerId));

            if ("GET".equalsIgnoreCase(request.getMethod())) {
                cf.setCustomerId(customerId);
                return mapping.findForward("address");
            }
            try {
                CustomerAddress addr = mapAddressFromForm(cf);
                customerService.saveAddress(customerId, addr, cf.getChangeReason(), user);
                addSuccess(request, "Customer address saved.");
                request.setAttribute("addresses", customerService.getAddresses(customerId));
                return mapping.findForward("address");
            } catch (BusinessRuleException ex) {
                addError(request, ex.getMessage());
                return mapping.findForward("address");
            }
        }

        return mapping.findForward("search");
    }

    private Customer mapCustomerFromForm(CustomerForm cf) {
        Customer c = new Customer();
        c.setCustomerId(cf.getCustomerId());
        c.setFullName(cf.getFullName());
        LocalDate dob = ValidationUtil.parseValidDate(cf.getDateOfBirth());
        if (dob == null && !ValidationUtil.isBlank(cf.getDateOfBirth())) {
            throw new BusinessRuleException("Date of Birth must be in dd-MMM-yyyy format (e.g. 15-Jun-1975).");
        }
        c.setDateOfBirth(dob);
        c.setGender(cf.getGender());
        c.setMaritalStatus(cf.getMaritalStatus());
        c.setOccupation(cf.getOccupation());
        c.setEmployerName(cf.getEmployerName());
        BigDecimal inc = ValidationUtil.parsePositiveAmount(cf.getAnnualIncome());
        c.setAnnualIncome(inc == null ? java.math.BigDecimal.ZERO : inc);
        c.setPhonePrimary(cf.getPhonePrimary());
        c.setEmail(cf.getEmail());
        c.setIdDocType(cf.getIdDocType());
        c.setIdDocRef(cf.getIdDocRef());
        c.setStatus(ValidationUtil.isBlank(cf.getStatus()) ? "ACTIVE" : cf.getStatus());
        return c;
    }

    private CustomerAddress mapAddressFromForm(CustomerForm cf) {
        CustomerAddress a = new CustomerAddress();
        a.setAddressType(ValidationUtil.isBlank(cf.getAddressType()) ? "RESIDENTIAL" : cf.getAddressType());
        a.setLine1(cf.getLine1());
        a.setLine2(cf.getLine2());
        a.setCity(cf.getCity());
        a.setState(cf.getState());
        a.setPinCode(cf.getPinCode());
        return a;
    }

    private void populateFormFromCustomer(CustomerForm cf, Customer c) {
        cf.setCustomerId(c.getCustomerId());
        cf.setCustomerNo(c.getCustomerNo());
        cf.setFullName(c.getFullName());
        cf.setDateOfBirth(DateUtil.formatDisplay(c.getDateOfBirth()));
        cf.setGender(c.getGender());
        cf.setMaritalStatus(c.getMaritalStatus());
        cf.setOccupation(c.getOccupation());
        cf.setEmployerName(c.getEmployerName());
        cf.setAnnualIncome(c.getAnnualIncome() == null ? "0.00" : c.getAnnualIncome().toPlainString());
        cf.setPhonePrimary(c.getPhonePrimary());
        cf.setEmail(c.getEmail());
        cf.setIdDocType(c.getIdDocType());
        cf.setIdDocRef(c.getIdDocRef());
        cf.setStatus(c.getStatus());
    }
}
