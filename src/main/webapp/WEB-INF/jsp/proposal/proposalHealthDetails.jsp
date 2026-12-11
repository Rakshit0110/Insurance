<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
<div class="breadcrumb"><a href="${pageContext.request.contextPath}/home.do">Home</a> &gt; Proposal &gt; Health Declaration</div>
<h1 class="pageTitle">Proposal <c:out value="${proposal.proposalNo}"/> &mdash; Health &amp; Medical Declaration</h1>
<%@ include file="/WEB-INF/jsp/proposal/proposalTabs.jspf" %>

<html:form action="/proposalHealthDetails" method="post">
    <html:hidden property="proposalId"/>
    <fieldset>
        <legend>Medical History Questions</legend>
        <table class="formTable">
            <tr>
                <td class="labelCell">Currently in Good Health?</td>
                <td class="fieldCell"><html:checkbox property="goodHealth"/> Yes, life assured is in sound health</td>
                <td class="labelCell">Hospitalized in last 5 years?</td>
                <td class="fieldCell"><html:checkbox property="hospitalized5y"/> Yes</td>
            </tr>
            <tr>
                <td class="labelCell">Any Chronic Ailment?</td>
                <td class="fieldCell"><html:checkbox property="chronicAilment"/> Yes (Diabetes / Cardiac / Renal etc.)</td>
                <td class="labelCell">Family History Note:</td>
                <td class="fieldCell"><html:text property="familyHistoryNote"/></td>
            </tr>
            <tr>
                <td class="labelCell">Medical Remarks:</td>
                <td colspan="3"><html:textarea property="healthRemarks" rows="3"/></td>
            </tr>
        </table>
        <div class="buttonBar">
            <html:submit value="Save Health Declaration"/>
            <input type="button" value="Back to Summary" class="btnSecondary" onclick="window.location='${pageContext.request.contextPath}/proposalSummary.do?proposalId=${proposal.proposalId}';">
        </div>
    </fieldset>
</html:form>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
