<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
<div class="breadcrumb"><a href="${pageContext.request.contextPath}/home.do">Home</a> &gt; Proposal &gt; Document Checklist</div>
<h1 class="pageTitle">Proposal <c:out value="${proposal.proposalNo}"/> &mdash; Document Checklist</h1>
<%@ include file="/WEB-INF/jsp/proposal/proposalTabs.jspf" %>

<form action="${pageContext.request.contextPath}/proposalDocumentChecklist.do" method="post">
    <input type="hidden" name="proposalId" value="${proposal.proposalId}">
    <fieldset>
        <legend>Supporting Proposal Documents</legend>
        <table class="dataTable">
            <tr>
                <th>Code</th>
                <th>Document Name</th>
                <th>Mandatory</th>
                <th>Received</th>
                <th>Reference No</th>
                <th>Remarks</th>
                <th>Verified By</th>
            </tr>
            <c:forEach items="${documents}" var="d">
                <tr>
                    <td><c:out value="${d.docCode}"/></td>
                    <td><c:out value="${d.docName}"/></td>
                    <td><c:out value="${d.mandatory ? 'YES' : 'Optional'}"/></td>
                    <td><input type="checkbox" name="rec_${d.propDocId}" <c:if test="${d.received}">checked="checked"</c:if> /></td>
                    <td><input type="text" name="ref_${d.propDocId}" value="<c:out value='${d.referenceNo}'/>" style="width:120px;"></td>
                    <td><input type="text" name="rem_${d.propDocId}" value="<c:out value='${d.remarks}'/>" style="width:140px;"></td>
                    <td><c:out value="${d.verifiedBy}"/></td>
                </tr>
            </c:forEach>
        </table>
        <div class="buttonBar">
            <input type="submit" value="Save Document Checklist">
            <input type="button" value="Back to Summary" class="btnSecondary" onclick="window.location='${pageContext.request.contextPath}/proposalSummary.do?proposalId=${proposal.proposalId}';">
        </div>
    </fieldset>
</form>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
