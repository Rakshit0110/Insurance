<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
<div class="breadcrumb noPrint"><a href="${pageContext.request.contextPath}/home.do">Home</a> &gt; Reports &gt; Maturity Due</div>
<h1 class="pageTitle">Maturity Due Forecast Report</h1>

<html:form action="/maturityDueReport" method="get" styleClass="noPrint">
    <fieldset>
        <legend>Filter</legend>
        <table class="formTable">
            <tr>
                <td class="labelCell">Maturity Up To:</td>
                <td class="fieldCell"><html:text property="toDate"/> (dd-MMM-yyyy)</td>
                <td colspan="2"><html:submit value="Run Report"/> <input type="button" value="Print View" class="btnSecondary" onclick="printCurrentPage();"></td>
            </tr>
        </table>
    </fieldset>
</html:form>

<table class="dataTable">
    <tr><th>Policy No</th><th>Policyholder</th><th>Branch</th><th>Maturity Date</th><th>Status</th><th class="num">Sum Assured</th></tr>
    <c:choose>
        <c:when test="${empty reportRows}"><tr><td colspan="6">No records found.</td></tr></c:when>
        <c:otherwise>
            <c:forEach items="${reportRows}" var="r">
                <tr>
                    <td><strong><c:out value="${r.col1}"/></strong></td>
                    <td><c:out value="${r.col2}"/></td>
                    <td><c:out value="${r.col3}"/></td>
                    <td><c:out value="${r.col4}"/></td>
                    <td><span class="badgeStatus"><c:out value="${r.col5}"/></span></td>
                    <td class="num"><c:out value="${r.formattedAmount1}"/></td>
                </tr>
            </c:forEach>
        </c:otherwise>
    </c:choose>
</table>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
