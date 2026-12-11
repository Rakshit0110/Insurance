package com.blac.lipas.action;

import com.blac.lipas.batch.BatchJobService;
import com.blac.lipas.dao.AuditLogDAO;
import com.blac.lipas.dao.BatchAndReportDAO;
import com.blac.lipas.dao.BenefitsDAO;
import com.blac.lipas.dao.ProductDAO;
import com.blac.lipas.dao.SystemDAO;
import com.blac.lipas.exception.BusinessRuleException;
import com.blac.lipas.form.AdminForm;
import com.blac.lipas.model.BatchRun;
import com.blac.lipas.model.Branch;
import com.blac.lipas.model.Product;
import com.blac.lipas.model.ProductRate;
import com.blac.lipas.model.User;
import com.blac.lipas.security.RoleCode;
import com.blac.lipas.security.SecurityUtil;
import com.blac.lipas.security.UserSession;
import com.blac.lipas.util.DateUtil;
import com.blac.lipas.validation.ValidationUtil;
import java.math.BigDecimal;
import java.time.LocalDate;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.apache.struts.action.ActionForm;
import org.apache.struts.action.ActionForward;
import org.apache.struts.action.ActionMapping;

public class AdminAction extends BaseAction {
    private final SystemDAO systemDao = new SystemDAO();
    private final ProductDAO productDao = new ProductDAO();
    private final BenefitsDAO benefitsDao = new BenefitsDAO();
    private final AuditLogDAO auditDao = new AuditLogDAO();
    private final BatchAndReportDAO batchDao = new BatchAndReportDAO();
    private final BatchJobService batchJobService = new BatchJobService();

