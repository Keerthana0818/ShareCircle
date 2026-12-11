<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="My Requests & History – ShareCircle" scope="request"/>
<%@ include file="/WEB-INF/jsp/fragments/header.jspf" %>

<section class="page-banner">
    <div class="container page-banner-row">
        <div>
            <h1>My Requests &amp; Sharing History</h1>
            <p class="page-subtitle">Track your borrowing requests, donation requests, and completed exchange feedback.</p>
        </div>
        <a href="${pageContext.request.contextPath}/resources" class="btn btn-primary">Find More Resources</a>
    </div>
</section>

<div class="container">
    <div class="tab-bar">
        <a href="${pageContext.request.contextPath}/my-requests?tab=outgoing"
           class="tab-link ${activeTab == 'outgoing' ? 'active' : ''}">All Outgoing Requests</a>
        <a href="${pageContext.request.contextPath}/my-requests?tab=borrowing"
           class="tab-link ${activeTab == 'borrowing' ? 'active' : ''}">Borrowing History</a>
        <a href="${pageContext.request.contextPath}/my-requests?tab=donations"
           class="tab-link ${activeTab == 'donations' ? 'active' : ''}">Donation History</a>
        <a href="${pageContext.request.contextPath}/my-requests?tab=incoming"
           class="tab-link ${activeTab == 'incoming' ? 'active' : ''}">Incoming Requests</a>
    </div>

    <c:choose>
        <c:when test="${activeTab == 'incoming'}">
            <c:choose>
                <c:when test="${not empty incomingRequests}">
                    <div class="table-wrap">
                        <table class="data-table">
                            <thead>
                                <tr>
                                    <th>Resource</th>
                                    <th>Requester</th>
                                    <th>Message</th>
                                    <th>Status</th>
                                    <th>Actions</th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:forEach var="req" items="${incomingRequests}">
                                    <tr>
                                        <td><strong><c:out value="${req.resourceTitle}"/></strong></td>
                                        <td>
                                            <a href="${pageContext.request.contextPath}/profile?id=${req.requesterId}">
                                                <c:out value="${req.requesterName}"/>
                                            </a>
                                            <div style="font-size: 0.8rem; color: var(--grey-500);">&#9733; <c:out value="${req.requesterTrustScore}"/></div>
                                        </td>
                                        <td><c:out value="${req.message}"/></td>
                                        <td>
                                            <span class="badge ${req.status == 'COMPLETED' ? 'badge-green' : (req.status == 'ACCEPTED' ? 'badge-blue' : (req.status == 'PENDING' ? 'badge-amber' : 'badge-grey'))}">
                                                <c:out value="${req.status}"/>
                                            </span>
                                        </td>
                                        <td>
                                            <c:if test="${req.status == 'PENDING'}">
                                                <form action="${pageContext.request.contextPath}/requests/accept" method="post" class="inline-form">
                                                    <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                                    <input type="hidden" name="requestId" value="${req.requestId}">
                                                    <input type="hidden" name="returnTo" value="my-requests">
                                                    <button type="submit" class="btn btn-primary btn-sm">Accept</button>
                                                </form>
                                                <form action="${pageContext.request.contextPath}/requests/reject" method="post" class="inline-form">
                                                    <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                                    <input type="hidden" name="requestId" value="${req.requestId}">
                                                    <input type="hidden" name="returnTo" value="my-requests">
                                                    <button type="submit" class="btn btn-danger-outline btn-sm">Reject</button>
                                                </form>
                                            </c:if>
                                            <c:if test="${req.status == 'ACCEPTED' and req.exchangeStatus == 'AWAITING_HANDOVER'}">
                                                <form action="${pageContext.request.contextPath}/exchanges/handover" method="post" class="inline-form">
                                                    <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                                    <input type="hidden" name="exchangeId" value="${req.exchangeId}">
                                                    <input type="hidden" name="returnTo" value="my-requests">
                                                    <button type="submit" class="btn btn-primary btn-sm">Mark Handed Over</button>
                                                </form>
                                            </c:if>
                                            <c:if test="${req.status == 'ACCEPTED' and req.exchangeStatus == 'IN_PROGRESS'}">
                                                <form action="${pageContext.request.contextPath}/exchanges/return" method="post" class="inline-form">
                                                    <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                                    <input type="hidden" name="exchangeId" value="${req.exchangeId}">
                                                    <input type="hidden" name="returnTo" value="my-requests">
                                                    <button type="submit" class="btn btn-primary btn-sm">Mark Returned</button>
                                                </form>
                                            </c:if>
                                        </td>
                                    </tr>
                                </c:forEach>
                            </tbody>
                        </table>
                    </div>
                </c:when>
                <c:otherwise>
                    <div class="empty-state">No incoming requests received yet.</div>
                </c:otherwise>
            </c:choose>
        </c:when>

        <c:otherwise>
            <c:choose>
                <c:when test="${not empty outgoingRequests}">
                    <div class="table-wrap">
                        <table class="data-table">
                            <thead>
                                <tr>
                                    <th>Resource</th>
                                    <th>Owner</th>
                                    <th>Type</th>
                                    <th>Your Note</th>
                                    <th>Status</th>
                                    <th>Exchange Details</th>
                                    <th>Actions</th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:forEach var="req" items="${outgoingRequests}">
                                    <c:set var="showRow" value="${activeTab == 'outgoing' or (activeTab == 'borrowing' and req.requestType == 'BORROW') or (activeTab == 'donations' and req.requestType == 'DONATION')}"/>
                                    <c:if test="${showRow}">
                                        <tr>
                                            <td>
                                                <a href="${pageContext.request.contextPath}/resource?id=${req.resourceId}">
                                                    <strong><c:out value="${req.resourceTitle}"/></strong>
                                                </a>
                                                <div style="font-size: 0.8rem; color: var(--grey-500);"><c:out value="${req.resourceLocation}"/></div>
                                            </td>
                                            <td>
                                                <a href="${pageContext.request.contextPath}/profile?id=${req.ownerId}">
                                                    <c:out value="${req.ownerName}"/>
                                                </a>
                                                <c:if test="${req.status == 'ACCEPTED' or req.status == 'COMPLETED'}">
                                                    <div style="font-size: 0.8rem; color: var(--grey-500);">Phone: <c:out value="${req.ownerPhone}"/></div>
                                                </c:if>
                                            </td>
                                            <td>
                                                <span class="badge ${req.requestType == 'DONATION' ? 'badge-blue' : 'badge-green'}">
                                                    <c:out value="${req.requestType}"/>
                                                </span>
                                            </td>
                                            <td style="max-width: 220px;"><c:out value="${req.message}"/></td>
                                            <td>
                                                <span class="badge ${req.status == 'COMPLETED' ? 'badge-green' : (req.status == 'ACCEPTED' ? 'badge-blue' : (req.status == 'PENDING' ? 'badge-amber' : (req.status == 'REJECTED' ? 'badge-red' : 'badge-grey')))}">
                                                    <c:out value="${req.status}"/>
                                                </span>
                                            </td>
                                            <td>
                                                <c:choose>
                                                    <c:when test="${not empty req.exchangeStatus}">
                                                        <div style="font-size: 0.84rem;">
                                                            <strong><c:out value="${req.exchangeStatus}"/></strong>
                                                            <c:if test="${not empty req.dueDate}">
                                                                <br>Due: <fmt:formatDate value="${req.dueDate}" pattern="dd MMM yyyy"/>
                                                            </c:if>
                                                            <c:if test="${not empty req.completedAt}">
                                                                <br>Completed: <fmt:formatDate value="${req.completedAt}" pattern="dd MMM yyyy"/>
                                                            </c:if>
                                                        </div>
                                                    </c:when>
                                                    <c:otherwise>&mdash;</c:otherwise>
                                                </c:choose>
                                            </td>
                                            <td>
                                                <c:choose>
                                                    <c:when test="${req.status == 'PENDING'}">
                                                        <details class="inline-confirm">
                                                            <summary class="btn btn-danger-outline btn-sm">Cancel</summary>
                                                            <div class="confirm-box">
                                                                <p style="font-size: 0.84rem; margin-bottom: 0.5rem;">Cancel this pending request?</p>
                                                                <form action="${pageContext.request.contextPath}/requests/cancel" method="post" class="inline-form">
                                                                    <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                                                    <input type="hidden" name="requestId" value="${req.requestId}">
                                                                    <button type="submit" class="btn btn-danger btn-sm">Confirm Cancel</button>
                                                                </form>
                                                            </div>
                                                        </details>
                                                    </c:when>

                                                    <c:when test="${req.status == 'COMPLETED' and not req.reviewedByCurrentUser}">
                                                        <details class="inline-confirm">
                                                            <summary class="btn btn-secondary btn-sm">Rate Owner</summary>
                                                            <div class="confirm-box" style="min-width: 260px;">
                                                                <form action="${pageContext.request.contextPath}/reviews/submit" method="post">
                                                                    <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                                                    <input type="hidden" name="exchangeId" value="${req.exchangeId}">
                                                                    <input type="hidden" name="returnTo" value="outgoing">
                                                                    <div class="form-group">
                                                                        <label>Rating</label>
                                                                        <select name="rating" class="form-control" required>
                                                                            <option value="5">5 - Excellent</option>
                                                                            <option value="4">4 - Good</option>
                                                                            <option value="3">3 - Average</option>
                                                                            <option value="2">2 - Fair</option>
                                                                            <option value="1">1 - Poor</option>
                                                                        </select>
                                                                    </div>
                                                                    <div class="form-group">
                                                                        <label>Comment</label>
                                                                        <textarea name="comment" class="form-control" required minlength="4" maxlength="500"
                                                                                  placeholder="Share your experience..."></textarea>
                                                                    </div>
                                                                    <button type="submit" class="btn btn-primary btn-sm">Submit Feedback</button>
                                                                </form>
                                                            </div>
                                                        </details>
                                                    </c:when>

                                                    <c:when test="${req.status == 'COMPLETED' and req.reviewedByCurrentUser}">
                                                        <span class="badge badge-green">Feedback Submitted</span>
                                                    </c:when>

                                                    <c:otherwise>&mdash;</c:otherwise>
                                                </c:choose>
                                            </td>
                                        </tr>
                                    </c:if>
                                </c:forEach>
                            </tbody>
                        </table>
                    </div>
                </c:when>
                <c:otherwise>
                    <div class="empty-state">
                        <h3>No requests found</h3>
                        <p>Browse community listings to borrow or request a donated item.</p>
                        <a href="${pageContext.request.contextPath}/resources" class="btn btn-primary">Browse Resources</a>
                    </div>
                </c:otherwise>
            </c:choose>
        </c:otherwise>
    </c:choose>
</div>

<%@ include file="/WEB-INF/jsp/fragments/footer.jspf" %>
