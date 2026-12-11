<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
<div class="breadcrumb noPrint"><a href="${pageContext.request.contextPath}/home.do">Home</a> &gt; Reports &gt; Lapsed Policies</div>
<h1 class="pageTitle">Lapsed Policies Report</h1>

<html:form action="/lapsedPoliciesReport" method="get" styleClass="noPrint">
    <fieldset>
        <legend>Report Filters</legend>
        <table class="formTable">
            <tr>
                <td class="labelCell">Branch:</td>
                <td class="fieldCell">
                    <html:select property="branchId">
                        <html:option value="0">-- All Branches --</html:option>
                        <c:forEach items="${branches}" var="b"><html:option value="${b.branchId}">${b.branchCode} - ${b.branchName}</html:option></c:forEach>
                    </html:select>
                </td>
                <td colspan="2">
                    <html:submit value="Run Report"/>
                    <input type="button" value="Print View" class="btnSecondary" onclick="printCurrentPage();">
                </td>
            </tr>
        </table>
    </fieldset>
</html:form>

<table class="dataTable">
    <tr><th>Policy No</th><th>Policyholder</th><th>Branch</th><th>Lapse Date</th><th>Lapse Reason</th><th class="num">Sum Assured</th><th class="num">Modal Prem</th></tr>
    <c:choose>
        <c:when test="${empty reportRows}"><tr><td colspan="7">No records found.</td></tr></c:when>
        <c:otherwise>
            <c:forEach items="${reportRows}" var="r">
                <tr>
                    <td><strong><c:out value="${r.col1}"/></strong></td>
                    <td><c:out value="${r.col2}"/></td>
                    <td><c:out value="${r.col3}"/></td>
                    <td><c:out value="${r.col4}"/></td>
                    <td><c:out value="${r.col5}"/></td>
                    <td class="num"><c:out value="${r.formattedAmount1}"/></td>
                    <td class="num"><c:out value="${r.formattedAmount2}"/></td>
                </tr>
            </c:forEach>
        </c:otherwise>
    </c:choose>
</table>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
