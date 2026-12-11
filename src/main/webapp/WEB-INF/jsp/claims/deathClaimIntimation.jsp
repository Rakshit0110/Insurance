<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
<div class="breadcrumb"><a href="${pageContext.request.contextPath}/home.do">Home</a> &gt; Claims &gt; Death Claim Intimation</div>
<h1 class="pageTitle">Death Claim Intimation Registration</h1>
<div class="legendNote"><span class="reqMark">*</span> Indicates mandatory field. Date format: <code>dd-MMM-yyyy</code>. Simple demonstration claim rules apply.</div>

<form action="${pageContext.request.contextPath}/deathClaimIntimation.do" method="get">
    <fieldset>
        <legend>Step 1: Identify Policy &amp; Nominee</legend>
        <table class="formTable">
            <tr>
                <td class="labelCell">Policy No:</td>
                <td class="fieldCell"><input type="text" name="policyNo" value="<c:out value='${claimForm.policyNo}'/>"></td>
                <td colspan="2"><input type="submit" value="Load Policy &amp; Nominee"></td>
            </tr>
        </table>
    </fieldset>
</form>

<c:if test="${not empty policy}">
    <fieldset>
        <legend>Policy Snapshot: <c:out value="${policy.policyNo}"/> (<span class="badgeStatus"><c:out value="${policy.status}"/></span>)</legend>
        <table class="formTable">
            <tr>
                <td class="labelCell">Life Assured / Holder:</td><td class="fieldCell"><c:out value="${policy.customerName}"/></td>
                <td class="labelCell">Sum Assured:</td><td class="fieldCell"><strong><c:out value="${policy.formattedSumAssured}"/></strong></td>
            </tr>
            <tr>
                <td class="labelCell">Commencement Date:</td><td class="fieldCell"><c:out value="${policy.formattedCommencementDate}"/></td>
                <td class="labelCell">Active Nominee(s):</td>
                <td class="fieldCell">
                    <c:forEach items="${nominees}" var="n"><c:if test="${n.active}"><c:out value="${n.nomineeName}"/> (<c:out value="${n.relationship}"/>) </c:if></c:forEach>
                </td>
            </tr>
        </table>
    </fieldset>
</c:if>

<html:form action="/deathClaimIntimation" method="post">
    <fieldset>
        <legend>Step 2: Register Intimation</legend>
        <table class="formTable">
            <tr>
                <td class="labelCell"><span class="reqMark">*</span> Policy No:</td>
                <td class="fieldCell"><html:text property="policyNo"/></td>
                <td class="labelCell"><span class="reqMark">*</span> Date of Death:</td>
                <td class="fieldCell"><html:text property="dateOfDeath"/> (dd-MMM-yyyy)</td>
            </tr>
            <tr>
                <td class="labelCell"><span class="reqMark">*</span> Cause of Death:</td>
                <td class="fieldCell"><html:text property="causeOfDeath"/></td>
                <td class="labelCell"><span class="reqMark">*</span> Claimant Name:</td>
                <td class="fieldCell"><html:text property="claimantName"/></td>
            </tr>
            <tr>
                <td class="labelCell"><span class="reqMark">*</span> Claimant Relation:</td>
                <td class="fieldCell">
                    <html:select property="claimantRelation">
                        <html:option value="SPOUSE">SPOUSE</html:option>
                        <html:option value="SON">SON</html:option>
                        <html:option value="DAUGHTER">DAUGHTER</html:option>
                        <html:option value="MOTHER">MOTHER</html:option>
                        <html:option value="APPOINTEE">APPOINTEE</html:option>
                    </html:select>
                </td>
                <td class="labelCell"><span class="reqMark">*</span> Claimant Contact:</td>
                <td class="fieldCell"><html:text property="claimantContact"/></td>
            </tr>
        </table>
        <div class="buttonBar">
            <html:submit value="Register Death Claim Intimation" onclick="return confirmAction('Register death claim intimation?');"/>
        </div>
    </fieldset>
</html:form>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
