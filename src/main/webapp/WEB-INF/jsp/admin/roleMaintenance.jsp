<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
<div class="breadcrumb"><a href="${pageContext.request.contextPath}/home.do">Home</a> &gt; Administration &gt; Roles</div>
<h1 class="pageTitle">Role Master Matrix</h1>
<table class="dataTable">
    <tr><th>Role ID</th><th>Role Code</th><th>Role Name</th><th>Permissions Description</th><th>Active</th></tr>
    <c:forEach items="${roles}" var="r">
        <tr>
            <td><c:out value="${r.roleId}"/></td>
            <td><strong><c:out value="${r.roleCode}"/></strong></td>
            <td><c:out value="${r.roleName}"/></td>
            <td><c:out value="${r.description}"/></td>
            <td><c:out value="${r.active ? 'YES' : 'NO'}"/></td>
        </tr>
    </c:forEach>
</table>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
