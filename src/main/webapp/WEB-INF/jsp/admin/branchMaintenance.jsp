<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
<div class="breadcrumb"><a href="${pageContext.request.contextPath}/home.do">Home</a> &gt; Administration &gt; Branch Maintenance</div>
<h1 class="pageTitle">Branch Office Maintenance</h1>

<html:form action="/branchMaintenance" method="post">
    <fieldset>
        <legend>Register New Branch</legend>
        <table class="formTable">
            <tr>
                <td class="labelCell"><span class="reqMark">*</span> Branch Code:</td><td class="fieldCell"><html:text property="branchCode"/></td>
                <td class="labelCell"><span class="reqMark">*</span> Branch Name:</td><td class="fieldCell"><html:text property="branchName"/></td>
            </tr>
            <tr>
                <td class="labelCell">Region:</td><td class="fieldCell"><html:text property="regionName"/></td>
                <td class="labelCell"><span class="reqMark">*</span> City:</td><td class="fieldCell"><html:text property="city"/></td>
            </tr>
            <tr>
                <td class="labelCell"><span class="reqMark">*</span> State:</td><td class="fieldCell"><html:text property="state"/></td>
                <td class="labelCell">Phone:</td><td class="fieldCell"><html:text property="phone"/></td>
            </tr>
            <tr>
                <td class="labelCell">Address Line:</td><td colspan="3"><html:text property="addressLine" style="width:450px;"/></td>
            </tr>
        </table>
        <div class="buttonBar"><html:submit value="Add Branch"/></div>
    </fieldset>
</html:form>

<table class="dataTable">
    <tr><th>Code</th><th>Branch Name</th><th>Region</th><th>City / State</th><th>Phone</th><th>Active</th></tr>
    <c:forEach items="${branches}" var="b">
        <tr>
            <td><strong><c:out value="${b.branchCode}"/></strong></td>
            <td><c:out value="${b.branchName}"/></td>
            <td><c:out value="${b.regionName}"/></td>
            <td><c:out value="${b.city}"/>, <c:out value="${b.state}"/></td>
            <td><c:out value="${b.phone}"/></td>
            <td><c:out value="${b.active ? 'YES' : 'NO'}"/></td>
        </tr>
    </c:forEach>
</table>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
