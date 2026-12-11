<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
<div class="breadcrumb noPrint"><a href="${pageContext.request.contextPath}/home.do">Home</a> &gt; Benefits &gt; Surrender Receipt</div>

<div style="border: 2px solid #243B5A; padding: 14px; background: #FFFFFF;">
    <div style="text-align:center; border-bottom: 1px solid #AEB8C3; padding-bottom: 6px; margin-bottom: 10px;">
        <div style="font-size:15px; font-weight:bold; color:#243B5A;">BHARAT LIFE ASSURANCE COMPANY</div>
        <div style="font-size:12px; font-weight:bold;">POLICY SURRENDER SETTLEMENT VOUCHER</div>
    </div>
    <table class="dataTable">
        <tr><th>Surrender Ref No</th><td><strong><c:out value="${surrender.surrenderRefNo}"/></strong></td><th>Settlement Txn Ref</th><td><strong><c:out value="${surrender.settledTxnNo}"/></strong></td></tr>
        <tr><th>Policy No</th><td><c:out value="${surrender.policyNo}"/></td><th>Policyholder</th><td><c:out value="${surrender.customerName}"/></td></tr>
        <tr><th>Guaranteed Surrender Value</th><td class="num"><c:out value="${surrender.calculation.formattedGuaranteedSurrVal}"/></td><th>Bonus Surrender Value</th><td class="num"><c:out value="${surrender.calculation.formattedBonusSurrVal}"/></td></tr>
        <tr><th>Deductions</th><td class="num"><c:out value="${surrender.calculation.formattedDeductions}"/></td><th>Net Surrender Paid</th><td class="num"><strong><c:out value="${surrender.calculation.formattedNetSurrenderValue}"/></strong></td></tr>
        <tr><th>Approved By</th><td><c:out value="${surrender.approvedBy}"/></td><th>Policy Status</th><td><strong><c:out value="${policy.status}"/></strong></td></tr>
    </table>
</div>

<div class="buttonBar noPrint">
    <input type="button" value="Print Surrender Receipt" onclick="printCurrentPage();">
    <input type="button" value="Back to Surrenders" class="btnSecondary" onclick="window.location='${pageContext.request.contextPath}/surrenderRequest.do';">
</div>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
