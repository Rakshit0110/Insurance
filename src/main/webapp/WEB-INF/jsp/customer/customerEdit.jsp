<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
<div class="breadcrumb"><a href="${pageContext.request.contextPath}/home.do">Home</a> &gt; Customer &gt; Edit Customer</div>
<h1 class="pageTitle">Edit Customer: <c:out value="${customerForm.customerNo}"/></h1>
<div class="legendNote"><span class="reqMark">*</span> Indicates mandatory field. All changes are recorded in the customer audit log.</div>

<html:form action="/customerEdit" method="post">
    <html:hidden property="customerId"/>
    <html:hidden property="customerNo"/>
    <fieldset>
        <legend>Customer Details</legend>
        <table class="formTable">
            <tr>
                <td class="labelCell"><span class="reqMark">*</span> Full Name:</td>
                <td class="fieldCell"><html:text property="fullName"/></td>
                <td class="labelCell">Date of Birth:</td>
                <td class="fieldCell"><html:text property="dateOfBirth" readonly="true"/></td>
            </tr>
            <tr>
                <td class="labelCell"><span class="reqMark">*</span> Marital Status:</td>
                <td class="fieldCell">
                    <html:select property="maritalStatus">
                        <html:option value="SINGLE">Single</html:option>
                        <html:option value="MARRIED">Married</html:option>
                        <html:option value="WIDOWED">Widowed</html:option>
                    </html:select>
                </td>
                <td class="labelCell"><span class="reqMark">*</span> Occupation:</td>
                <td class="fieldCell"><html:text property="occupation"/></td>
            </tr>
            <tr>
                <td class="labelCell">Employer:</td>
                <td class="fieldCell"><html:text property="employerName"/></td>
                <td class="labelCell">Annual Income:</td>
                <td class="fieldCell"><html:text property="annualIncome"/></td>
            </tr>
            <tr>
                <td class="labelCell"><span class="reqMark">*</span> Primary Phone:</td>
                <td class="fieldCell"><html:text property="phonePrimary"/></td>
                <td class="labelCell">Email:</td>
                <td class="fieldCell"><html:text property="email"/></td>
            </tr>
            <tr>
                <td class="labelCell"><span class="reqMark">*</span> ID Doc Type / Ref:</td>
                <td class="fieldCell">
                    <html:select property="idDocType" style="width:95px;">
                        <html:option value="SYNTHETIC_PAN">Synthetic PAN</html:option>
                        <html:option value="VOTER_ID_MOCK">Voter ID (Demo)</html:option>
                        <html:option value="PASSPORT_MOCK">Passport (Demo)</html:option>
                        <html:option value="DL_MOCK">Driving Lic (Demo)</html:option>
                    </html:select>
                    <html:text property="idDocRef" style="width:92px;"/>
                </td>
                <td class="labelCell">Status:</td>
                <td class="fieldCell">
                    <html:select property="status">
                        <html:option value="ACTIVE">ACTIVE</html:option>
                        <html:option value="INACTIVE">INACTIVE</html:option>
                    </html:select>
                </td>
            </tr>
            <tr>
                <td class="labelCell"><span class="reqMark">*</span> Change Reason:</td>
                <td colspan="3"><html:text property="changeReason" style="width:450px;"/></td>
            </tr>
        </table>
        <div class="buttonBar">
            <html:submit value="Save Changes"/>
            <input type="button" value="Back" class="btnSecondary" onclick="window.location='${pageContext.request.contextPath}/customerDetails.do?customerId=${customerForm.customerId}';">
        </div>
    </fieldset>
</html:form>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
