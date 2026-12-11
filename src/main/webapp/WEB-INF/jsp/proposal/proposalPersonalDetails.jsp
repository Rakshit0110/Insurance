<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
<div class="breadcrumb"><a href="${pageContext.request.contextPath}/home.do">Home</a> &gt; Proposal &gt; Personal &amp; Income</div>
<h1 class="pageTitle">Proposal <c:out value="${proposal.proposalNo}"/> &mdash; Personal &amp; Income Declarations</h1>
<%@ include file="/WEB-INF/jsp/proposal/proposalTabs.jspf" %>

<html:form action="/proposalPersonalDetails" method="post">
    <html:hidden property="proposalId"/>
    <html:hidden property="productId"/>
    <html:hidden property="sumAssured"/>
    <html:hidden property="policyTermYears"/>
    <html:hidden property="pptYears"/>
    <html:hidden property="premiumFrequency"/>
    <fieldset>
        <legend>Proposer Financial &amp; Channel Declarations</legend>
        <table class="formTable">
            <tr>
                <td class="labelCell">Proposer:</td>
                <td class="fieldCell"><strong><c:out value="${proposal.customerNo}"/> - <c:out value="${proposal.customerName}"/></strong></td>
                <td class="labelCell">Agent:</td>
                <td class="fieldCell">
                    <html:select property="agentId">
                        <html:option value="0">-- Direct / Branch --</html:option>
                        <c:forEach items="${agents}" var="ag">
                            <html:option value="${ag.agentId}">${ag.agentCode} - ${ag.agentName}</html:option>
                        </c:forEach>
                    </html:select>
                </td>
            </tr>
            <tr>
                <td class="labelCell"><span class="reqMark">*</span> Occupation Declared:</td>
                <td class="fieldCell"><html:text property="occupationDecl"/></td>
                <td class="labelCell"><span class="reqMark">*</span> Declared Income (INR):</td>
                <td class="fieldCell"><html:text property="declaredIncome"/></td>
            </tr>
            <tr>
                <td class="labelCell">Existing Insurance Details:</td>
                <td colspan="3"><html:text property="existingInsurance" style="width:450px;"/></td>
            </tr>
        </table>
        <div class="buttonBar">
            <html:submit value="Save Declarations"/>
            <input type="button" value="Back to Summary" class="btnSecondary" onclick="window.location='${pageContext.request.contextPath}/proposalSummary.do?proposalId=${proposal.proposalId}';">
        </div>
    </fieldset>
</html:form>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
