<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
<div class="breadcrumb noPrint"><a href="${pageContext.request.contextPath}/home.do">Home</a> &gt; Claims &gt; Claim History</div>
<h1 class="pageTitle">Claim Audit &amp; Settlement Summary: <c:out value="${claim.claimNo}"/> (<span class="badgeStatus"><c:out value="${claim.status}"/></span>)</h1>

<div class="tabBar noPrint">
    <a href="${pageContext.request.contextPath}/deathClaimDocuments.do?claimId=${claim.claimId}">Documents</a>
    <a href="${pageContext.request.contextPath}/deathClaimAssessment.do?claimId=${claim.claimId}">Assessment</a>
    <a href="${pageContext.request.contextPath}/deathClaimApproval.do?claimId=${claim.claimId}">Approval</a>
    <a href="${pageContext.request.contextPath}/deathClaimSettlement.do?claimId=${claim.claimId}">Settlement</a>
    <a class="activeTab" href="${pageContext.request.contextPath}/claimHistory.do?claimId=${claim.claimId}">History</a>
</div>

<fieldset>
    <legend>Decision Audit Trail</legend>
    <table class="dataTable">
        <tr><th>Decision</th><th>Assessed Amount</th><th>Reason</th><th>Decided By</th><th>Timestamp</th></tr>
        <c:forEach items="${decisions}" var="d">
            <tr>
                <td><strong><c:out value="${d.decisionType}"/></strong></td>
                <td class="num"><c:out value="${d.formattedAssessedAmount}"/></td>
                <td><c:out value="${d.decisionReason}"/></td>
                <td><c:out value="${d.decidedBy}"/></td>
                <td><c:out value="${d.decidedAt}"/></td>
            </tr>
        </c:forEach>
    </table>
</fieldset>

<c:if test="${not empty settlement}">
    <fieldset>
        <legend>Settlement Voucher</legend>
        <table class="dataTable">
            <tr><th>Settlement Txn Ref</th><td><strong><c:out value="${settlement.settlementTxnNo}"/></strong></td><th>Settlement Date</th><td><c:out value="${settlement.formattedSettlementDate}"/></td></tr>
            <tr><th>Payee</th><td><c:out value="${settlement.payeeName}"/></td><th>Amount Settled</th><td class="num"><strong><c:out value="${settlement.formattedSettledAmount}"/></strong></td></tr>
            <tr><th>Mode / Instrument</th><td><c:out value="${settlement.paymentMode}"/> / <c:out value="${settlement.instrumentRef}"/></td><th>Settled By</th><td><c:out value="${settlement.settledBy}"/></td></tr>
        </table>
    </fieldset>
</c:if>

<div class="buttonBar noPrint">
    <input type="button" value="Print Claim Summary" onclick="printCurrentPage();">
    <input type="button" value="Back to Claims Search" class="btnSecondary" onclick="window.location='${pageContext.request.contextPath}/deathClaimSearch.do';">
</div>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
