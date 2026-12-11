<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
<div class="breadcrumb"><a href="${pageContext.request.contextPath}/home.do">Home</a> &gt; <a href="${pageContext.request.contextPath}/customerSearch.do">Customer Search</a> &gt; Customer Details</div>
<h1 class="pageTitle">Customer Profile: <c:out value="${customer.customerNo}"/></h1>

<fieldset>
    <legend>Customer Master Details</legend>
    <table class="formTable">
        <tr>
            <td class="labelCell">Customer No:</td>
            <td class="fieldCell"><strong><c:out value="${customer.customerNo}"/></strong></td>
            <td class="labelCell">Status:</td>
            <td class="fieldCell"><span class="badgeStatus"><c:out value="${customer.status}"/></span></td>
        </tr>
        <tr>
            <td class="labelCell">Full Name:</td>
            <td class="fieldCell"><c:out value="${customer.fullName}"/></td>
            <td class="labelCell">Date of Birth:</td>
            <td class="fieldCell"><c:out value="${customer.formattedDob}"/></td>
        </tr>
        <tr>
            <td class="labelCell">Gender / Marital:</td>
            <td class="fieldCell"><c:out value="${customer.gender}"/> / <c:out value="${customer.maritalStatus}"/></td>
            <td class="labelCell">Occupation:</td>
            <td class="fieldCell"><c:out value="${customer.occupation}"/></td>
        </tr>
        <tr>
            <td class="labelCell">Employer:</td>
            <td class="fieldCell"><c:out value="${customer.employerName}"/></td>
            <td class="labelCell">Annual Income:</td>
            <td class="fieldCell"><c:out value="${customer.formattedIncome}"/></td>
        </tr>
        <tr>
            <td class="labelCell">Phone / Email:</td>
            <td class="fieldCell"><c:out value="${customer.phonePrimary}"/> / <c:out value="${customer.email}"/></td>
            <td class="labelCell">Identity Ref:</td>
            <td class="fieldCell"><c:out value="${customer.idDocType}"/>: <c:out value="${customer.idDocRef}"/></td>
        </tr>
    </table>
    <div class="buttonBar">
        <input type="button" value="Edit Customer" onclick="window.location='${pageContext.request.contextPath}/customerEdit.do?customerId=${customer.customerId}';">
        <input type="button" value="Manage Addresses" onclick="window.location='${pageContext.request.contextPath}/customerAddress.do?customerId=${customer.customerId}';">
        <input type="button" value="New Proposal for Customer" onclick="window.location='${pageContext.request.contextPath}/proposalEntry.do?customerId=${customer.customerId}';">
        <input type="button" value="Back" class="btnSecondary" onclick="window.location='${pageContext.request.contextPath}/customerSearch.do';">
    </div>
</fieldset>

<fieldset>
    <legend>Address History</legend>
    <table class="dataTable">
        <tr><th>Type</th><th>Address</th><th>Current</th></tr>
        <c:forEach items="${addresses}" var="a">
            <tr>
                <td><c:out value="${a.addressType}"/></td>
                <td><c:out value="${a.singleLine}"/></td>
                <td><c:out value="${a.current ? 'YES' : 'Historical'}"/></td>
            </tr>
        </c:forEach>
    </table>
</fieldset>

<fieldset>
    <legend>Policies Held</legend>
    <table class="dataTable">
        <tr><th>Policy No</th><th>Product</th><th>Sum Assured</th><th>Modal Premium</th><th>Status</th><th>Action</th></tr>
        <c:choose>
            <c:when test="${empty policies}"><tr><td colspan="6">No issued policies linked to this customer.</td></tr></c:when>
            <c:otherwise>
                <c:forEach items="${policies}" var="p">
                    <tr>
                        <td><strong><c:out value="${p.policyNo}"/></strong></td>
                        <td><c:out value="${p.productName}"/></td>
                        <td class="num"><c:out value="${p.formattedSumAssured}"/></td>
                        <td class="num"><c:out value="${p.formattedModalPremium}"/></td>
                        <td><span class="badgeStatus"><c:out value="${p.status}"/></span></td>
                        <td><a href="${pageContext.request.contextPath}/policyDetails.do?policyId=${p.policyId}">View Policy</a></td>
                    </tr>
                </c:forEach>
            </c:otherwise>
        </c:choose>
    </table>
</fieldset>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
