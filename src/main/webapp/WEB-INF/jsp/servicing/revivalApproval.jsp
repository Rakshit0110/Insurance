<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
<div class="breadcrumb"><a href="${pageContext.request.contextPath}/home.do">Home</a> &gt; Policy Servicing &gt; Revival Approval</div>
<h1 class="pageTitle">Policy Revival Authorization</h1>

<fieldset>
    <legend>Revival Requests Pending Approval</legend>
    <table class="dataTable">
        <tr><th>Revival Ref</th><th>Policy No</th><th>Customer</th><th>Overdue</th><th>Total Due</th><th>UW Review?</th><th>Action</th></tr>
        <c:choose>
            <c:when test="${empty pendingRevivals}"><tr><td colspan="7">No revival requests pending approval.</td></tr></c:when>
            <c:otherwise>
                <c:forEach items="${pendingRevivals}" var="r">
                    <tr>
                        <td><strong><c:out value="${r.revivalRefNo}"/></strong></td>
                        <td><c:out value="${r.policyNo}"/></td>
                        <td><c:out value="${r.customerName}"/></td>
                        <td><c:out value="${r.overdueInstallments}"/> inst.</td>
                        <td class="num"><c:out value="${r.formattedTotalRevivalDue}"/></td>
                        <td><c:out value="${r.uwReviewRequired ? 'YES' : 'NO'}"/></td>
                        <td><a href="${pageContext.request.contextPath}/revivalApproval.do?revivalId=${r.revivalId}">Select</a></td>
                    </tr>
                </c:forEach>
            </c:otherwise>
        </c:choose>
    </table>
</fieldset>

<c:if test="${not empty selectedRevival}">
    <html:form action="/revivalApproval" method="post">
        <html:hidden property="revivalId"/>
        <fieldset>
            <legend>Approve / Reject Revival: <c:out value="${selectedRevival.revivalRefNo}"/></legend>
            <table class="formTable">
                <tr>
                    <td class="labelCell">Policy / Customer:</td><td class="fieldCell"><c:out value="${selectedRevival.policyNo}"/> - <c:out value="${selectedRevival.customerName}"/></td>
                    <td class="labelCell">Total Revival Due:</td><td class="fieldCell"><strong><c:out value="${selectedRevival.formattedTotalRevivalDue}"/></strong></td>
                </tr>
                <tr>
                    <td class="labelCell"><span class="reqMark">*</span> Decision:</td>
                    <td class="fieldCell">
                        <html:select property="decision">
                            <html:option value="APPROVE">APPROVE</html:option>
                            <html:option value="REJECT">REJECT</html:option>
                        </html:select>
                    </td>
                    <td class="labelCell"><span class="reqMark">*</span> Remarks:</td>
                    <td class="fieldCell"><html:text property="remarks"/></td>
                </tr>
            </table>
            <div class="buttonBar">
                <html:submit value="Submit Decision" onclick="return confirmAction('Record revival decision?');"/>
            </div>
        </fieldset>
    </html:form>
</c:if>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
