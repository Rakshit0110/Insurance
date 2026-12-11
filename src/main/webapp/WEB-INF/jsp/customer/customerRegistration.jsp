<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
<div class="breadcrumb"><a href="${pageContext.request.contextPath}/home.do">Home</a> &gt; Customer &gt; Register Customer</div>
<h1 class="pageTitle">Customer / Proposer Registration</h1>
<div class="legendNote"><span class="reqMark">*</span> Indicates mandatory field. Date format: <code>dd-MMM-yyyy</code> (e.g. 15-Jun-1975). Synthetic identity values only.</div>

<c:if test="${not empty potentialDuplicates}">
    <div class="errorBox">
        <strong>Potential Duplicate Customer Match(es) Found:</strong>
        <table class="dataTable">
            <tr><th>Customer No</th><th>Full Name</th><th>DOB</th><th>Phone</th><th>Action</th></tr>
            <c:forEach items="${potentialDuplicates}" var="d">
                <tr>
                    <td><c:out value="${d.customerNo}"/></td>
                    <td><c:out value="${d.fullName}"/></td>
                    <td><c:out value="${d.formattedDob}"/></td>
                    <td><c:out value="${d.phonePrimary}"/></td>
                    <td><a href="${pageContext.request.contextPath}/customerDetails.do?customerId=${d.customerId}">Use Existing</a></td>
                </tr>
            </c:forEach>
        </table>
    </div>
</c:if>

<html:form action="/customerRegistration" method="post">
    <fieldset>
        <legend>Personal &amp; Identity Particulars</legend>
        <table class="formTable">
            <tr>
                <td class="labelCell"><span class="reqMark">*</span> Full Name:</td>
                <td class="fieldCell"><html:text property="fullName" maxlength="120"/></td>
                <td class="labelCell"><span class="reqMark">*</span> Date of Birth:</td>
                <td class="fieldCell"><html:text property="dateOfBirth" maxlength="15"/></td>
            </tr>
            <tr>
                <td class="labelCell"><span class="reqMark">*</span> Gender:</td>
                <td class="fieldCell">
                    <html:select property="gender">
                        <html:option value="MALE">Male</html:option>
                        <html:option value="FEMALE">Female</html:option>
                        <html:option value="OTHER">Other</html:option>
                    </html:select>
                </td>
                <td class="labelCell"><span class="reqMark">*</span> Marital Status:</td>
                <td class="fieldCell">
                    <html:select property="maritalStatus">
                        <html:option value="SINGLE">Single</html:option>
                        <html:option value="MARRIED">Married</html:option>
                        <html:option value="WIDOWED">Widowed</html:option>
                    </html:select>
                </td>
            </tr>
            <tr>
                <td class="labelCell"><span class="reqMark">*</span> Occupation:</td>
                <td class="fieldCell"><html:text property="occupation" maxlength="80"/></td>
                <td class="labelCell">Employer / Business:</td>
                <td class="fieldCell"><html:text property="employerName" maxlength="120"/></td>
            </tr>
            <tr>
                <td class="labelCell">Annual Income (INR):</td>
                <td class="fieldCell"><html:text property="annualIncome" maxlength="16"/></td>
                <td class="labelCell"><span class="reqMark">*</span> Primary Phone:</td>
                <td class="fieldCell"><html:text property="phonePrimary" maxlength="20"/></td>
            </tr>
            <tr>
                <td class="labelCell">Email (Optional):</td>
                <td class="fieldCell"><html:text property="email" maxlength="120"/></td>
                <td class="labelCell"><span class="reqMark">*</span> ID Doc Type / Ref:</td>
                <td class="fieldCell">
                    <html:select property="idDocType" style="width:95px;">
                        <html:option value="SYNTHETIC_PAN">Synthetic PAN</html:option>
                        <html:option value="VOTER_ID_MOCK">Voter ID (Demo)</html:option>
                        <html:option value="PASSPORT_MOCK">Passport (Demo)</html:option>
                        <html:option value="DL_MOCK">Driving Lic (Demo)</html:option>
                    </html:select>
                    <html:text property="idDocRef" style="width:92px;" maxlength="40"/>
                </td>
            </tr>
        </table>
    </fieldset>

    <fieldset>
        <legend>Residential Address</legend>
        <table class="formTable">
            <tr>
                <td class="labelCell"><span class="reqMark">*</span> Address Line 1:</td>
                <td class="fieldCell"><html:text property="line1" maxlength="120"/></td>
                <td class="labelCell">Address Line 2:</td>
                <td class="fieldCell"><html:text property="line2" maxlength="120"/></td>
            </tr>
            <tr>
                <td class="labelCell"><span class="reqMark">*</span> City:</td>
                <td class="fieldCell"><html:text property="city" maxlength="60"/></td>
                <td class="labelCell"><span class="reqMark">*</span> State:</td>
                <td class="fieldCell"><html:text property="state" maxlength="60"/></td>
            </tr>
            <tr>
                <td class="labelCell"><span class="reqMark">*</span> PIN Code:</td>
                <td class="fieldCell"><html:text property="pinCode" maxlength="12"/></td>
                <td class="labelCell">Duplicate Override:</td>
                <td class="fieldCell">
                    <html:checkbox property="confirmDuplicate"/> Confirm authorized duplicate registration
                </td>
            </tr>
        </table>
    </fieldset>

    <div class="buttonBar">
        <html:submit value="Register Customer"/>
        <html:reset value="Reset" styleClass="btnSecondary"/>
        <input type="button" value="Back" class="btnSecondary" onclick="window.location='${pageContext.request.contextPath}/customerSearch.do';">
    </div>
</html:form>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