    @Override
    public ActionForward execute(ActionMapping mapping, ActionForm form,
            HttpServletRequest request, HttpServletResponse response) throws Exception {
        UserSession user = authorize(request, RoleCode.SYS_ADMIN, RoleCode.BRANCH_MANAGER);
        String op = mapping.getParameter();
        AdminForm af = (AdminForm) form;

        if ("users".equals(op)) {
            authorize(request, RoleCode.SYS_ADMIN);
            request.setAttribute("users", systemDao.listUsers());
            request.setAttribute("roles", systemDao.listRoles());
            request.setAttribute("branches", systemDao.listBranches());
            if ("POST".equalsIgnoreCase(request.getMethod())) {
                String cmd = request.getParameter("cmd");
                try {
                    if ("toggle".equals(cmd)) {
                        long uid = parseLongParam(request, "userId", 0);
                        boolean active = "1".equals(request.getParameter("active"));
                        systemDao.toggleUserActive(uid, active, user.getUsername());
                        addSuccess(request, "User status updated.");
                    } else {
                        if (ValidationUtil.isBlank(af.getUsername()) || ValidationUtil.isBlank(af.getFullName())
                                || ValidationUtil.isBlank(af.getEmployeeCode()) || ValidationUtil.isBlank(af.getInitialPassword())) {
                            throw new BusinessRuleException("Username, Full Name, Employee Code, and Initial Password are required.");
                        }
                        String pwdErr = SecurityUtil.validatePasswordStrength(af.getInitialPassword());
                        if (pwdErr != null) throw new BusinessRuleException(pwdErr);
                        String salt = SecurityUtil.generateSaltBase64();
                        String hash = SecurityUtil.hashPassword(af.getInitialPassword(), salt);
                        User u = new User();
                        u.setUsername(af.getUsername());
                        u.setFullName(af.getFullName());
                        u.setEmployeeCode(af.getEmployeeCode());
                        u.setBranchId(af.getBranchId());
                        u.setRoleId(af.getRoleId());
                        systemDao.createUser(u, hash, salt, user.getUsername());
                        addSuccess(request, "Employee user created (password change enforced on first login).");
                    }
                    request.setAttribute("users", systemDao.listUsers());
                } catch (BusinessRuleException ex) {
                    addError(request, ex.getMessage());
                }
            }
            return mapping.findForward("users");
        }

        if ("roles".equals(op)) {
            request.setAttribute("roles", systemDao.listRoles());
            return mapping.findForward("roles");
        }

        if ("branches".equals(op)) {
            request.setAttribute("branches", systemDao.listBranches());
            if ("POST".equalsIgnoreCase(request.getMethod())) {
                authorize(request, RoleCode.SYS_ADMIN);
                try {
                    if (ValidationUtil.isBlank(af.getBranchCode()) || ValidationUtil.isBlank(af.getBranchName())
                            || ValidationUtil.isBlank(af.getCity()) || ValidationUtil.isBlank(af.getState())) {
                        throw new BusinessRuleException("Branch code, name, city, and state are required.");
                    }
                    Branch b = new Branch();
                    b.setBranchCode(af.getBranchCode());
                    b.setBranchName(af.getBranchName());
                    b.setRegionName(ValidationUtil.isBlank(af.getRegionName()) ? "Head Office Region" : af.getRegionName());
                    b.setCity(af.getCity());
                    b.setState(af.getState());
                    b.setAddressLine(ValidationUtil.isBlank(af.getAddressLine()) ? af.getCity() : af.getAddressLine());
                    b.setPhone(af.getPhone());
                    systemDao.createBranch(b, user.getUsername());
                    addSuccess(request, "Branch created: " + b.getBranchCode());
                    request.setAttribute("branches", systemDao.listBranches());
                } catch (BusinessRuleException ex) {
                    addError(request, ex.getMessage());
                }
            }
            return mapping.findForward("branches");
        }

        if ("products".equals(op)) {
            request.setAttribute("products", productDao.listAllProducts());
            request.setAttribute("selectedRules", productDao.listRules(af.getProductId()));
            if ("POST".equalsIgnoreCase(request.getMethod())) {
                authorize(request, RoleCode.SYS_ADMIN);
                try {
                    LocalDate eff = ValidationUtil.parseValidDate(af.getEffectiveFrom());
                    if (ValidationUtil.isBlank(af.getProductCode()) || ValidationUtil.isBlank(af.getProductName()) || eff == null) {
                        throw new BusinessRuleException("Product code, name, and effective date are required.");
                    }
                    Product p = new Product();
                    p.setProductCode(af.getProductCode());
                    p.setProductName(af.getProductName());
                    p.setPlanType(af.getPlanType());
                    p.setMinEntryAge(Integer.parseInt(af.getMinEntryAge()));
                    p.setMaxEntryAge(Integer.parseInt(af.getMaxEntryAge()));
                    p.setMinTermYears(Integer.parseInt(af.getMinTermYears()));
                    p.setMaxTermYears(Integer.parseInt(af.getMaxTermYears()));
                    p.setMinSumAssured(new BigDecimal(af.getMinSumAssured()));
                    p.setMaxSumAssured(new BigDecimal(af.getMaxSumAssured()));
                    p.setPartialPaymentAllowed(af.isPartialPaymentAllowed());
                    p.setTaxLevyPct(new BigDecimal(af.getTaxLevyPct()));
                    p.setEffectiveFrom(eff);
                    productDao.createProduct(p, user.getUsername());
                    addSuccess(request, "Product added: " + p.getProductCode());
                    request.setAttribute("products", productDao.listAllProducts());
                } catch (Exception ex) {
                    addError(request, "Unable to save product: " + ex.getMessage());
                }
            }
            return mapping.findForward("products");
        }

        if ("rates".equals(op)) {
            request.setAttribute("products", productDao.listAllProducts());
            request.setAttribute("rates", productDao.listRates(null));
            if ("POST".equalsIgnoreCase(request.getMethod())) {
                authorize(request, RoleCode.SYS_ADMIN);
                try {
                    LocalDate eff = ValidationUtil.parseValidDate(af.getEffectiveFrom());
                    if (eff == null) eff = user.getBusinessDate();
                    ProductRate r = new ProductRate();
                    r.setProductId(af.getProductId());
                    r.setMinAge(Integer.parseInt(af.getMinAge()));
                    r.setMaxAge(Integer.parseInt(af.getMaxAge()));
                    r.setMinTerm(Integer.parseInt(af.getMinTerm()));
                    r.setMaxTerm(Integer.parseInt(af.getMaxTerm()));
                    r.setMinSa(new BigDecimal(af.getMinSa()));
                    r.setMaxSa(new BigDecimal(af.getMaxSa()));
                    r.setRatePerThousand(new BigDecimal(af.getRatePerThousand()));
                    r.setHalfYearlyFactor(new BigDecimal(af.getHalfYearlyFactor()));
                    r.setQuarterlyFactor(new BigDecimal(af.getQuarterlyFactor()));
                    r.setMonthlyFactor(new BigDecimal(af.getMonthlyFactor()));
                    r.setRateVersion(af.getRateVersion());
                    r.setEffectiveFrom(eff);
                    productDao.createProductRate(r, user.getUsername());
                    addSuccess(request, "Effective-dated premium rate saved (" + r.getRateVersion() + ").");
                    request.setAttribute("rates", productDao.listRates(null));
                } catch (Exception ex) {
                    addError(request, "Unable to save rate: " + ex.getMessage());
                }
            }
            return mapping.findForward("rates");
        }

        if ("params".equals(op)) {
            request.setAttribute("params", systemDao.listBusinessParameters());
            if ("POST".equalsIgnoreCase(request.getMethod())) {
                authorize(request, RoleCode.SYS_ADMIN);
                if (ValidationUtil.isBlank(af.getParamKey()) || ValidationUtil.isBlank(af.getParamValue())) {
                    addError(request, "Parameter key and value are required.");
                } else {
                    systemDao.updateBusinessParameter(af.getParamKey(), af.getParamValue(), user.getUsername());
                    user.setBusinessDate(systemDao.getCurrentBusinessDate());
                    addSuccess(request, "Business parameter updated and audited: " + af.getParamKey());
                    request.setAttribute("params", systemDao.listBusinessParameters());
                }
            }
            return mapping.findForward("params");
        }

        if ("auditLog".equals(op)) {
            int page = Math.max(1, parseIntParam(request, "page", af.getPage()));
            request.setAttribute("resultPage",
                    auditDao.search(af.getEventType(), af.getUsername(), af.getBusinessRef(), page, 15));
            return mapping.findForward("auditLog");
        }

        if ("batchConsole".equals(op)) {
            if ("POST".equalsIgnoreCase(request.getMethod()) && !ValidationUtil.isBlank(af.getJobName())) {
                authorize(request, RoleCode.SYS_ADMIN, RoleCode.BRANCH_MANAGER);
                LocalDate bDate = ValidationUtil.parseValidDate(af.getBatchDate());
                if (bDate == null) bDate = user.getBusinessDate();
                BatchRun run = batchJobService.runJob(af.getJobName(), bDate, user.getUsername());
                addSuccess(request, "Batch job " + af.getJobName() + " finished [" + run.getStatus() + "]: " + run.getSummaryMessage());
            }
            long viewRunId = parseLongParam(request, "batchRunId", 0);
            if (viewRunId > 0) {
                request.setAttribute("batchErrors", batchDao.listBatchErrors(viewRunId));
                request.setAttribute("selectedBatchRunId", Long.valueOf(viewRunId));
            }
            request.setAttribute("batchRuns", batchDao.listRecentBatchRuns());
            request.setAttribute("defaultBatchDate", DateUtil.formatDisplay(user.getBusinessDate()));
            return mapping.findForward("batchConsole");
        }

        request.setAttribute("bonusRates", benefitsDao.listBonusRates());
        return mapping.findForward("users");
    }
}
