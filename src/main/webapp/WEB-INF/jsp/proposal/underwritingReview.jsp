<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
<div class="breadcrumb"><a href="${pageContext.request.contextPath}/home.do">Home</a> &gt; <a href="${pageContext.request.contextPath}/underwritingQueue.do">Underwriting Queue</a> &gt; Review</div>
<h1 class="pageTitle">Underwriting Risk Review: <c:out value="${proposal.proposalNo}"/> (<span class="badgeStatus"><c:out value="${proposal.status}"/></span>)</h1>

<fieldset>
    <legend>Proposer, Plan &amp; Financial Profile</legend>
    <table class="formTable">
        <tr>
            <td class="labelCell">Proposer:</td>
            <td class="fieldCell"><c:out value="${customer.customerNo}"/> - <c:out value="${customer.fullName}"/></td>
            <td class="labelCell">Declared Income:</td>
            <td class="fieldCell"><c:out value="${proposal.declaredIncome}"/> (Occupation: <c:out value="${proposal.occupationDecl}"/>)</td>
        </tr>
        <tr>
            <td class="labelCell">Plan / Sum Assured:</td>
            <td class="fieldCell"><c:out value="${proposal.productName}"/> | <strong><c:out value="${proposal.formattedSumAssured}"/></strong></td>
            <td class="labelCell">Term / PPT / Freq:</td>
            <td class="fieldCell"><c:out value="${proposal.policyTermYears}"/> / <c:out value="${proposal.pptYears}"/> yrs | <c:out value="${proposal.premiumFrequency}"/></td>
        </tr>
        <tr>
            <td class="labelCell">Existing Insurance:</td>
            <td class="fieldCell"><c:out value="${proposal.existingInsurance}"/></td>
            <td class="labelCell">Current Modal Prem:</td>
            <td class="fieldCell"><strong><c:out value="${proposal.formattedModalPremium}"/></strong></td>
        </tr>
    </table>
</fieldset>

<fieldset>
    <legend>Life Assured &amp; Health Declaration</legend>
    <table class="formTable">
        <tr>
            <td class="labelCell">Life Assured:</td>
            <td class="fieldCell"><c:out value="${lifeAssured.fullName}"/> (DOB: <c:out value="${lifeAssured.formattedDob}"/>, Smoker: <c:out value="${lifeAssured.smoker}"/>)</td>
            <td class="labelCell">Height / Weight:</td>
            <td class="fieldCell"><c:out value="${lifeAssured.heightCm}"/> cm / <c:out value="${lifeAssured.weightKg}"/> kg</td>
        </tr>
        <tr>
            <td class="labelCell">Health Flags:</td>
            <td colspan="3">Good Health: <strong><c:out value="${health.goodHealth}"/></strong> | Hospitalized (5y): <strong><c:out value="${health.hospitalized5y}"/></strong> | Chronic Ailment: <strong><c:out value="${health.chronicAilment}"/></strong></td>
        </tr>
        <tr>
            <td class="labelCell">Remarks:</td>
            <td colspan="3"><c:out value="${health.healthRemarks}"/> | Family: <c:out value="${health.familyHistoryNote}"/></td>
        </tr>
    </table>
</fieldset>

<fieldset>
    <legend>Document Verification Status</legend>
    <table class="dataTable">
        <tr><th>Code</th><th>Document</th><th>Received</th><th>Ref No</th><th>Verified By</th></tr>
        <c:forEach items="${documents}" var="d">
            <tr>
                <td><c:out value="${d.docCode}"/></td>
                <td><c:out value="${d.docName}"/></td>
                <td><c:out value="${d.received ? 'YES' : 'NO'}"/></td>
                <td><c:out value="${d.referenceNo}"/></td>
                <td><c:out value="${d.verifiedBy}"/></td>
            </tr>
        </c:forEach>
    </table>
</fieldset>

<fieldset>
    <legend>Underwriting Decision History</legend>
    <table class="dataTable">
        <tr><th>Decision</th><th>Loading %</th><th>Reason</th><th>Decided By</th><th>Timestamp</th></tr>
        <c:choose>
            <c:when test="${empty decisions}"><tr><td colspan="5">No underwriting decisions recorded yet.</td></tr></c:when>
            <c:otherwise>
                <c:forEach items="${decisions}" var="ud">
                    <tr>
                        <td><strong><c:out value="${ud.decisionType}"/></strong></td>
                        <td><c:out value="${ud.loadingPct}"/>%</td>
                        <td><c:out value="${ud.decisionReason}"/></td>
                        <td><c:out value="${ud.decidedBy}"/></td>
                        <td><c:out value="${ud.decidedAt}"/></td>
                    </tr>
                </c:forEach>
            </c:otherwise>
        </c:choose>
    </table>
</fieldset>

<div class="buttonBar">
    <c:if test="${proposal.status != 'ISSUED' && proposal.status != 'DECLINED'}">
        <input type="button" value="Record Decision" onclick="window.location='${pageContext.request.contextPath}/underwritingDecision.do?proposalId=${proposal.proposalId}';">
    </c:if>
    <input type="button" value="Back to Queue" class="btnSecondary" onclick="window.location='${pageContext.request.contextPath}/underwritingQueue.do';">
</div>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
