<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
<div class="breadcrumb"><a href="${pageContext.request.contextPath}/home.do">Home</a> &gt; Proposal &gt; Search Proposal</div>
<h1 class="pageTitle">Proposal Search</h1>

<html:form action="/proposalSearch" method="get">
    <fieldset>
        <legend>Search Criteria</legend>
        <table class="formTable">
            <tr>
                <td class="labelCell">Proposal No:</td>
                <td class="fieldCell"><html:text property="proposalNo"/></td>
                <td class="labelCell">Proposer Name:</td>
                <td class="fieldCell"><html:text property="customerName"/></td>
            </tr>
            <tr>
                <td class="labelCell">Status:</td>
                <td class="fieldCell">
                    <html:select property="status">
                        <html:option value="">-- All --</html:option>
                        <html:option value="DRAFT">DRAFT</html:option>
                        <html:option value="SUBMITTED">SUBMITTED</html:option>
                        <html:option value="UNDER_REVIEW">UNDER_REVIEW</html:option>
                        <html:option value="ADDITIONAL_INFO_REQUIRED">ADDITIONAL_INFO_REQUIRED</html:option>
                        <html:option value="READY_FOR_ISSUE">READY_FOR_ISSUE</html:option>
                        <html:option value="DECLINED">DECLINED</html:option>
                        <html:option value="ISSUED">ISSUED</html:option>
                    </html:select>
                </td>
                <td></td><td></td>
            </tr>
        </table>
        <div class="buttonBar">
            <html:submit value="Search"/>
            <input type="button" value="Clear" class="btnSecondary" onclick="window.location='${pageContext.request.contextPath}/proposalSearch.do';">
            <input type="button" value="New Proposal" onclick="window.location='${pageContext.request.contextPath}/proposalEntry.do';">
        </div>
    </fieldset>
</html:form>

<table class="dataTable">
    <tr>
        <th>Proposal No</th>
        <th>Proposer</th>
        <th>Product</th>
        <th>Sum Assured</th>
        <th>Modal Prem</th>
        <th>Date</th>
        <th>Status</th>
        <th>Action</th>
    </tr>
    <c:choose>
        <c:when test="${empty resultPage.items}"><tr><td colspan="8">No records found.</td></tr></c:when>
        <c:otherwise>
            <c:forEach items="${resultPage.items}" var="p">
                <tr>
                    <td><strong><c:out value="${p.proposalNo}"/></strong></td>
                    <td><c:out value="${p.customerName}"/></td>
                    <td><c:out value="${p.productCode}"/></td>
                    <td class="num"><c:out value="${p.formattedSumAssured}"/></td>
                    <td class="num"><c:out value="${p.formattedModalPremium}"/></td>
                    <td><c:out value="${p.formattedProposalDate}"/></td>
                    <td><span class="badgeStatus"><c:out value="${p.status}"/></span></td>
                    <td>
                        <a href="${pageContext.request.contextPath}/proposalSummary.do?proposalId=${p.proposalId}">View</a>
                        <c:if test="${p.status == 'READY_FOR_ISSUE'}">
                            | <a href="${pageContext.request.contextPath}/policyIssue.do?proposalId=${p.proposalId}">Issue Policy</a>
                        </c:if>
                    </td>
                </tr>
            </c:forEach>
        </c:otherwise>
    </c:choose>
</table>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
