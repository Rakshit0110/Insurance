<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
<div class="breadcrumb"><a href="${pageContext.request.contextPath}/home.do">Home</a> &gt; Administration &gt; Audit Log</div>
<h1 class="pageTitle">System &amp; Financial Audit Trail</h1>

<html:form action="/auditLog" method="get">
    <fieldset>
        <legend>Filter Audit Trail</legend>
        <table class="formTable">
            <tr>
                <td class="labelCell">Event Type:</td>
                <td class="fieldCell">
                    <html:select property="eventType">
                        <html:option value="">-- All --</html:option>
                        <html:option value="LOGIN_OK">LOGIN_OK</html:option>
                        <html:option value="LOGIN_FAIL">LOGIN_FAIL</html:option>
                        <html:option value="AUTHZ_FAIL">AUTHZ_FAIL</html:option>
                        <html:option value="CREATE">CREATE</html:option>
                        <html:option value="UPDATE">UPDATE</html:option>
                        <html:option value="STATUS_CHANGE">STATUS_CHANGE</html:option>
                        <html:option value="FINANCIAL_POST">FINANCIAL_POST</html:option>
                        <html:option value="REVERSAL">REVERSAL</html:option>
                        <html:option value="CONFIG_CHANGE">CONFIG_CHANGE</html:option>
                    </html:select>
                </td>
                <td class="labelCell">Username:</td><td class="fieldCell"><html:text property="username"/></td>
            </tr>
            <tr>
                <td class="labelCell">Business Ref:</td><td class="fieldCell"><html:text property="businessRef"/></td>
                <td colspan="2"><html:submit value="Search Audit Trail"/></td>
            </tr>
        </table>
    </fieldset>
</html:form>

<table class="dataTable">
    <tr><th>ID</th><th>Event</th><th>Entity</th><th>Business Ref</th><th>Old Value</th><th>New Value</th><th>Reason</th><th>User</th><th>Timestamp</th></tr>
    <c:forEach items="${resultPage.items}" var="a">
        <tr>
            <td><c:out value="${a.auditId}"/></td>
            <td><span class="badgeStatus"><c:out value="${a.eventType}"/></span></td>
            <td><c:out value="${a.entityName}"/></td>
            <td><strong><c:out value="${a.businessRef}"/></strong></td>
            <td><c:out value="${a.oldValue}"/></td>
            <td><c:out value="${a.newValue}"/></td>
            <td><c:out value="${a.changeReason}"/></td>
            <td><c:out value="${a.username}"/></td>
            <td><c:out value="${a.eventAt}"/></td>
        </tr>
    </c:forEach>
</table>
<div class="paginationBar">
    Page <c:out value="${resultPage.page}"/> of <c:out value="${resultPage.totalPages}"/>
    <c:if test="${resultPage.hasPrevious}"> | <a href="${pageContext.request.contextPath}/auditLog.do?page=${resultPage.page - 1}">Previous</a></c:if>
    <c:if test="${resultPage.hasNext}"> | <a href="${pageContext.request.contextPath}/auditLog.do?page=${resultPage.page + 1}">Next</a></c:if>
</div>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
