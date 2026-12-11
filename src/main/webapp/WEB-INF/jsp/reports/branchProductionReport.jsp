<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
<div class="breadcrumb noPrint"><a href="${pageContext.request.contextPath}/home.do">Home</a> &gt; Reports &gt; Branch Production</div>
<h1 class="pageTitle">Branch Production Summary Report</h1>

<div class="buttonBar noPrint">
    <input type="button" value="Print View" onclick="printCurrentPage();">
    <input type="button" value="Export CSV" class="btnSecondary" onclick="window.location='${pageContext.request.contextPath}/branchProductionReport.do?csv=1';">
</div>

<table class="dataTable">
    <tr><th>Branch Code</th><th>Branch Name</th><th class="num">Policies Issued</th><th class="num">Total Sum Assured</th><th class="num">Total Modal Premium</th></tr>
    <c:forEach items="${reportRows}" var="r">
        <tr>
            <td><strong><c:out value="${r.col1}"/></strong></td>
            <td><c:out value="${r.col2}"/></td>
            <td class="num"><c:out value="${r.count1}"/></td>
            <td class="num"><c:out value="${r.formattedAmount1}"/></td>
            <td class="num"><c:out value="${r.formattedAmount2}"/></td>
        </tr>
    </c:forEach>
</table>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
