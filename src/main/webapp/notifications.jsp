<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="Notifications – ShareCircle" scope="request"/>
<%@ include file="/WEB-INF/jsp/fragments/header.jspf" %>

<section class="page-banner">
    <div class="container page-banner-row">
        <div>
            <h1>Notifications</h1>
            <p class="page-subtitle">Borrowing requests, approvals, return reminders, and community announcements.</p>
        </div>
        <c:if test="${not empty notifications}">
            <form action="${pageContext.request.contextPath}/notifications/read-all" method="post" class="inline-form">
                <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                <button type="submit" class="btn btn-secondary">Mark All as Read</button>
            </form>
        </c:if>
    </div>
</section>

<div class="container">
    <c:choose>
        <c:when test="${not empty notifications}">
            <div class="card" style="padding: 0; overflow: hidden;">
                <c:forEach var="n" items="${notifications}">
                    <div class="notif-item ${not n.read ? 'notif-unread' : ''}">
                        <div>
                            <div style="display: flex; align-items: center; gap: 0.5rem; flex-wrap: wrap; margin-bottom: 0.25rem;">
                                <span class="badge ${n.type == 'RETURN_REMINDER' ? 'badge-amber' : (n.type == 'REQUEST_REJECTED' ? 'badge-red' : (n.type == 'ANNOUNCEMENT' ? 'badge-blue' : 'badge-green'))}">
                                    <c:out value="${n.typeBadgeLabel}"/>
                                </span>
                                <strong><c:out value="${n.title}"/></strong>
                                <span style="font-size: 0.8rem; color: var(--grey-500);">
                                    <fmt:formatDate value="${n.createdAt}" pattern="dd MMM yyyy, hh:mm a"/>
                                </span>
                            </div>
                            <p style="margin: 0 0 0.35rem; color: var(--grey-700);"><c:out value="${n.message}"/></p>
                            <c:if test="${not empty n.linkUrl}">
                                <a href="${pageContext.request.contextPath}${n.linkUrl}" style="font-size: 0.86rem; font-weight: 600;">
                                    Open Related Page &rarr;
                                </a>
                            </c:if>
                        </div>

                        <c:if test="${not n.read}">
                            <form action="${pageContext.request.contextPath}/notifications/read" method="post" class="inline-form">
                                <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                <input type="hidden" name="notificationId" value="${n.notificationId}">
                                <button type="submit" class="btn btn-muted btn-sm">Mark Read</button>
                            </form>
                        </c:if>
                    </div>
                </c:forEach>
            </div>
        </c:when>
        <c:otherwise>
            <div class="empty-state">You're all caught up! No notifications right now.</div>
        </c:otherwise>
    </c:choose>
</div>

<%@ include file="/WEB-INF/jsp/fragments/footer.jspf" %>
