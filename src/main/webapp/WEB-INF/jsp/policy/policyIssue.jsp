<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
<div class="breadcrumb"><a href="${pageContext.request.contextPath}/home.do">Home</a> &gt; Policy &gt; Issue Policy</div>
<h1 class="pageTitle">Policy Issuance Workbench</h1>
<p class="instructionText">Select an accepted proposal in <strong>READY_FOR_ISSUE</strong> status to snapshot product terms, generate the policy number, and build the premium schedule.</p>

<fieldset>
    <legend>Proposals Ready for Policy Issuance</legend>
    <table class="dataTable">
        <tr><th>Proposal No</th><th>Proposer</th><th>Product</th><th>Sum Assured</th><th>Modal Prem</th><th>Term / PPT</th><th>Action</th></tr>
        <c:choose>
            <c:when test="${empty readyProposals}"><tr><td colspan="7">No proposals currently awaiting issue.</td></tr></c:when>
            <c:otherwise>
                <c:forEach items="${readyProposals}" var="rp">
                    <tr>
                        <td><strong><c:out value="${rp.proposalNo}"/></strong></td>
                        <td><c:out value="${rp.customerName}"/></td>
                        <td><c:out value="${rp.productCode}"/></td>
                        <td class="num"><c:out value="${rp.formattedSumAssured}"/></td>
                        <td class="num"><c:out value="${rp.formattedModalPremium}"/></td>
                        <td><c:out value="${rp.policyTermYears}"/> / <c:out value="${rp.pptYears}"/> yrs</td>
                        <td><a href="${pageContext.request.contextPath}/policyIssue.do?proposalId=${rp.proposalId}">Select for Issue</a></td>
                    </tr>
                </c:forEach>
            </c:otherwise>
        </c:choose>
    </table>
</fieldset>

<c:if test="${not empty selectedProposal}">
    <html:form action="/policyIssue" method="post">
        <html:hidden property="proposalId"/>
        <fieldset>
            <legend>Confirm Policy Issuance: <c:out value="${selectedProposal.proposalNo}"/></legend>
            <table class="formTable">
                <tr>
                    <td class="labelCell">Proposer:</td>
                    <td class="fieldCell"><c:out value="${selectedProposal.customerName}"/></td>
                    <td class="labelCell">Product:</td>
                    <td class="fieldCell"><c:out value="${selectedProposal.productName}"/></td>
                </tr>
                <tr>
                    <td class="labelCell">Sum Assured:</td>
                    <td class="fieldCell"><strong><c:out value="${selectedProposal.formattedSumAssured}"/></strong></td>
                    <td class="labelCell">Modal Premium:</td>
                    <td class="fieldCell"><strong><c:out value="${selectedProposal.formattedModalPremium}"/></strong> (<c:out value="${selectedProposal.premiumFrequency}"/>)</td>
                </tr>
                <tr>
                    <td class="labelCell"><span class="reqMark">*</span> Commencement Date:</td>
                    <td class="fieldCell"><html:text property="commencementDate"/> (dd-MMM-yyyy)</td>
                    <td class="labelCell">Underwriting Remarks:</td>
                    <td class="fieldCell"><c:out value="${selectedProposal.decisionRemarks}"/></td>
                </tr>
            </table>
            <div class="buttonBar">
                <html:submit value="Issue Policy &amp; Generate Schedule" onclick="return confirmAction('Issue policy for proposal ${selectedProposal.proposalNo}?');"/>
            </div>
        </fieldset>
    </html:form>
</c:if>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
