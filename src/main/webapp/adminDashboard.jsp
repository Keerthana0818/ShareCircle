<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="Administrator Dashboard – ShareCircle" scope="request"/>
<%@ include file="/WEB-INF/jsp/fragments/header.jspf" %>

<section class="page-banner">
    <div class="container page-banner-row">
        <div>
            <h1>Administrator Control Center</h1>
            <p class="page-subtitle">Monitor community demand, moderate listings and reports, and manage member accounts.</p>
        </div>
        <span class="badge badge-green">Role: Administrator</span>
    </div>
</section>

<div class="container">
    <div class="grid-4" style="margin-bottom: 1.5rem;">
        <div class="stat-card">
            <div class="stat-value"><c:out value="${report.communityStats.totalUsers}"/></div>
            <div class="stat-label">Registered Members (<c:out value="${report.communityStats.activeUsers}"/> Active)</div>
        </div>
        <div class="stat-card">
            <div class="stat-value"><c:out value="${report.communityStats.totalResources}"/></div>
            <div class="stat-label">Active Listings (<c:out value="${report.communityStats.availableResources}"/> Available)</div>
        </div>
        <div class="stat-card">
            <div class="stat-value"><c:out value="${report.communityStats.completedExchanges}"/> / <c:out value="${report.communityStats.activeExchanges}"/></div>
            <div class="stat-label">Completed / Active Exchanges</div>
        </div>
        <div class="stat-card" style="border-left-color: #c77b0a;">
            <div class="stat-value"><c:out value="${report.communityStats.openReports}"/></div>
            <div class="stat-label">Open Moderation Reports</div>
        </div>
    </div>

    <div class="tab-bar">
        <a href="${pageContext.request.contextPath}/admin/dashboard?section=overview"
           class="tab-link ${activeSection == 'overview' ? 'active' : ''}">Overview &amp; Announcements</a>
        <a href="${pageContext.request.contextPath}/admin/dashboard?section=users"
           class="tab-link ${activeSection == 'users' ? 'active' : ''}">Members (<c:out value="${users.size()}"/>)</a>
        <a href="${pageContext.request.contextPath}/admin/dashboard?section=resources"
           class="tab-link ${activeSection == 'resources' ? 'active' : ''}">Listings (<c:out value="${resources.size()}"/>)</a>
        <a href="${pageContext.request.contextPath}/admin/dashboard?section=exchanges"
           class="tab-link ${activeSection == 'exchanges' ? 'active' : ''}">Exchanges (<c:out value="${exchanges.size()}"/>)</a>
        <a href="${pageContext.request.contextPath}/admin/dashboard?section=reports"
           class="tab-link ${activeSection == 'reports' ? 'active' : ''}">Reports (<c:out value="${reports.size()}"/>)</a>
    </div>

    <c:choose>
        <c:when test="${activeSection == 'users'}">
            <div class="table-wrap">
                <table class="data-table">
                    <thead>
                        <tr>
                            <th>Member</th>
                            <th>Contact &amp; Locality</th>
                            <th>Role</th>
                            <th>Trust &amp; Exchanges</th>
                            <th>Status</th>
                            <th>Action</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="u" items="${users}">
                            <tr>
                                <td>
                                    <a href="${pageContext.request.contextPath}/profile?id=${u.userId}">
                                        <strong><c:out value="${u.fullName}"/></strong>
                                    </a>
                                    <div style="font-size: 0.82rem; color: var(--grey-500);"><c:out value="${u.email}"/></div>
                                </td>
                                <td>
                                    <c:out value="${u.phone}"/><br>
                                    <span style="font-size: 0.82rem; color: var(--grey-500);"><c:out value="${u.community}"/>, <c:out value="${u.location}"/></span>
                                </td>
                                <td><span class="badge ${u.admin ? 'badge-blue' : 'badge-grey'}"><c:out value="${u.role}"/></span></td>
                                <td>&#9733; <c:out value="${u.trustScore}"/> &bull; <c:out value="${u.completedExchanges}"/> completed</td>
                                <td>
                                    <span class="badge ${u.active ? 'badge-green' : 'badge-red'}"><c:out value="${u.status}"/></span>
                                </td>
                                <td>
                                    <c:if test="${not u.admin}">
                                        <form action="${pageContext.request.contextPath}/admin/users/toggle-status" method="post" class="inline-form">
                                            <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                            <input type="hidden" name="userId" value="${u.userId}">
                                            <button type="submit" class="btn ${u.active ? 'btn-danger-outline' : 'btn-primary'} btn-sm">
                                                <c:out value="${u.active ? 'Suspend' : 'Reactivate'}"/>
                                            </button>
                                        </form>
                                    </c:if>
                                </td>
                            </tr>
                        </c:forEach>
                    </tbody>
                </table>
            </div>
        </c:when>

        <c:when test="${activeSection == 'resources'}">
            <div class="table-wrap">
                <table class="data-table">
                    <thead>
                        <tr>
                            <th>Resource</th>
                            <th>Owner</th>
                            <th>Category &amp; Type</th>
                            <th>Availability</th>
                            <th>Moderation</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="r" items="${resources}">
                            <tr>
                                <td>
                                    <strong><c:out value="${r.title}"/></strong>
                                    <div style="font-size: 0.82rem; color: var(--grey-500);"><c:out value="${r.location}"/></div>
                                </td>
                                <td><c:out value="${r.ownerName}"/></td>
                                <td>
                                    <c:out value="${r.categoryName}"/><br>
                                    <span class="badge ${r.resourceType == 'DONATION' ? 'badge-blue' : 'badge-green'}"><c:out value="${r.typeLabel}"/></span>
                                </td>
                                <td>
                                    <c:choose>
                                        <c:when test="${r.removed}">
                                            <span class="badge badge-red">REMOVED</span>
                                        </c:when>
                                        <c:otherwise>
                                            <span class="badge ${r.availability == 'AVAILABLE' ? 'badge-green' : (r.availability == 'RESERVED' ? 'badge-amber' : 'badge-grey')}">
                                                <c:out value="${r.availability}"/>
                                            </span>
                                        </c:otherwise>
                                    </c:choose>
                                </td>
                                <td>
                                    <c:if test="${not r.removed}">
                                        <details class="inline-confirm">
                                            <summary class="btn btn-danger-outline btn-sm">Remove Listing</summary>
                                            <div class="confirm-box">
                                                <p style="font-size: 0.83rem; margin-bottom: 0.5rem;">Remove inappropriate listing?</p>
                                                <form action="${pageContext.request.contextPath}/admin/resources/remove" method="post" class="inline-form">
                                                    <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                                    <input type="hidden" name="resourceId" value="${r.resourceId}">
                                                    <button type="submit" class="btn btn-danger btn-sm">Confirm Remove</button>
                                                </form>
                                            </div>
                                        </details>
                                    </c:if>
                                </td>
                            </tr>
                        </c:forEach>
                    </tbody>
                </table>
            </div>
        </c:when>

        <c:when test="${activeSection == 'exchanges'}">
            <div class="table-wrap">
                <table class="data-table">
                    <thead>
                        <tr>
                            <th>ID</th>
                            <th>Resource</th>
                            <th>Owner</th>
                            <th>Requester</th>
                            <th>Type</th>
                            <th>Status</th>
                            <th>Due / Completed</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="ex" items="${exchanges}">
                            <tr>
                                <td>#<c:out value="${ex.exchangeId}"/></td>
                                <td><strong><c:out value="${ex.resourceTitle}"/></strong></td>
                                <td><c:out value="${ex.ownerName}"/></td>
                                <td><c:out value="${ex.requesterName}"/></td>
                                <td><c:out value="${ex.resourceType}"/></td>
                                <td>
                                    <span class="badge ${ex.exchangeStatus == 'COMPLETED' ? 'badge-green' : 'badge-amber'}">
                                        <c:out value="${ex.exchangeStatus}"/>
                                    </span>
                                </td>
                                <td>
                                    <c:if test="${not empty ex.completedAt}">
                                        Completed: <fmt:formatDate value="${ex.completedAt}" pattern="dd MMM yyyy"/>
                                    </c:if>
                                    <c:if test="${empty ex.completedAt and not empty ex.dueDate}">
                                        Due: <fmt:formatDate value="${ex.dueDate}" pattern="dd MMM yyyy"/>
                                    </c:if>
                                    <c:if test="${empty ex.completedAt and empty ex.dueDate}">Awaiting handover</c:if>
                                </td>
                            </tr>
                        </c:forEach>
                    </tbody>
                </table>
            </div>
        </c:when>

        <c:when test="${activeSection == 'reports'}">
            <div class="table-wrap">
                <table class="data-table">
                    <thead>
                        <tr>
                            <th>Report</th>
                            <th>Target</th>
                            <th>Reporter</th>
                            <th>Status</th>
                            <th>Moderator Action</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="rp" items="${reports}">
                            <tr>
                                <td>
                                    <strong><c:out value="${rp.reason}"/></strong>
                                    <p style="margin: 0.25rem 0 0; font-size: 0.85rem; color: var(--grey-700);">
                                        <c:out value="${rp.details}"/>
                                    </p>
                                    <c:if test="${not empty rp.adminNote}">
                                        <div style="font-size: 0.8rem; color: var(--green-800); margin-top: 0.25rem;">
                                            Note: <c:out value="${rp.adminNote}"/>
                                        </div>
                                    </c:if>
                                </td>
                                <td>
                                    <c:if test="${not empty rp.resourceTitle}">
                                        Resource: <strong><c:out value="${rp.resourceTitle}"/></strong><br>
                                    </c:if>
                                    <c:if test="${not empty rp.reportedUserName}">
                                        User: <c:out value="${rp.reportedUserName}"/>
                                    </c:if>
                                </td>
                                <td><c:out value="${rp.reporterName}"/></td>
                                <td>
                                    <span class="badge ${rp.status == 'OPEN' ? 'badge-amber' : (rp.status == 'RESOLVED' ? 'badge-green' : 'badge-grey')}">
                                        <c:out value="${rp.status}"/>
                                    </span>
                                </td>
                                <td>
                                    <c:if test="${rp.status == 'OPEN'}">
                                        <form action="${pageContext.request.contextPath}/admin/reports/resolve" method="post">
                                            <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                            <input type="hidden" name="reportId" value="${rp.reportId}">
                                            <input type="text" name="adminNote" class="form-control" style="margin-bottom: 0.45rem;"
                                                   placeholder="Moderator note (optional)">
                                            <div style="display: flex; gap: 0.4rem;">
                                                <button type="submit" name="status" value="RESOLVED" class="btn btn-primary btn-sm">Resolve</button>
                                                <button type="submit" name="status" value="DISMISSED" class="btn btn-muted btn-sm">Dismiss</button>
                                            </div>
                                        </form>
                                    </c:if>
                                    <c:if test="${rp.status != 'OPEN'}">Closed</c:if>
                                </td>
                            </tr>
                        </c:forEach>
                    </tbody>
                </table>
            </div>
        </c:when>

        <c:otherwise>
            <div class="grid-2" style="align-items: start;">
                <section class="card">
                    <h2 style="font-size: 1.2rem; margin-bottom: 0.35rem;">Broadcast Community Announcement</h2>
                    <p style="color: var(--grey-500); font-size: 0.88rem; margin-bottom: 1rem;">
                        Send a notification to all active ShareCircle members (e.g., repair drives, book swaps, policy updates).
                    </p>
                    <form action="${pageContext.request.contextPath}/admin/announcements" method="post">
                        <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                        <div class="form-group">
                            <label for="annTitle">Announcement Title</label>
                            <input type="text" id="annTitle" name="title" class="form-control" required minlength="4" maxlength="140"
                                   placeholder="e.g., Weekend Community Tool & Book Drive">
                        </div>
                        <div class="form-group">
                            <label for="annMsg">Message</label>
                            <textarea id="annMsg" name="message" class="form-control" required minlength="8" maxlength="500"
                                      placeholder="Share event timing, location, or important community guidelines..."></textarea>
                        </div>
                        <button type="submit" class="btn btn-primary">Send Announcement</button>
                    </form>
                </section>

                <section class="card">
                    <div class="section-header" style="margin-bottom: 0.9rem;">
                        <div>
                            <h2 style="font-size: 1.2rem;">Community Demand Monitor</h2>
                            <p>High-shortage items requiring more community donors.</p>
                        </div>
                        <a href="${pageContext.request.contextPath}/insights" class="btn btn-secondary btn-sm">Full Insights</a>
                    </div>
                    <c:choose>
                        <c:when test="${not empty report.insufficientAvailabilityResources}">
                            <c:forEach var="gap" items="${report.insufficientAvailabilityResources}" begin="0" end="4">
                                <div class="bar-row">
                                    <div class="bar-header">
                                        <strong><c:out value="${gap.label}"/></strong>
                                        <span class="badge badge-amber">Gap: <c:out value="${gap.shortageGap}"/></span>
                                    </div>
                                    <div class="bar-track">
                                        <div class="bar-fill bar-fill-amber" style="width: ${gap.barPercentage}%;"></div>
                                    </div>
                                </div>
                            </c:forEach>
                        </c:when>
                        <c:otherwise>
                            <p style="color: var(--grey-500); margin: 0;">No supply shortages detected.</p>
                        </c:otherwise>
                    </c:choose>
                </section>
            </div>
        </c:otherwise>
    </c:choose>
</div>

<%@ include file="/WEB-INF/jsp/fragments/footer.jspf" %>
