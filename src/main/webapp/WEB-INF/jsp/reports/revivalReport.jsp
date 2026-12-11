<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
<div class="breadcrumb noPrint"><a href="${pageContext.request.contextPath}/home.do">Home</a> &gt; Reports &gt; Revival Report</div>
<h1 class="pageTitle">Policy Revival Register Report</h1>

<html:form action="/revivalReport" method="get" styleClass="noPrint">
    <fieldset>
        <legend>Filter</legend>
        <table class="formTable">
            <tr>
                <td class="labelCell">Status:</td>
                <td class="fieldCell">
                    <html:select property="statusFilter">
                        <html:option value="">-- All --</html:option>
                        <html:option value="PENDING_APPROVAL">PENDING_APPROVAL</html:option>
                        <html:option value="APPROVED">APPROVED</html:option>
                        <html:option value="COMPLETED">COMPLETED</html:option>
                        <html:option value="REJECTED">REJECTED</html:option>
                    </html:select>
                </td>
                <td colspan="2"><html:submit value="Run Report"/> <input type="button" value="Print View" class="btnSecondary" onclick="printCurrentPage();"></td>
            </tr>
        </table>
    </fieldset>
</html:form>

<table class="dataTable">
    <tr><th>Revival Ref</th><th>Policy No</th><th>Policyholder</th><th>Request Date</th><th>Status</th><th class="num">Overdue Prem</th><th class="num">Total Due</th></tr>
    <c:choose>
        <c:when test="${empty reportRows}"><tr><td colspan="7">No records found.</td></tr></c:when>
        <c:otherwise>
            <c:forEach items="${reportRows}" var="r">
                <tr>
                    <td><strong><c:out value="${r.col1}"/></strong></td>
                    <td><c:out value="${r.col2}"/></td>
                    <td><c:out value="${r.col3}"/></td>
                    <td><c:out value="${r.col4}"/></td>
                    <td><span class="badgeStatus"><c:out value="${r.col5}"/></span></td>
                    <td class="num"><c:out value="${r.formattedAmount1}"/></td>
                    <td class="num"><c:out value="${r.formattedAmount2}"/></td>
                </tr>
            </c:forEach>
        </c:otherwise>
    </c:choose>
</table>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
