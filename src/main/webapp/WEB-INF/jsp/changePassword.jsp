<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
<div class="breadcrumb"><a href="${pageContext.request.contextPath}/home.do">Home</a> &gt; Change Password</div>
<h1 class="pageTitle">Change Employee Password</h1>
<c:if test="${requestScope.forcedNotice}">
    <div class="infoBox">First-time login or administrator reset detected: you must change your password before accessing other modules.</div>
</c:if>
<div class="legendNote"><span class="reqMark">*</span> Indicates mandatory field. Minimum 8 characters with letters and digits.</div>

<html:form action="/changePassword" method="post">
    <fieldset>
        <legend>Password Update</legend>
        <table class="formTable">
            <tr>
                <td class="labelCell"><span class="reqMark">*</span> Current Password:</td>
                <td class="fieldCell"><html:password property="currentPassword" redisplay="false"/></td>
                <td></td><td></td>
            </tr>
            <tr>
                <td class="labelCell"><span class="reqMark">*</span> New Password:</td>
                <td class="fieldCell"><html:password property="newPassword" redisplay="false"/></td>
                <td class="labelCell"><span class="reqMark">*</span> Confirm Password:</td>
                <td class="fieldCell"><html:password property="confirmPassword" redisplay="false"/></td>
            </tr>
        </table>
        <div class="buttonBar">
            <html:submit value="Update Password"/>
            <input type="button" value="Back" class="btnSecondary" onclick="window.location='${pageContext.request.contextPath}/home.do';">
        </div>
    </fieldset>
</html:form>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
