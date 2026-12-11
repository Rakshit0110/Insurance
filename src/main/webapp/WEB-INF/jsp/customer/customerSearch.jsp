<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
<div class="breadcrumb"><a href="${pageContext.request.contextPath}/home.do">Home</a> &gt; Customer &gt; Search Customer</div>
<h1 class="pageTitle">Customer / Proposer Search</h1>
<p class="instructionText">Search existing customers by Customer No, Full Name, or Primary Phone. Click Register New Customer if not found.</p>

<html:form action="/customerSearch" method="get">
    <fieldset>
        <legend>Search Criteria</legend>
        <table class="formTable">
            <tr>
                <td class="labelCell">Customer No:</td>
                <td class="fieldCell"><html:text property="customerNo"/></td>
                <td class="labelCell">Full Name:</td>
                <td class="fieldCell"><html:text property="fullName"/></td>
            </tr>
            <tr>
                <td class="labelCell">Primary Phone:</td>
                <td class="fieldCell"><html:text property="phonePrimary"/></td>
                <td></td><td></td>
            </tr>
        </table>
        <div class="buttonBar">
            <html:submit value="Search"/>
            <input type="button" value="Clear" class="btnSecondary" onclick="window.location='${pageContext.request.contextPath}/customerSearch.do';">
            <input type="button" value="Register Customer" onclick="window.location='${pageContext.request.contextPath}/customerRegistration.do';">
        </div>
    </fieldset>
</html:form>

<table class="dataTable">
    <tr>
        <th>Customer No</th>
        <th>Full Name</th>
        <th>Date of Birth</th>
        <th>Phone</th>
        <th>Occupation</th>
        <th>Status</th>
        <th>Actions</th>
    </tr>
    <c:choose>
        <c:when test="${empty resultPage.items}">
            <tr><td colspan="7">No records found.</td></tr>
        </c:when>
        <c:otherwise>
            <c:forEach items="${resultPage.items}" var="c">
                <tr>
                    <td><strong><c:out value="${c.customerNo}"/></strong></td>
                    <td><c:out value="${c.fullName}"/></td>
                    <td><c:out value="${c.formattedDob}"/></td>
                    <td><c:out value="${c.phonePrimary}"/></td>
                    <td><c:out value="${c.occupation}"/></td>
                    <td><span class="badgeStatus"><c:out value="${c.status}"/></span></td>
                    <td>
                        <a href="${pageContext.request.contextPath}/customerDetails.do?customerId=${c.customerId}">View</a> |
                        <a href="${pageContext.request.contextPath}/proposalEntry.do?customerId=${c.customerId}">New Proposal</a>
                    </td>
                </tr>
            </c:forEach>
        </c:otherwise>
    </c:choose>
</table>

<div class="paginationBar">
    Page <c:out value="${resultPage.page}"/> of <c:out value="${resultPage.totalPages}"/>
    (Total: <c:out value="${resultPage.totalCount}"/>)
    <c:if test="${resultPage.hasPrevious}">
        | <a href="${pageContext.request.contextPath}/customerSearch.do?page=${resultPage.page - 1}">Previous</a>
    </c:if>
    <c:if test="${resultPage.hasNext}">
        | <a href="${pageContext.request.contextPath}/customerSearch.do?page=${resultPage.page + 1}">Next</a>
    </c:if>
</div>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
