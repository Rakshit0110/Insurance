<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
<div class="breadcrumb"><a href="${pageContext.request.contextPath}/home.do">Home</a> &gt; Premium &gt; Due Search</div>
<h1 class="pageTitle">Premium Due Installments Search</h1>

<html:form action="/premiumDueSearch" method="get">
    <fieldset>
        <legend>Filter Criteria</legend>
        <table class="formTable">
            <tr>
                <td class="labelCell">Policy No:</td>
                <td class="fieldCell"><html:text property="policyNo"/></td>
                <td class="labelCell">Installment Status:</td>
                <td class="fieldCell">
                    <html:select property="statusFilter">
                        <html:option value="">-- All Open (DUE / PART_PAID / OVERDUE) --</html:option>
                        <html:option value="DUE">DUE</html:option>
                        <html:option value="PART_PAID">PART_PAID</html:option>
                        <html:option value="OVERDUE">OVERDUE</html:option>
                    </html:select>
                </td>
            </tr>
        </table>
        <div class="buttonBar">
            <html:submit value="Search"/>
            <input type="button" value="Clear" class="btnSecondary" onclick="window.location='${pageContext.request.contextPath}/premiumDueSearch.do';">
        </div>
    </fieldset>
</html:form>

<table class="dataTable">
    <tr><th>Policy ID</th><th>Inst #</th><th>Due Date</th><th>Total Due</th><th>Paid</th><th>Balance Due</th><th>Status</th></tr>
    <c:choose>
        <c:when test="${empty dueInstallments}"><tr><td colspan="7">No open due installments found.</td></tr></c:when>
        <c:otherwise>
            <c:forEach items="${dueInstallments}" var="d">
                <tr>
                    <td><a href="${pageContext.request.contextPath}/policyDetails.do?policyId=${d.policyId}">Policy #<c:out value="${d.policyId}"/></a></td>
                    <td><c:out value="${d.installmentNo}"/></td>
                    <td><c:out value="${d.formattedDueDate}"/></td>
                    <td class="num"><c:out value="${d.formattedTotalDue}"/></td>
                    <td class="num"><c:out value="${d.formattedAmountPaid}"/></td>
                    <td class="num"><strong><c:out value="${d.formattedBalanceDue}"/></strong></td>
                    <td><span class="badgeStatus"><c:out value="${d.status}"/></span></td>
                </tr>
            </c:forEach>
        </c:otherwise>
    </c:choose>
</table>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
