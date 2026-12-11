<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
<div class="breadcrumb"><a href="${pageContext.request.contextPath}/home.do">Home</a> &gt; Proposal &gt; Life Assured</div>
<h1 class="pageTitle">Proposal <c:out value="${proposal.proposalNo}"/> &mdash; Life Assured Details</h1>
<%@ include file="/WEB-INF/jsp/proposal/proposalTabs.jspf" %>

<html:form action="/proposalLifeAssured" method="post">
    <html:hidden property="proposalId"/>
    <fieldset>
        <legend>Insured Life Particulars</legend>
        <table class="formTable">
            <tr>
                <td class="labelCell"><span class="reqMark">*</span> Full Name:</td>
                <td class="fieldCell"><html:text property="laFullName"/></td>
                <td class="labelCell"><span class="reqMark">*</span> Date of Birth (dd-MMM-yyyy):</td>
                <td class="fieldCell"><html:text property="laDateOfBirth"/></td>
            </tr>
            <tr>
                <td class="labelCell"><span class="reqMark">*</span> Gender:</td>
                <td class="fieldCell">
                    <html:select property="laGender">
                        <html:option value="MALE">MALE</html:option>
                        <html:option value="FEMALE">FEMALE</html:option>
                        <html:option value="OTHER">OTHER</html:option>
                    </html:select>
                </td>
                <td class="labelCell"><span class="reqMark">*</span> Relation to Proposer:</td>
                <td class="fieldCell">
                    <html:select property="laRelationProposer">
                        <html:option value="SELF">SELF</html:option>
                        <html:option value="SPOUSE">SPOUSE</html:option>
                        <html:option value="CHILD">CHILD</html:option>
                    </html:select>
                </td>
            </tr>
            <tr>
                <td class="labelCell"><span class="reqMark">*</span> Occupation:</td>
                <td class="fieldCell"><html:text property="laOccupation"/></td>
                <td class="labelCell">Tobacco / Smoker:</td>
                <td class="fieldCell"><html:checkbox property="laSmoker"/> Yes</td>
            </tr>
            <tr>
                <td class="labelCell">Height (cm):</td>
                <td class="fieldCell"><html:text property="laHeightCm"/></td>
                <td class="labelCell">Weight (kg):</td>
                <td class="fieldCell"><html:text property="laWeightKg"/></td>
            </tr>
        </table>
        <div class="buttonBar">
            <html:submit value="Save Life Assured"/>
            <input type="button" value="Back to Summary" class="btnSecondary" onclick="window.location='${pageContext.request.contextPath}/proposalSummary.do?proposalId=${proposal.proposalId}';">
        </div>
    </fieldset>
</html:form>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
