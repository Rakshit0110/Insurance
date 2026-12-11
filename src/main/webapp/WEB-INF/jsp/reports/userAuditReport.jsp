<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
<div class="breadcrumb noPrint"><a href="${pageContext.request.contextPath}/home.do">Home</a> &gt; Reports &gt; User Audit Report</div>
<h1 class="pageTitle">User Activity &amp; Security Audit Summary</h1>

<html:form action="/userAuditReport" method="get" styleClass="noPrint">
    <fieldset>
        <legend>Filter</legend>
        <table class="formTable">
            <tr>
                <td class="labelCell">Username:</td>
                <td class="fieldCell"><html:text property="usernameFilter"/></td>
                <td colspan="2"><html:submit value="Run Report"/> <input type="button" value="Print View" class="btnSecondary" onclick="printCurrentPage();"></td>
            </tr>
        </table>
    </fieldset>
</html:form>

<table class="dataTable">
    <tr><th>Username</th><th>Event Type</th><th class="num">Event Count</th><th>Last Event Timestamp</th></tr>
    <c:forEach items="${reportRows}" var="r">
        <tr>
            <td><strong><c:out value="${r.col1}"/></strong></td>
            <td><span class="badgeStatus"><c:out value="${r.col2}"/></span></td>
            <td class="num"><c:out value="${r.count1}"/></td>
            <td><c:out value="${r.col3}"/></td>
        </tr>
    </c:forEach>
</table>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
