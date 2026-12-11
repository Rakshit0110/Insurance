<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
<div class="breadcrumb"><a href="${pageContext.request.contextPath}/home.do">Home</a> &gt; Administration &gt; User Maintenance</div>
<h1 class="pageTitle">Employee User Maintenance</h1>

<html:form action="/userMaintenance" method="post">
    <fieldset>
        <legend>Provision New Employee User</legend>
        <table class="formTable">
            <tr>
                <td class="labelCell"><span class="reqMark">*</span> Username:</td><td class="fieldCell"><html:text property="username"/></td>
                <td class="labelCell"><span class="reqMark">*</span> Full Name:</td><td class="fieldCell"><html:text property="fullName"/></td>
            </tr>
            <tr>
                <td class="labelCell"><span class="reqMark">*</span> Employee Code:</td><td class="fieldCell"><html:text property="employeeCode"/></td>
                <td class="labelCell"><span class="reqMark">*</span> Initial Password:</td><td class="fieldCell"><html:password property="initialPassword" redisplay="false"/></td>
            </tr>
            <tr>
                <td class="labelCell"><span class="reqMark">*</span> Branch:</td>
                <td class="fieldCell">
                    <html:select property="branchId">
                        <c:forEach items="${branches}" var="b"><html:option value="${b.branchId}">${b.branchCode} - ${b.branchName}</html:option></c:forEach>
                    </html:select>
                </td>
                <td class="labelCell"><span class="reqMark">*</span> Role:</td>
                <td class="fieldCell">
                    <html:select property="roleId">
                        <c:forEach items="${roles}" var="r"><html:option value="${r.roleId}">${r.roleName}</html:option></c:forEach>
                    </html:select>
                </td>
            </tr>
        </table>
        <div class="buttonBar"><html:submit value="Create User"/></div>
    </fieldset>
</html:form>

<fieldset>
    <legend>Employee Accounts</legend>
    <table class="dataTable">
        <tr><th>Username</th><th>Full Name</th><th>Emp Code</th><th>Branch</th><th>Role</th><th>Pwd Reset?</th><th>Status</th><th>Action</th></tr>
        <c:forEach items="${users}" var="u">
            <tr>
                <td><strong><c:out value="${u.username}"/></strong></td>
                <td><c:out value="${u.fullName}"/></td>
                <td><c:out value="${u.employeeCode}"/></td>
                <td><c:out value="${u.branchCode}"/></td>
                <td><c:out value="${u.roleName}"/></td>
                <td><c:out value="${u.forcePwdChange ? 'YES' : 'NO'}"/></td>
                <td><span class="badgeStatus"><c:out value="${u.active ? 'ACTIVE' : 'LOCKED/INACTIVE'}"/></span></td>
                <td>
                    <form action="${pageContext.request.contextPath}/userMaintenance.do" method="post" style="display:inline;">
                        <input type="hidden" name="cmd" value="toggle">
                        <input type="hidden" name="userId" value="${u.userId}">
                        <input type="hidden" name="active" value="${u.active ? '0' : '1'}">
                        <input type="submit" value="${u.active ? 'Deactivate' : 'Activate'}" class="btnSecondary">
                    </form>
                </td>
            </tr>
        </c:forEach>
    </table>
</fieldset>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
