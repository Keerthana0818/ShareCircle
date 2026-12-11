<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="Dashboard – ShareCircle" scope="request"/>
<%@ include file="/WEB-INF/jsp/fragments/header.jspf" %>

<section class="page-banner">
    <div class="container page-banner-row">
        <div>
            <h1>Welcome, <c:out value="${sessionScope.currentUser.fullName}"/></h1>
            <p class="page-subtitle">
                <c:out value="${sessionScope.currentUser.community}"/> &bull; <c:out value="${sessionScope.currentUser.location}"/>
                &bull; <span class="trust-pill">&#9733; Trust Score: <c:out value="${sessionScope.currentUser.trustScore}"/> / 5.00</span>
            </p>
        </div>
        <div style="display: flex; gap: 0.6rem; flex-wrap: wrap;">
            <a href="${pageContext.request.contextPath}/resources/add" class="btn btn-primary">+ List a Resource</a>
            <a href="${pageContext.request.contextPath}/resources" class="btn btn-secondary">Browse Resources</a>
        </div>
    </div>
</section>

<div class="container">
    <div class="grid-4" style="margin-bottom: 1.75rem;">
        <div class="stat-card">
            <div class="stat-value"><c:out value="${listedCount}"/></div>
            <div class="stat-label">Resources Listed</div>
        </div>
        <div class="stat-card">
            <div class="stat-value"><c:out value="${activeRequestCount}"/></div>
            <div class="stat-label">Active Borrowing Requests</div>
        </div>
        <div class="stat-card">
            <div class="stat-value"><c:out value="${sessionScope.currentUser.completedExchanges}"/></div>
            <div class="stat-label">Successful Exchanges</div>
        </div>
        <div class="stat-card">
            <div class="stat-value"><c:out value="${pendingIncomingCount}"/></div>
            <div class="stat-label">Pending Incoming Requests</div>
        </div>
    </div>

    <div class="grid-2" style="align-items: start; margin-bottom: 2rem;">
        <section class="card">
            <div class="section-header" style="margin-bottom: 1rem;">
                <div>
                    <h2 style="font-size: 1.2rem;">Pending Requests on Your Items</h2>
                    <p>Accept or decline requests from community members.</p>
                </div>
                <a href="${pageContext.request.contextPath}/my-resources" class="btn btn-muted btn-sm">Manage All</a>
            </div>
            <c:choose>
                <c:when test="${not empty pendingIncomingRequests}">
                    <c:forEach var="req" items="${pendingIncomingRequests}">
                        <div style="border-top: 1px solid var(--grey-100); padding: 0.85rem 0;">
                            <div style="display: flex; justify-content: space-between; gap: 0.5rem; flex-wrap: wrap;">
                                <strong><c:out value="${req.resourceTitle}"/></strong>
                                <span class="badge badge-amber"><c:out value="${req.requestType}"/></span>
                            </div>
                            <p style="margin: 0.3rem 0; font-size: 0.88rem; color: var(--grey-700);">
                                From <strong><c:out value="${req.requesterName}"/></strong>
                                (&#9733; <c:out value="${req.requesterTrustScore}"/>, <c:out value="${req.requesterCommunity}"/>):
                                "<c:out value="${req.message}"/>"
                            </p>
                            <div style="display: flex; gap: 0.5rem; margin-top: 0.5rem;">
                                <form action="${pageContext.request.contextPath}/requests/accept" method="post" class="inline-form">
                                    <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                    <input type="hidden" name="requestId" value="${req.requestId}">
                                    <input type="hidden" name="returnTo" value="dashboard">
                                    <button type="submit" class="btn btn-primary btn-sm">Accept</button>
                                </form>
                                <form action="${pageContext.request.contextPath}/requests/reject" method="post" class="inline-form">
                                    <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                    <input type="hidden" name="requestId" value="${req.requestId}">
                                    <input type="hidden" name="returnTo" value="dashboard">
                                    <button type="submit" class="btn btn-danger-outline btn-sm">Decline</button>
                                </form>
                            </div>
                        </div>
                    </c:forEach>
                </c:when>
                <c:otherwise>
                    <p style="color: var(--grey-500); margin: 0;">No pending requests waiting for your review.</p>
                </c:otherwise>
            </c:choose>
        </section>

        <section class="card">
            <div class="section-header" style="margin-bottom: 1rem;">
                <div>
                    <h2 style="font-size: 1.2rem;">Recent Notifications</h2>
                    <p>Updates on your requests, reminders, and community notices.</p>
                </div>
                <a href="${pageContext.request.contextPath}/notifications" class="btn btn-muted btn-sm">View All</a>
            </div>
            <c:choose>
                <c:when test="${not empty recentNotifications}">
                    <c:forEach var="n" items="${recentNotifications}">
                        <div class="notif-item ${not n.read ? 'notif-unread' : ''}" style="padding: 0.75rem;">
                            <div>
                                <div style="display: flex; align-items: center; gap: 0.4rem; margin-bottom: 0.2rem;">
                                    <span class="badge ${n.read ? 'badge-grey' : 'badge-green'}"><c:out value="${n.typeBadgeLabel}"/></span>
                                    <strong style="font-size: 0.92rem;"><c:out value="${n.title}"/></strong>
                                </div>
                                <p style="margin: 0; font-size: 0.86rem; color: var(--grey-700);"><c:out value="${n.message}"/></p>
                            </div>
                        </div>
                    </c:forEach>
                </c:when>
                <c:otherwise>
                    <p style="color: var(--grey-500); margin: 0;">You have no notifications yet.</p>
                </c:otherwise>
            </c:choose>
        </section>
    </div>

    <section style="margin-bottom: 2rem;">
        <div class="section-header">
            <div>
                <h2 style="font-size: 1.25rem;">Your Outgoing Requests</h2>
                <p>Quick status check on items you requested to borrow or receive.</p>
            </div>
            <a href="${pageContext.request.contextPath}/my-requests" class="btn btn-secondary btn-sm">Open Request Center</a>
        </div>
        <c:choose>
            <c:when test="${not empty outgoingRequests}">
                <div class="table-wrap">
                    <table class="data-table">
                        <thead>
                            <tr>
                                <th>Resource</th>
                                <th>Owner</th>
                                <th>Type</th>
                                <th>Status</th>
                                <th>Exchange Stage</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach var="r" items="${outgoingRequests}" begin="0" end="4">
                                <tr>
                                    <td><a href="${pageContext.request.contextPath}/resource?id=${r.resourceId}"><strong><c:out value="${r.resourceTitle}"/></strong></a></td>
                                    <td><c:out value="${r.ownerName}"/></td>
                                    <td><c:out value="${r.requestType}"/></td>
                                    <td>
                                        <span class="badge ${r.status == 'COMPLETED' ? 'badge-green' : (r.status == 'ACCEPTED' ? 'badge-blue' : (r.status == 'PENDING' ? 'badge-amber' : 'badge-grey'))}">
                                            <c:out value="${r.status}"/>
                                        </span>
                                    </td>
                                    <td><c:out value="${empty r.exchangeStatus ? '—' : r.exchangeStatus}"/></td>
                                </tr>
                            </c:forEach>
                        </tbody>
                    </table>
                </div>
            </c:when>
            <c:otherwise>
                <div class="empty-state">You haven't requested any resources yet. <a href="${pageContext.request.contextPath}/resources">Browse available items</a>.</div>
            </c:otherwise>
        </c:choose>
    </section>

    <section>
        <div class="section-header">
            <div>
                <h2 style="font-size: 1.25rem;">Recently Viewed Resources</h2>
                <p>Items you inspected during this session.</p>
            </div>
        </div>
        <c:choose>
            <c:when test="${not empty recentlyViewedResources}">
                <div class="resource-grid">
                    <c:forEach var="cardItem" items="${recentlyViewedResources}">
                        <%@ include file="/WEB-INF/jsp/fragments/resourceCard.jspf" %>
                    </c:forEach>
                </div>
            </c:when>
            <c:otherwise>
                <div class="empty-state">Resources you inspect will appear here for quick access.</div>
            </c:otherwise>
        </c:choose>
    </section>
</div>

<%@ include file="/WEB-INF/jsp/fragments/footer.jspf" %>
