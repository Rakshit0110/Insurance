<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
<div class="breadcrumb noPrint"><a href="${pageContext.request.contextPath}/home.do">Home</a> &gt; Benefits &gt; Maturity Discharge Statement</div>

<div style="border: 2px solid #243B5A; padding: 14px; background: #FFFFFF;">
    <div style="text-align:center; border-bottom: 1px solid #AEB8C3; padding-bottom: 6px; margin-bottom: 10px;">
        <div style="font-size:15px; font-weight:bold; color:#243B5A;">BHARAT LIFE ASSURANCE COMPANY</div>
        <div style="font-size:12px; font-weight:bold;">POLICY MATURITY DISCHARGE &amp; SETTLEMENT STATEMENT</div>
    </div>
    <table class="dataTable">
        <tr><th>Maturity Ref No</th><td><strong><c:out value="${maturityCase.maturityRefNo}"/></strong></td><th>Settlement Txn Ref</th><td><strong><c:out value="${maturityCase.settledTxnNo}"/></strong></td></tr>
        <tr><th>Policy No</th><td><c:out value="${maturityCase.policyNo}"/></td><th>Policyholder</th><td><c:out value="${maturityCase.customerName}"/></td></tr>
        <tr><th>Maturity Date</th><td><c:out value="${maturityCase.formattedMaturityDate}"/></td><th>Policy Status</th><td><strong><c:out value="${policy.status}"/></strong></td></tr>
        <tr><th>Sum Assured</th><td class="num"><c:out value="${maturityCase.formattedSumAssured}"/></td><th>Vested Bonus</th><td class="num"><c:out value="${maturityCase.formattedVestedBonus}"/></td></tr>
        <tr><th>Gross Maturity Benefit</th><td class="num"><c:out value="${maturityCase.formattedGrossBenefit}"/></td><th>Deductions</th><td class="num"><c:out value="${maturityCase.formattedDeductions}"/></td></tr>
        <tr><th>Approved By</th><td><c:out value="${maturityCase.approvedBy}"/></td><th>Net Maturity Settled</th><td class="num"><strong><c:out value="${maturityCase.formattedNetBenefit}"/></strong></td></tr>
    </table>
</div>

<div class="buttonBar noPrint">
    <input type="button" value="Print Discharge Statement" onclick="printCurrentPage();">
    <input type="button" value="Back to Maturity List" class="btnSecondary" onclick="window.location='${pageContext.request.contextPath}/maturityDueList.do';">
</div>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
