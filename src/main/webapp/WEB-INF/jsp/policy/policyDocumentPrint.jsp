<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
<div class="breadcrumb noPrint"><a href="${pageContext.request.contextPath}/home.do">Home</a> &gt; Policy &gt; Printable Policy Particulars</div>

<div style="border: 2px solid #243B5A; padding: 14px; background: #FFFFFF;">
    <div style="text-align:center; border-bottom: 2px solid #243B5A; padding-bottom: 6px; margin-bottom: 10px;">
        <div style="font-size:16px; font-weight:bold; color:#243B5A;">BHARAT LIFE ASSURANCE COMPANY</div>
        <div style="font-size:12px;">POLICY SCHEDULE &amp; PARTICULARS (ILLUSTRATIVE TRAINING DOCUMENT)</div>
    </div>

    <table class="dataTable">
        <tr><th>Policy Number</th><td><strong><c:out value="${policy.policyNo}"/></strong></td><th>Proposal Reference</th><td><c:out value="${policy.proposalNo}"/></td></tr>
        <tr><th>Branch</th><td><c:out value="${policy.branchCode}"/> - <c:out value="${policy.branchName}"/></td><th>Policy Status</th><td><strong><c:out value="${policy.status}"/></strong></td></tr>
        <tr><th>Policyholder Name</th><td><c:out value="${customer.fullName}"/> (<c:out value="${customer.customerNo}"/>)</td><th>Date of Birth / Age</th><td><c:out value="${customer.formattedDob}"/> (<c:out value="${policy.entryAge}"/> yrs)</td></tr>
        <tr><th>Plan Name</th><td><c:out value="${policy.productName}"/></td><th>Sum Assured</th><td><strong><c:out value="${policy.formattedSumAssured}"/></strong></td></tr>
        <tr><th>Policy Term</th><td><c:out value="${policy.policyTermYears}"/> Years</td><th>Premium Paying Term</th><td><c:out value="${policy.pptYears}"/> Years</td></tr>
        <tr><th>Commencement Date</th><td><c:out value="${policy.formattedCommencementDate}"/></td><th>Maturity Date</th><td><c:out value="${policy.formattedMaturityDate}"/></td></tr>
        <tr><th>Premium Mode</th><td><c:out value="${policy.premiumFrequency}"/></td><th>Installment Premium</th><td><strong><c:out value="${policy.formattedModalPremium}"/></strong></td></tr>
        <tr><th>Tariff Rate Version</th><td><c:out value="${policy.rateVersion}"/></td><th>Issued By</th><td><c:out value="${policy.issuedBy}"/></td></tr>
    </table>

    <fieldset>
        <legend>Nominee Particulars</legend>
        <table class="dataTable">
            <tr><th>Nominee Name</th><th>Relationship</th><th>Share %</th><th>Appointee</th></tr>
            <c:forEach items="${nominees}" var="n">
                <c:if test="${n.active}">
                    <tr>
                        <td><c:out value="${n.nomineeName}"/></td>
                        <td><c:out value="${n.relationship}"/></td>
                        <td><c:out value="${n.sharePct}"/>%</td>
                        <td><c:out value="${n.appointeeName}"/></td>
                    </tr>
                </c:if>
            </c:forEach>
        </table>
    </fieldset>

    <p style="font-size:10px; color:#555555;">
        Note: Issued on synthetic data in LIPAS training reconstruction. Not a real insurance contract or regulatory quotation.
    </p>
</div>

<div class="buttonBar noPrint">
    <input type="button" value="Print Policy Schedule" onclick="printCurrentPage();">
    <input type="button" value="Back to Policy" class="btnSecondary" onclick="window.location='${pageContext.request.contextPath}/policyDetails.do?policyId=${policy.policyId}';">
</div>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
