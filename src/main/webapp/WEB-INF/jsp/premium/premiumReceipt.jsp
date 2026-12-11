<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
<div class="breadcrumb noPrint"><a href="${pageContext.request.contextPath}/home.do">Home</a> &gt; Premium &gt; Receipt</div>

<div style="border: 2px solid #243B5A; padding: 14px; background: #FFFFFF;">
    <div style="text-align:center; border-bottom: 1px solid #AEB8C3; padding-bottom: 6px; margin-bottom: 10px;">
        <div style="font-size:15px; font-weight:bold; color:#243B5A;">BHARAT LIFE ASSURANCE COMPANY</div>
        <div style="font-size:12px; font-weight:bold;">OFFICIAL PREMIUM COLLECTION RECEIPT (<c:out value="${receipt.receiptType}"/>)</div>
    </div>

    <table class="dataTable">
        <tr><th>Receipt No</th><td><strong><c:out value="${receipt.receiptNo}"/></strong></td><th>Transaction Ref</th><td><c:out value="${receipt.txnRefNo}"/></td></tr>
        <tr><th>Policy No</th><td><strong><c:out value="${receipt.policyNo}"/></strong></td><th>Policyholder</th><td><c:out value="${receipt.customerName}"/></td></tr>
        <tr><th>Branch</th><td><c:out value="${receipt.branchName}"/></td><th>Collection Date</th><td><c:out value="${receipt.formattedCollectionDate}"/></td></tr>
        <tr><th>Payment Mode</th><td><c:out value="${receipt.paymentMode}"/> <c:out value="${receipt.instrumentNo}"/> <c:out value="${receipt.bankName}"/></td><th>Receipt Status</th><td><strong><c:out value="${receipt.status}"/></strong></td></tr>
        <tr><th>Amount Received</th><td class="num"><strong><c:out value="${receipt.formattedAmountReceived}"/></strong></td><th>Collected By</th><td><c:out value="${receipt.collectedBy}"/></td></tr>
    </table>
    <p style="font-size:10px; color:#555555;">System-generated branch receipt (LIPAS). Subject to realization of Cheque / Demand Draft.</p>
</div>

<div class="buttonBar noPrint">
    <input type="button" value="Print Receipt" onclick="printCurrentPage();">
    <input type="button" value="Policy Premium History" class="btnSecondary" onclick="window.location='${pageContext.request.contextPath}/premiumHistory.do?policyNo=${receipt.policyNo}';">
</div>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
