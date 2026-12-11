<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
<div class="breadcrumb"><a href="${pageContext.request.contextPath}/home.do">Home</a> &gt; Administration &gt; Business Parameters</div>
<h1 class="pageTitle">Effective-Dated Business Parameters</h1>

<html:form action="/businessParameterMaintenance" method="post">
    <fieldset>
        <legend>Update Parameter (Effective-Dated &amp; Audited)</legend>
        <table class="formTable">
            <tr>
                <td class="labelCell"><span class="reqMark">*</span> Parameter Key:</td>
                <td class="fieldCell">
                    <html:select property="paramKey">
                        <html:option value="CURRENT_BUSINESS_DATE">CURRENT_BUSINESS_DATE</html:option>
                        <html:option value="MATURITY_LOOKAHEAD_DAYS">MATURITY_LOOKAHEAD_DAYS</html:option>
                        <html:option value="MAX_CASH_RECEIPT_AMT">MAX_CASH_RECEIPT_AMT</html:option>
                        <html:option value="DUPLICATE_MATCH_MODE">DUPLICATE_MATCH_MODE</html:option>
                    </html:select>
                </td>
                <td class="labelCell"><span class="reqMark">*</span> New Value:</td>
                <td class="fieldCell"><html:text property="paramValue"/></td>
            </tr>
        </table>
        <div class="buttonBar"><html:submit value="Save Parameter Update"/></div>
    </fieldset>
</html:form>

<table class="dataTable">
    <tr><th>Parameter Key</th><th>Current Value</th><th>Description</th><th>Effective From</th><th>Updated By</th></tr>
    <c:forEach items="${params}" var="p">
        <tr>
            <td><strong><c:out value="${p.paramKey}"/></strong></td>
            <td><strong><c:out value="${p.paramValue}"/></strong></td>
            <td><c:out value="${p.description}"/></td>
            <td><c:out value="${p.formattedEffectiveFrom}"/></td>
            <td><c:out value="${p.updatedBy}"/></td>
        </tr>
    </c:forEach>
</table>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
