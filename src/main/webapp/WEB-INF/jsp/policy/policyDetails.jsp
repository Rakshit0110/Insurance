<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
<div class="breadcrumb"><a href="${pageContext.request.contextPath}/home.do">Home</a> &gt; <a href="${pageContext.request.contextPath}/policySearch.do">Policy Search</a> &gt; Policy Details</div>
<h1 class="pageTitle">Policy Record: <c:out value="${policy.policyNo}"/> &mdash; <span class="badgeStatus"><c:out value="${policy.status}"/></span></h1>

<div class="tabBar">
    <a class="activeTab" href="${pageContext.request.contextPath}/policyDetails.do?policyId=${policy.policyId}">Summary</a>
    <a href="${pageContext.request.contextPath}/policySchedule.do?policyId=${policy.policyId}">Premium Schedule</a>
    <a href="${pageContext.request.contextPath}/policyStatusHistory.do?policyId=${policy.policyId}">Status History</a>
    <a href="${pageContext.request.contextPath}/policyBonusStatement.do?policyNo=${policy.policyNo}">Bonus Statement</a>
    <a href="${pageContext.request.contextPath}/policyDocumentPrint.do?policyId=${policy.policyId}">Printable Policy Particulars</a>
</div>

<fieldset>
    <legend>Policy Master Particulars</legend>
    <table class="formTable">
        <tr>
            <td class="labelCell">Policy No / Proposal:</td>
            <td class="fieldCell"><strong><c:out value="${policy.policyNo}"/></strong> (<c:out value="${policy.proposalNo}"/>)</td>
            <td class="labelCell">Policyholder:</td>
            <td class="fieldCell"><a href="${pageContext.request.contextPath}/customerDetails.do?customerId=${policy.customerId}"><c:out value="${policy.customerNo}"/> - <c:out value="${policy.customerName}"/></a></td>
        </tr>
        <tr>
            <td class="labelCell">Product / Branch:</td>
            <td class="fieldCell"><c:out value="${policy.productName}"/> | <c:out value="${policy.branchName}"/></td>
            <td class="labelCell">Sum Assured:</td>
            <td class="fieldCell"><strong><c:out value="${policy.formattedSumAssured}"/></strong></td>
        </tr>
        <tr>
            <td class="labelCell">Term / PPT / Mode:</td>
            <td class="fieldCell"><c:out value="${policy.policyTermYears}"/> yrs / <c:out value="${policy.pptYears}"/> yrs | <c:out value="${policy.premiumFrequency}"/></td>
            <td class="labelCell">Rate Snapshot:</td>
            <td class="fieldCell"><c:out value="${policy.rateVersion}"/> (@ <c:out value="${policy.ratePerThousand}"/>/1000)</td>
        </tr>
        <tr>
            <td class="labelCell">Modal Premium:</td>
            <td class="fieldCell"><strong><c:out value="${policy.formattedModalPremium}"/></strong> (Base <c:out value="${policy.formattedBasePremium}"/> + Load <c:out value="${policy.formattedLoadingAmount}"/>)</td>
            <td class="labelCell">Accumulated Bonus:</td>
            <td class="fieldCell"><strong><c:out value="${vestedBonusTotal}"/></strong></td>
        </tr>
        <tr>
            <td class="labelCell">Commencement / Maturity:</td>
            <td class="fieldCell"><c:out value="${policy.formattedCommencementDate}"/> to <c:out value="${policy.formattedMaturityDate}"/></td>
            <td class="labelCell">Next Due / Paid Up To:</td>
            <td class="fieldCell"><c:out value="${policy.formattedNextDueDate}"/> | Paid Up To: <c:out value="${policy.formattedPaidUpToDate}"/></td>
        </tr>
    </table>
    <div class="buttonBar">
        <c:if test="${policy.status == 'IN_FORCE' || policy.status == 'PREMIUM_DUE' || policy.status == 'GRACE_PERIOD'}">
            <input type="button" value="Collect Premium" onclick="window.location='${pageContext.request.contextPath}/premiumCollection.do?policyNo=${policy.policyNo}';">
        </c:if>
        <c:if test="${policy.status == 'LAPSED'}">
            <input type="button" value="Apply for Revival" onclick="window.location='${pageContext.request.contextPath}/revivalApplication.do?policyNo=${policy.policyNo}';">
        </c:if>
        <input type="button" value="Premium History" class="btnSecondary" onclick="window.location='${pageContext.request.contextPath}/premiumHistory.do?policyNo=${policy.policyNo}';">
        <input type="button" value="Print Particulars" class="btnSecondary" onclick="window.location='${pageContext.request.contextPath}/policyDocumentPrint.do?policyId=${policy.policyId}';">
    </div>
</fieldset>

<fieldset>
    <legend>Nominee &amp; Appointee</legend>
    <table class="dataTable">
        <tr><th>Name</th><th>Relationship</th><th>DOB</th><th>Share %</th><th>Appointee</th><th>Active</th></tr>
        <c:forEach items="${nominees}" var="n">
            <tr>
                <td><c:out value="${n.nomineeName}"/></td>
                <td><c:out value="${n.relationship}"/></td>
                <td><c:out value="${n.formattedNomineeDob}"/></td>
                <td><c:out value="${n.sharePct}"/>%</td>
                <td><c:out value="${n.appointeeName}"/></td>
                <td><c:out value="${n.active ? 'ACTIVE' : 'HISTORICAL'}"/></td>
            </tr>
        </c:forEach>
    </table>
</fieldset>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
