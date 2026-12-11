<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="http://struts.apache.org/tags-html" prefix="html" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE HTML PUBLIC "-//W3C//DTD HTML 4.01 Transitional//EN" "http://www.w3.org/TR/html4/loose.dtd">
<html>
<head>
    <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
    <title>BLAC LIPAS - Employee Login</title>
    <link rel="stylesheet" type="text/css" href="${pageContext.request.contextPath}/css/legacy.css">
</head>
<body>
<div id="loginBox">
    <div id="loginBoxHeader">
        BHARAT LIFE ASSURANCE COMPANY (BLAC)<br>
        <span style="font-size:11px; font-weight:normal; color:#D5DEE8;">Legacy Insurance Policy Administration System (LIPAS)</span>
    </div>
    <div style="padding: 12px;">
        <html:errors />
        <p class="instructionText">Authorized Branch &amp; Head Office Employees Only. Enter your Employee User ID and Password.</p>
        <html:form action="/login" method="post" focus="username">
            <fieldset>
                <legend>Employee Sign-On</legend>
                <table class="formTable">
                    <tr>
                        <td class="labelCell"><span class="reqMark">*</span> User ID:</td>
                        <td><html:text property="username" maxlength="40"/></td>
                    </tr>
                    <tr>
                        <td class="labelCell"><span class="reqMark">*</span> Password:</td>
                        <td><html:password property="password" maxlength="60" redisplay="false"/></td>
                    </tr>
                </table>
                <div class="buttonBar">
                    <html:submit value="Login"/>
                    <html:reset value="Clear" styleClass="btnSecondary"/>
                </div>
            </fieldset>
        </html:form>
        <div class="infoBox">
            <strong>Development Demo Accounts</strong> (Default password: <code>Lipas@2004</code>; change enforced on first login):<br>
            <code>clerk01</code> (Branch Clerk), <code>agentdesk01</code> (Agent Desk), <code>underwriter01</code> (Underwriter),
            <code>cashier01</code> (Cashier), <code>servicing01</code> (Servicing), <code>claims01</code> (Claims),
            <code>manager01</code> (Branch Manager), <code>admin01</code> (Sys Admin)
        </div>
    </div>
    <div id="statusFooter">
        BLAC Internal Operations &mdash; Training / Legacy Reconstruction Environment (Synthetic Data Only)
    </div>
</div>
</body>
</html>
