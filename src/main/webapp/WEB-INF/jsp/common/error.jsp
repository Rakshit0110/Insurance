<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
<div class="breadcrumb">Home &gt; System Notice</div>
<h1 class="pageTitle"><c:out value="${requestScope.errorTitle}" default="Operation Notice"/></h1>
<div class="errorBox">
    <p><c:out value="${requestScope.errorMessage}" default="An error occurred while processing your request."/></p>
    <c:if test="${not empty requestScope.errorRefId}">
        <p><strong>Reference ID:</strong> <c:out value="${requestScope.errorRefId}"/></p>
    </c:if>
</div>
<div class="buttonBar">
    <input type="button" value="Back" class="btnSecondary" onclick="history.back();">
    <input type="button" value="Go to Home" onclick="window.location='${pageContext.request.contextPath}/home.do';">
</div>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
