<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
<div class="breadcrumb"><a href="${pageContext.request.contextPath}/home.do">Home</a> &gt; Proposal &gt; Summary</div>
<h1 class="pageTitle">Proposal Summary: <c:out value="${proposal.proposalNo}"/> &mdash; <span class="badgeStatus"><c:out value="${proposal.status}"/></span></h1>
<%@ include file="/WEB-INF/jsp/proposal/proposalTabs.jspf" %>

<fieldset>
    <legend>Proposal Particulars</legend>
    <table class="formTable">
        <tr>
            <td class="labelCell">Proposal No:</td>
            <td class="fieldCell"><strong><c:out value="${proposal.proposalNo}"/></strong></td>
            <td class="labelCell">Proposal Date:</td>
            <td class="fieldCell"><c:out value="${proposal.formattedProposalDate}"/></td>
        </tr>
        <tr>
            <td class="labelCell">Proposer:</td>
            <td class="fieldCell"><c:out value="${proposal.customerNo}"/> - <c:out value="${proposal.customerName}"/></td>
            <td class="labelCell">Agent:</td>
            <td class="fieldCell"><c:out value="${proposal.agentCode}"/> <c:out value="${proposal.agentName}"/></td>
        </tr>
        <tr>
            <td class="labelCell">Product:</td>
            <td class="fieldCell"><c:out value="${proposal.productCode}"/> - <c:out value="${proposal.productName}"/></td>
            <td class="labelCell">Sum Assured:</td>
            <td class="fieldCell"><strong><c:out value="${proposal.formattedSumAssured}"/></strong></td>
        </tr>
        <tr>
            <td class="labelCell">Term / PPT:</td>
            <td class="fieldCell"><c:out value="${proposal.policyTermYears}"/> yrs / <c:out value="${proposal.pptYears}"/> yrs</td>
            <td class="labelCell">Frequency / Entry Age:</td>
            <td class="fieldCell"><c:out value="${proposal.premiumFrequency}"/> / <c:out value="${proposal.entryAge}"/> yrs</td>
        </tr>
        <tr>
            <td class="labelCell">Base Annual Premium:</td>
            <td class="fieldCell"><c:out value="${proposal.formattedBaseAnnualPremium}"/></td>
            <td class="labelCell">Modal Premium (incl loading):</td>
            <td class="fieldCell"><strong><c:out value="${proposal.formattedModalPremium}"/></strong> (Load <c:out value="${proposal.loadingPct}"/>%)</td>
        </tr>
    </table>
</fieldset>

<fieldset>
    <legend>Section Completeness</legend>
    <table class="dataTable">
        <tr><th>Section</th><th>Recorded Data</th><th>Action</th></tr>
        <tr>
            <td>Life Assured</td>
            <td><c:out value="${empty lifeAssured ? 'NOT ENTERED' : lifeAssured.fullName}"/></td>
            <td><a href="${pageContext.request.contextPath}/proposalLifeAssured.do?proposalId=${proposal.proposalId}">Edit</a></td>
        </tr>
        <tr>
            <td>Health Declaration</td>
            <td><c:out value="${empty health ? 'NOT ENTERED' : (health.goodHealth ? 'Good Health Declared' : 'Adverse Remarks')}"/></td>
            <td><a href="${pageContext.request.contextPath}/proposalHealthDetails.do?proposalId=${proposal.proposalId}">Edit</a></td>
        </tr>
        <tr>
            <td>Nominee</td>
            <td><c:out value="${empty nominee ? 'NOT ENTERED' : nominee.nomineeName}"/></td>
            <td><a href="${pageContext.request.contextPath}/proposalNominee.do?proposalId=${proposal.proposalId}">Edit</a></td>
        </tr>
    </table>
</fieldset>

<fieldset>
    <legend>Proposal Status &amp; Decision History</legend>
    <table class="dataTable">
        <tr><th>From</th><th>To</th><th>Note</th><th>By</th><th>At</th></tr>
        <c:forEach items="${history}" var="h">
            <tr>
                <td><c:out value="${h.fromStatus}"/></td>
                <td><strong><c:out value="${h.toStatus}"/></strong></td>
                <td><c:out value="${h.actionNote}"/></td>
                <td><c:out value="${h.changedBy}"/></td>
                <td><c:out value="${h.changedAt}"/></td>
            </tr>
        </c:forEach>
    </table>
</fieldset>

<div class="buttonBar">
    <c:if test="${proposal.status == 'DRAFT' || proposal.status == 'ADDITIONAL_INFO_REQUIRED'}">
        <form action="${pageContext.request.contextPath}/proposalSummary.do" method="post" style="display:inline;">
            <input type="hidden" name="proposalId" value="${proposal.proposalId}">
            <input type="hidden" name="cmd" value="submit">
            <input type="submit" value="Submit Proposal for Underwriting" onclick="return confirmAction('Submit proposal ${proposal.proposalNo} for Underwriting?');">
        </form>
    </c:if>
    <c:if test="${proposal.status == 'READY_FOR_ISSUE'}">
        <input type="button" value="Proceed to Policy Issue" onclick="window.location='${pageContext.request.contextPath}/policyIssue.do?proposalId=${proposal.proposalId}';">
    </c:if>
    <input type="button" value="Back to Search" class="btnSecondary" onclick="window.location='${pageContext.request.contextPath}/proposalSearch.do';">
</div>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
