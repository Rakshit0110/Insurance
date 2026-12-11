<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
<div class="breadcrumb"><a href="${pageContext.request.contextPath}/home.do">Home</a> &gt; Claims &gt; Settlement</div>
<h1 class="pageTitle">Death Claim Settlement: <c:out value="${claim.claimNo}"/> (<span class="badgeStatus"><c:out value="${claim.status}"/></span>)</h1>

<div class="tabBar">
    <a href="${pageContext.request.contextPath}/deathClaimDocuments.do?claimId=${claim.claimId}">Documents</a>
    <a href="${pageContext.request.contextPath}/deathClaimAssessment.do?claimId=${claim.claimId}">Assessment</a>
    <a href="${pageContext.request.contextPath}/deathClaimApproval.do?claimId=${claim.claimId}">Approval</a>
    <a class="activeTab" href="${pageContext.request.contextPath}/deathClaimSettlement.do?claimId=${claim.claimId}">Settlement</a>
    <a href="${pageContext.request.contextPath}/claimHistory.do?claimId=${claim.claimId}">History</a>
</div>

<fieldset>
    <legend>Approved Benefit Payable</legend>
    <table class="formTable">
        <tr>
            <td class="labelCell">Payee (Verified Claimant):</td><td class="fieldCell"><strong><c:out value="${claim.claimantName}"/></strong></td>
            <td class="labelCell">Approved Benefit:</td><td class="fieldCell"><strong><c:out value="${claim.formattedApprovedBenefit}"/></strong></td>
        </tr>
    </table>
</fieldset>

<c:if test="${claim.status == 'APPROVED'}">
    <html:form action="/deathClaimSettlement" method="post">
        <html:hidden property="claimId"/>
        <fieldset>
            <legend>Disbursement Details</legend>
            <table class="formTable">
                <tr>
                    <td class="labelCell"><span class="reqMark">*</span> Payment Mode:</td>
                    <td class="fieldCell">
                        <html:select property="paymentMode">
                            <html:option value="CHEQUE">CHEQUE</html:option>
                            <html:option value="DEMAND_DRAFT">DEMAND_DRAFT</html:option>
                            <html:option value="NEFT_MOCK">BANK TRANSFER (MOCK)</html:option>
                        </html:select>
                    </td>
                    <td class="labelCell"><span class="reqMark">*</span> Instrument / Ref No:</td>
                    <td class="fieldCell"><html:text property="instrumentRef"/></td>
                </tr>
            </table>
            <div class="buttonBar">
                <html:submit value="Post Claim Settlement &amp; Close Policy" onclick="return confirmAction('Settle claim ${claim.claimNo} and mark policy CLAIM_SETTLED?');"/>
            </div>
        </fieldset>
    </html:form>
</c:if>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
