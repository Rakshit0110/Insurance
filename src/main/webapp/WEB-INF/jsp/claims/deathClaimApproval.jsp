<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
<div class="breadcrumb"><a href="${pageContext.request.contextPath}/home.do">Home</a> &gt; Claims &gt; Approval</div>
<h1 class="pageTitle">Death Claim Authorization: <c:out value="${claim.claimNo}"/> (<span class="badgeStatus"><c:out value="${claim.status}"/></span>)</h1>

<div class="tabBar">
    <a href="${pageContext.request.contextPath}/deathClaimDocuments.do?claimId=${claim.claimId}">Documents</a>
    <a href="${pageContext.request.contextPath}/deathClaimAssessment.do?claimId=${claim.claimId}">Assessment</a>
    <a class="activeTab" href="${pageContext.request.contextPath}/deathClaimApproval.do?claimId=${claim.claimId}">Approval</a>
    <a href="${pageContext.request.contextPath}/deathClaimSettlement.do?claimId=${claim.claimId}">Settlement</a>
    <a href="${pageContext.request.contextPath}/claimHistory.do?claimId=${claim.claimId}">History</a>
</div>

<fieldset>
    <legend>Assessed Claim Summary</legend>
    <table class="formTable">
        <tr>
            <td class="labelCell">Policy / Claimant:</td><td class="fieldCell"><c:out value="${claim.policyNo}"/> &rarr; <c:out value="${claim.claimantName}"/></td>
            <td class="labelCell">Provisional / Deductions:</td><td class="fieldCell"><c:out value="${claim.formattedProvisionalBenefit}"/> - <c:out value="${claim.formattedDeductions}"/></td>
        </tr>
        <tr>
            <td class="labelCell">Contestability / Exclusion:</td>
            <td colspan="3">Contestable: <strong><c:out value="${claim.contestabilityFlag}"/></strong> | Exclusion: <strong><c:out value="${claim.exclusionFlag}"/></strong></td>
        </tr>
    </table>
</fieldset>

<html:form action="/deathClaimApproval" method="post">
    <html:hidden property="claimId"/>
    <fieldset>
        <legend>Branch Manager Decision</legend>
        <table class="formTable">
            <tr>
                <td class="labelCell"><span class="reqMark">*</span> Decision:</td>
                <td class="fieldCell">
                    <html:select property="decisionType">
                        <html:option value="APPROVED">APPROVE CLAIM</html:option>
                        <html:option value="INFO_REQUIRED">RETURN FOR ADDITIONAL INFO</html:option>
                        <html:option value="REJECTED">REJECT CLAIM</html:option>
                    </html:select>
                </td>
                <td class="labelCell">Approved Benefit (INR):</td>
                <td class="fieldCell"><html:text property="approvedBenefit"/></td>
            </tr>
            <tr>
                <td class="labelCell"><span class="reqMark">*</span> Decision Reason:</td>
                <td colspan="3"><html:textarea property="reason" rows="3"/></td>
            </tr>
        </table>
        <div class="buttonBar">
            <html:submit value="Record Claim Decision" onclick="return confirmAction('Confirm claim decision for ${claim.claimNo}?');"/>
        </div>
    </fieldset>
</html:form>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
