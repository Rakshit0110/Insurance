<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
<div class="breadcrumb"><a href="${pageContext.request.contextPath}/home.do">Home</a> &gt; Policy Servicing &gt; Address / Nominee Change</div>
<h1 class="pageTitle">Policy Servicing: Nominee &amp; Address Change</h1>

<form action="${pageContext.request.contextPath}/addressNomineeChange.do" method="get">
    <fieldset>
        <legend>Lookup Policy</legend>
        <table class="formTable">
            <tr>
                <td class="labelCell">Policy No:</td>
                <td class="fieldCell"><input type="text" name="policyNo" value="<c:out value='${policyForm.policyNo}'/>"></td>
                <td colspan="2"><input type="submit" value="Load Policy"></td>
            </tr>
        </table>
    </fieldset>
</form>

<c:if test="${not empty policy}">
    <fieldset>
        <legend>Customer Address Maintenance</legend>
        <p>Policyholder: <strong><c:out value="${policy.customerNo}"/> - <c:out value="${policy.customerName}"/></strong>
        &nbsp;|&nbsp; <a href="${pageContext.request.contextPath}/customerAddress.do?customerId=${policy.customerId}">Open Customer Address Maintenance Screen</a></p>
    </fieldset>

    <fieldset>
        <legend>Current &amp; Historical Nominees for <c:out value="${policy.policyNo}"/></legend>
        <table class="dataTable">
            <tr><th>Nominee Name</th><th>Relationship</th><th>DOB</th><th>Share %</th><th>Appointee</th><th>Status</th></tr>
            <c:forEach items="${nominees}" var="n">
                <tr>
                    <td><c:out value="${n.nomineeName}"/></td>
                    <td><c:out value="${n.relationship}"/></td>
                    <td><c:out value="${n.formattedNomineeDob}"/></td>
                    <td><c:out value="${n.sharePct}"/>%</td>
                    <td><c:out value="${n.appointeeName}"/></td>
                    <td><c:out value="${n.active ? 'ACTIVE' : 'HISTORICAL'}"/></td>
                </tr>
            </c:forEach>
        </table>
    </fieldset>

    <html:form action="/addressNomineeChange" method="post">
        <input type="hidden" name="cmd" value="saveNominee">
        <html:hidden property="policyNo"/>
        <fieldset>
            <legend>Register Nominee Endorsement</legend>
            <table class="formTable">
                <tr>
                    <td class="labelCell"><span class="reqMark">*</span> New Nominee Name:</td>
                    <td class="fieldCell"><html:text property="nomineeName"/></td>
                    <td class="labelCell"><span class="reqMark">*</span> Relationship:</td>
                    <td class="fieldCell">
                        <html:select property="relationship">
                            <html:option value="SPOUSE">SPOUSE</html:option>
                            <html:option value="SON">SON</html:option>
                            <html:option value="DAUGHTER">DAUGHTER</html:option>
                            <html:option value="MOTHER">MOTHER</html:option>
                            <html:option value="FATHER">FATHER</html:option>
                        </html:select>
                    </td>
                </tr>
                <tr>
                    <td class="labelCell">Nominee DOB (dd-MMM-yyyy):</td>
                    <td class="fieldCell"><html:text property="nomineeDob"/></td>
                    <td class="labelCell">Share %:</td>
                    <td class="fieldCell"><html:text property="sharePct"/></td>
                </tr>
                <tr>
                    <td class="labelCell">Appointee Name:</td>
                    <td class="fieldCell"><html:text property="appointeeName"/></td>
                    <td class="labelCell"><span class="reqMark">*</span> Endorsement Reason:</td>
                    <td class="fieldCell"><html:text property="servicingReason"/></td>
                </tr>
            </table>
            <div class="buttonBar">
                <html:submit value="Save Nominee Change" onclick="return confirmAction('Update nominee on policy ${policy.policyNo}?');"/>
            </div>
        </fieldset>
    </html:form>
</c:if>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
