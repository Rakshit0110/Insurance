<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
<div class="breadcrumb"><a href="${pageContext.request.contextPath}/home.do">Home</a> &gt; Proposal &gt; Plan Details</div>
<h1 class="pageTitle">Proposal <c:out value="${proposal.proposalNo}"/> &mdash; Plan &amp; Coverage Details</h1>
<%@ include file="/WEB-INF/jsp/proposal/proposalTabs.jspf" %>

<html:form action="/proposalPlanDetails" method="post">
    <html:hidden property="proposalId"/>
    <html:hidden property="agentId"/>
    <html:hidden property="occupationDecl"/>
    <html:hidden property="declaredIncome"/>
    <html:hidden property="existingInsurance"/>
    <fieldset>
        <legend>Plan Configuration</legend>
        <table class="formTable">
            <tr>
                <td class="labelCell"><span class="reqMark">*</span> Product:</td>
                <td class="fieldCell">
                    <html:select property="productId">
                        <c:forEach items="${products}" var="pr">
                            <html:option value="${pr.productId}">${pr.productCode} - ${pr.productName}</html:option>
                        </c:forEach>
                    </html:select>
                </td>
                <td class="labelCell"><span class="reqMark">*</span> Sum Assured (INR):</td>
                <td class="fieldCell"><html:text property="sumAssured"/></td>
            </tr>
            <tr>
                <td class="labelCell"><span class="reqMark">*</span> Policy Term (Years):</td>
                <td class="fieldCell"><html:text property="policyTermYears"/></td>
                <td class="labelCell"><span class="reqMark">*</span> PPT (Years):</td>
                <td class="fieldCell"><html:text property="pptYears"/></td>
            </tr>
            <tr>
                <td class="labelCell"><span class="reqMark">*</span> Premium Frequency:</td>
                <td class="fieldCell">
                    <html:select property="premiumFrequency">
                        <html:option value="ANNUAL">ANNUAL</html:option>
                        <html:option value="HALF_YEARLY">HALF_YEARLY</html:option>
                        <html:option value="QUARTERLY">QUARTERLY</html:option>
                        <html:option value="MONTHLY">MONTHLY</html:option>
                    </html:select>
                </td>
                <td></td><td></td>
            </tr>
        </table>
        <div class="buttonBar">
            <html:submit value="Recalculate &amp; Save Plan"/>
            <input type="button" value="Back to Summary" class="btnSecondary" onclick="window.location='${pageContext.request.contextPath}/proposalSummary.do?proposalId=${proposal.proposalId}';">
        </div>
    </fieldset>
</html:form>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
