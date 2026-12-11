<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
<div class="breadcrumb noPrint"><a href="${pageContext.request.contextPath}/home.do">Home</a> &gt; Reports &gt; Claims Pending</div>
<h1 class="pageTitle">Pending Death Claims Control Report</h1>

<div class="buttonBar noPrint">
    <input type="button" value="Print View" onclick="printCurrentPage();">
    <input type="button" value="Export CSV" class="btnSecondary" onclick="window.location='${pageContext.request.contextPath}/claimsPendingReport.do?csv=1';">
</div>

<table class="dataTable">
    <tr><th>Claim No</th><th>Policy No</th><th>Claimant</th><th>Intimation Date</th><th>Date of Death</th><th>Status</th><th class="num">Provisional Benefit</th></tr>
    <c:choose>
        <c:when test="${empty reportRows}"><tr><td colspan="7">No pending claims found.</td></tr></c:when>
        <c:otherwise>
            <c:forEach items="${reportRows}" var="r">
                <tr>
                    <td><strong><c:out value="${r.col1}"/></strong></td>
                    <td><c:out value="${r.col2}"/></td>
                    <td><c:out value="${r.col3}"/></td>
                    <td><c:out value="${r.col4}"/></td>
                    <td><c:out value="${r.col5}"/></td>
                    <td><span class="badgeStatus"><c:out value="${r.col6}"/></span></td>
                    <td class="num"><c:out value="${r.formattedAmount1}"/></td>
                </tr>
            </c:forEach>
        </c:otherwise>
    </c:choose>
</table>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
