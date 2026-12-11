<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
<div class="breadcrumb"><a href="${pageContext.request.contextPath}/home.do">Home</a> &gt; Underwriting &gt; Decision</div>
<h1 class="pageTitle">Record Underwriting Decision: <c:out value="${proposal.proposalNo}"/></h1>

<fieldset>
    <legend>Read-Only Case Summary</legend>
    <table class="formTable">
        <tr>
            <td class="labelCell">Proposer:</td>
            <td class="fieldCell"><c:out value="${proposal.customerName}"/></td>
            <td class="labelCell">Sum Assured:</td>
            <td class="fieldCell"><strong><c:out value="${proposal.formattedSumAssured}"/></strong></td>
        </tr>
        <tr>
            <td class="labelCell">Current Status:</td>
            <td class="fieldCell"><span class="badgeStatus"><c:out value="${proposal.status}"/></span></td>
            <td class="labelCell">Base Modal Prem:</td>
            <td class="fieldCell"><c:out value="${proposal.formattedModalPremium}"/></td>
        </tr>
    </table>
</fieldset>

<html:form action="/underwritingDecision" method="post">
    <html:hidden property="proposalId"/>
    <fieldset>
        <legend>Underwriter Determination</legend>
        <table class="formTable">
            <tr>
                <td class="labelCell"><span class="reqMark">*</span> Decision Action:</td>
                <td class="fieldCell">
                    <html:select property="decisionType">
                        <html:option value="ACCEPTED_STANDARD">Accept at Standard Terms (READY_FOR_ISSUE)</html:option>
                        <html:option value="ACCEPTED_LOADED">Accept with Loading % (READY_FOR_ISSUE)</html:option>
                        <html:option value="UNDER_REVIEW">Keep Under Review</html:option>
                        <html:option value="ADDITIONAL_INFO_REQUIRED">Return for Additional Information</html:option>
                        <html:option value="DECLINED">Decline Proposal</html:option>
                    </html:select>
                </td>
                <td class="labelCell">Loading % (if loaded):</td>
                <td class="fieldCell"><html:text property="loadingPct"/></td>
            </tr>
            <tr>
                <td class="labelCell"><span class="reqMark">*</span> Decision Reason / Remarks:</td>
                <td colspan="3"><html:textarea property="decisionReason" rows="3"/></td>
            </tr>
        </table>
        <div class="buttonBar">
            <html:submit value="Confirm Decision" onclick="return confirmAction('Record this underwriting decision?');"/>
            <input type="button" value="Back to Review" class="btnSecondary" onclick="window.location='${pageContext.request.contextPath}/underwritingReview.do?proposalId=${proposal.proposalId}';">
        </div>
    </fieldset>
</html:form>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
