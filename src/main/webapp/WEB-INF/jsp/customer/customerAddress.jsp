<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
<div class="breadcrumb"><a href="${pageContext.request.contextPath}/home.do">Home</a> &gt; Customer &gt; Address Maintenance</div>
<h1 class="pageTitle">Customer Address Maintenance: <c:out value="${customer.customerNo}"/> - <c:out value="${customer.fullName}"/></h1>

<fieldset>
    <legend>Recorded Addresses</legend>
    <table class="dataTable">
        <tr><th>Type</th><th>Address</th><th>Current?</th></tr>
        <c:forEach items="${addresses}" var="a">
            <tr>
                <td><c:out value="${a.addressType}"/></td>
                <td><c:out value="${a.singleLine}"/></td>
                <td><c:out value="${a.current ? 'CURRENT' : 'ARCHIVED'}"/></td>
            </tr>
        </c:forEach>
    </table>
</fieldset>

<html:form action="/customerAddress" method="post">
    <html:hidden property="customerId"/>
    <fieldset>
        <legend>Add / Update Current Address</legend>
        <table class="formTable">
            <tr>
                <td class="labelCell"><span class="reqMark">*</span> Address Type:</td>
                <td class="fieldCell">
                    <html:select property="addressType">
                        <html:option value="RESIDENTIAL">RESIDENTIAL</html:option>
                        <html:option value="CORRESPONDENCE">CORRESPONDENCE</html:option>
                    </html:select>
                </td>
                <td class="labelCell">Change Reason:</td>
                <td class="fieldCell"><html:text property="changeReason"/></td>
            </tr>
            <tr>
                <td class="labelCell"><span class="reqMark">*</span> Line 1:</td>
                <td class="fieldCell"><html:text property="line1"/></td>
                <td class="labelCell">Line 2:</td>
                <td class="fieldCell"><html:text property="line2"/></td>
            </tr>
            <tr>
                <td class="labelCell"><span class="reqMark">*</span> City:</td>
                <td class="fieldCell"><html:text property="city"/></td>
                <td class="labelCell"><span class="reqMark">*</span> State:</td>
                <td class="fieldCell"><html:text property="state"/></td>
            </tr>
            <tr>
                <td class="labelCell"><span class="reqMark">*</span> PIN Code:</td>
                <td class="fieldCell"><html:text property="pinCode"/></td>
                <td></td><td></td>
            </tr>
        </table>
        <div class="buttonBar">
            <html:submit value="Save Address"/>
            <input type="button" value="Back to Profile" class="btnSecondary" onclick="window.location='${pageContext.request.contextPath}/customerDetails.do?customerId=${customer.customerId}';">
        </div>
    </fieldset>
</html:form>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
