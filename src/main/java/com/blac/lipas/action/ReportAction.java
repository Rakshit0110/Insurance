package com.blac.lipas.action;

import com.blac.lipas.dao.BatchAndReportDAO;
import com.blac.lipas.dao.ProductDAO;
import com.blac.lipas.dao.SystemDAO;
import com.blac.lipas.form.ReportForm;
import com.blac.lipas.model.ReportRow;
import com.blac.lipas.security.RoleCode;
import com.blac.lipas.security.UserSession;
import com.blac.lipas.util.DateUtil;
import com.blac.lipas.validation.ValidationUtil;
import java.io.PrintWriter;
import java.time.LocalDate;
import java.util.List;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.apache.struts.action.ActionForm;
import org.apache.struts.action.ActionForward;
import org.apache.struts.action.ActionMapping;

public class ReportAction extends BaseAction {
    private final BatchAndReportDAO reportDao = new BatchAndReportDAO();
    private final SystemDAO systemDao = new SystemDAO();
    private final ProductDAO productDao = new ProductDAO();

    @Override
    public ActionForward execute(ActionMapping mapping, ActionForm form,
            HttpServletRequest request, HttpServletResponse response) throws Exception {
        UserSession user = authorize(request, RoleCode.BRANCH_MANAGER, RoleCode.CASHIER,
                RoleCode.SERVICING_OFFICER, RoleCode.CLAIMS_OFFICER, RoleCode.UNDERWRITER, RoleCode.SYS_ADMIN);

        String op = mapping.getParameter();
        ReportForm rf = (ReportForm) form;
        request.setAttribute("branches", systemDao.listBranches());
        request.setAttribute("products", productDao.listAllProducts());

        LocalDate busDate = user.getBusinessDate() != null ? user.getBusinessDate() : systemDao.getCurrentBusinessDate();
        LocalDate fromDate = ValidationUtil.parseValidDate(rf.getFromDate());
        LocalDate toDate = ValidationUtil.parseValidDate(rf.getToDate());
        if (fromDate == null) {
            fromDate = busDate.withDayOfMonth(1);
            rf.setFromDate(DateUtil.formatDisplay(fromDate));
        }
        if (toDate == null) {
            toDate = busDate;
            rf.setToDate(DateUtil.formatDisplay(toDate));
        }

        Long branchId = rf.getBranchId() > 0 ? Long.valueOf(rf.getBranchId()) : null;
        Long productId = rf.getProductId() > 0 ? Long.valueOf(rf.getProductId()) : null;
        List<ReportRow> rows;

        if ("dailyCollection".equals(op)) {
            rows = reportDao.dailyPremiumCollectionReport(fromDate, toDate, branchId);
        } else if ("arrears".equals(op)) {
            rows = reportDao.premiumArrearsReport(toDate, branchId);
        } else if ("lapsed".equals(op)) {
            rows = reportDao.lapsedPoliciesReport(branchId);
        } else if ("revival".equals(op)) {
            rows = reportDao.revivalReport(rf.getStatusFilter());
        } else if ("maturityDue".equals(op)) {
            if (ValidationUtil.isBlank(request.getParameter("toDate"))) {
                toDate = busDate.plusDays(60);
                rf.setToDate(DateUtil.formatDisplay(toDate));
            }
            rows = reportDao.maturityDueReport(toDate);
        } else if ("claimsPending".equals(op)) {
            rows = reportDao.claimsPendingReport();
        } else if ("surrender".equals(op)) {
            rows = reportDao.surrenderReport();
        } else if ("portfolio".equals(op)) {
            rows = reportDao.policyPortfolioReport(productId, rf.getStatusFilter());
        } else if ("branchProduction".equals(op)) {
            rows = reportDao.branchProductionReport();
        } else if ("userAudit".equals(op)) {
            authorize(request, RoleCode.BRANCH_MANAGER, RoleCode.SYS_ADMIN);
            rows = reportDao.userAuditReport(rf.getUsernameFilter());
        } else {
            return mapping.findForward("dailyCollection");
        }

        if ("1".equals(request.getParameter("csv"))) {
            response.setContentType("text/csv; charset=UTF-8");
            response.setHeader("Content-Disposition", "attachment; filename=lipas_" + op + ".csv");
            PrintWriter out = response.getWriter();
            out.println("Col1,Col2,Col3,Col4,Col5,Col6,Count1,Amount1,Amount2");
            for (ReportRow r : rows) {
                out.printf("\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",%d,%s,%s%n",
                        safeCsv(r.getCol1()), safeCsv(r.getCol2()), safeCsv(r.getCol3()),
                        safeCsv(r.getCol4()), safeCsv(r.getCol5()), safeCsv(r.getCol6()),
                        r.getCount1(),
                        r.getAmount1() == null ? "0.00" : r.getAmount1().toPlainString(),
                        r.getAmount2() == null ? "0.00" : r.getAmount2().toPlainString());
            }
            out.flush();
            return null;
        }

        request.setAttribute("reportRows", rows);
        return mapping.findForward(op);
    }

    private String safeCsv(String val) {
        return val == null ? "" : val.replace("\"", "\"\"");
    }
}
