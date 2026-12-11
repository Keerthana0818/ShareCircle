<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Something Went Wrong – ShareCircle" scope="request"/>
<%@ include file="/WEB-INF/jsp/fragments/header.jspf" %>

<div class="container" style="margin-top: 2.5rem;">
    <div class="empty-state" style="max-width: 620px; margin: 0 auto;">
        <h1 style="font-size: 1.75rem; color: var(--green-800);">Unable to Complete Request</h1>
        <p style="margin: 0.75rem 0 1.4rem;">
            The requested page could not be found or an unexpected server error occurred.
            <c:if test="${not empty requestScope['jakarta.servlet.error.status_code']}">
                (Status <c:out value="${requestScope['jakarta.servlet.error.status_code']}"/>)
            </c:if>
        </p>
        <div style="display: flex; gap: 0.75rem; justify-content: center;">
            <a href="${pageContext.request.contextPath}/home" class="btn btn-primary">Return Home</a>
            <a href="${pageContext.request.contextPath}/resources" class="btn btn-secondary">Browse Resources</a>
        </div>
    </div>
</div>

<%@ include file="/WEB-INF/jsp/fragments/footer.jspf" %>
