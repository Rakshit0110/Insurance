<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
<div class="breadcrumb"><a href="${pageContext.request.contextPath}/home.do">Home</a> &gt; Proposal &gt; Nominee</div>
<h1 class="pageTitle">Proposal <c:out value="${proposal.proposalNo}"/> &mdash; Nominee &amp; Appointee</h1>
<%@ include file="/WEB-INF/jsp/proposal/proposalTabs.jspf" %>

<html:form action="/proposalNominee" method="post">
    <html:hidden property="proposalId"/>
    <fieldset>
        <legend>Nomination (Section 39)</legend>
        <table class="formTable">
            <tr>
                <td class="labelCell"><span class="reqMark">*</span> Nominee Full Name:</td>
                <td class="fieldCell"><html:text property="nomineeName"/></td>
                <td class="labelCell"><span class="reqMark">*</span> Relationship:</td>
                <td class="fieldCell">
                    <html:select property="relationship">
                        <html:option value="SPOUSE">SPOUSE</html:option>
                        <html:option value="SON">SON</html:option>
                        <html:option value="DAUGHTER">DAUGHTER</html:option>
                        <html:option value="MOTHER">MOTHER</html:option>
                        <html:option value="FATHER">FATHER</html:option>
                    </html:select>
                </td>
            </tr>
            <tr>
                <td class="labelCell">Nominee DOB (dd-MMM-yyyy):</td>
                <td class="fieldCell"><html:text property="nomineeDob"/></td>
                <td class="labelCell"><span class="reqMark">*</span> Share %:</td>
                <td class="fieldCell"><html:text property="sharePct"/></td>
            </tr>
            <tr>
                <td class="labelCell">Appointee Name (if minor):</td>
                <td class="fieldCell"><html:text property="appointeeName"/></td>
                <td class="labelCell">Appointee Relationship:</td>
                <td class="fieldCell"><html:text property="appointeeRel"/></td>
            </tr>
        </table>
        <div class="buttonBar">
            <html:submit value="Save Nominee"/>
            <input type="button" value="Back to Summary" class="btnSecondary" onclick="window.location='${pageContext.request.contextPath}/proposalSummary.do?proposalId=${proposal.proposalId}';">
        </div>
    </fieldset>
</html:form>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
