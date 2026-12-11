<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
<div class="breadcrumb noPrint"><a href="${pageContext.request.contextPath}/home.do">Home</a> &gt; Reports &gt; Policy Portfolio</div>
<h1 class="pageTitle">Policy Portfolio Summary Report</h1>

<html:form action="/policyPortfolioReport" method="get" styleClass="noPrint">
    <fieldset>
        <legend>Filter</legend>
        <table class="formTable">
            <tr>
                <td class="labelCell">Product:</td>
                <td class="fieldCell">
                    <html:select property="productId">
                        <html:option value="0">-- All Products --</html:option>
                        <c:forEach items="${products}" var="pr"><html:option value="${pr.productId}">${pr.productCode}</html:option></c:forEach>
                    </html:select>
                </td>
                <td class="labelCell">Status:</td>
                <td class="fieldCell">
                    <html:select property="statusFilter">
                        <html:option value="">-- All --</html:option>
                        <html:option value="IN_FORCE">IN_FORCE</html:option>
                        <html:option value="LAPSED">LAPSED</html:option>
                        <html:option value="SURRENDERED">SURRENDERED</html:option>
                        <html:option value="MATURED">MATURED</html:option>
                        <html:option value="CLAIM_SETTLED">CLAIM_SETTLED</html:option>
                    </html:select>
                </td>
            </tr>
        </table>
        <div class="buttonBar"><html:submit value="Run Report"/> <input type="button" value="Print View" class="btnSecondary" onclick="printCurrentPage();"></div>
    </fieldset>
</html:form>

<table class="dataTable">
    <tr><th>Product Code</th><th>Policy Status</th><th class="num">Policy Count</th><th class="num">Total Sum Assured</th><th class="num">Total Modal Premium</th></tr>
    <c:forEach items="${reportRows}" var="r">
        <tr>
            <td><strong><c:out value="${r.col1}"/></strong></td>
            <td><span class="badgeStatus"><c:out value="${r.col2}"/></span></td>
            <td class="num"><c:out value="${r.count1}"/></td>
            <td class="num"><c:out value="${r.formattedAmount1}"/></td>
            <td class="num"><c:out value="${r.formattedAmount2}"/></td>
        </tr>
    </c:forEach>
</table>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
