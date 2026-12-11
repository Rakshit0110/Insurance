<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
<div class="breadcrumb"><a href="${pageContext.request.contextPath}/home.do">Home</a> &gt; Claims &gt; Assessment</div>
<h1 class="pageTitle">Death Claim Assessment: <c:out value="${claim.claimNo}"/> (<span class="badgeStatus"><c:out value="${claim.status}"/></span>)</h1>

<div class="tabBar">
    <a href="${pageContext.request.contextPath}/deathClaimDocuments.do?claimId=${claim.claimId}">Documents</a>
    <a class="activeTab" href="${pageContext.request.contextPath}/deathClaimAssessment.do?claimId=${claim.claimId}">Assessment</a>
    <a href="${pageContext.request.contextPath}/deathClaimApproval.do?claimId=${claim.claimId}">Approval</a>
    <a href="${pageContext.request.contextPath}/deathClaimSettlement.do?claimId=${claim.claimId}">Settlement</a>
    <a href="${pageContext.request.contextPath}/claimHistory.do?claimId=${claim.claimId}">History</a>
</div>

<fieldset>
    <legend>Policy &amp; Benefit Formula Basis (<c:out value="${claim.formulaVersion}"/>)</legend>
    <table class="formTable">
        <tr>
            <td class="labelCell">Policy / Life Assured:</td><td class="fieldCell"><c:out value="${policy.policyNo}"/> - <c:out value="${claim.customerName}"/></td>
            <td class="labelCell">Sum Assured / Vested Bonus:</td><td class="fieldCell"><c:out value="${policy.formattedSumAssured}"/> + <c:out value="${vestedBonus}"/></td>
        </tr>
        <tr>
            <td class="labelCell">Date of Death / Cause:</td><td class="fieldCell"><c:out value="${claim.formattedDateOfDeath}"/> (<c:out value="${claim.causeOfDeath}"/>)</td>
            <td class="labelCell">Claimant:</td><td class="fieldCell"><c:out value="${claim.claimantName}"/> (<c:out value="${claim.claimantRelation}"/>)</td>
        </tr>
    </table>
</fieldset>

<html:form action="/deathClaimAssessment" method="post">
    <html:hidden property="claimId"/>
    <fieldset>
        <legend>Claims Officer Assessment</legend>
        <table class="formTable">
            <tr>
                <td class="labelCell"><span class="reqMark">*</span> Provisional Benefit (INR):</td>
                <td class="fieldCell"><html:text property="provisionalBenefit"/></td>
                <td class="labelCell">Deductions (INR):</td>
                <td class="fieldCell"><html:text property="deductions"/></td>
            </tr>
            <tr>
                <td class="labelCell">Contestability Check:</td>
                <td class="fieldCell"><html:checkbox property="contestabilityFlag"/> Early claim within contestability period</td>
                <td class="labelCell">Exclusion Applies:</td>
                <td class="fieldCell"><html:checkbox property="exclusionFlag"/> Policy exclusion triggered</td>
            </tr>
            <tr>
                <td class="labelCell">Assessment Notes:</td>
                <td colspan="3"><html:textarea property="reason" rows="3"/></td>
            </tr>
        </table>
        <div class="buttonBar">
            <html:submit value="Save Assessment"/>
            <input type="button" value="Proceed to Manager Approval" onclick="window.location='${pageContext.request.contextPath}/deathClaimApproval.do?claimId=${claim.claimId}';">
        </div>
    </fieldset>
</html:form>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
