<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="My Listings – ShareCircle" scope="request"/>
<%@ include file="/WEB-INF/jsp/fragments/header.jspf" %>

<section class="page-banner">
    <div class="container page-banner-row">
        <div>
            <h1>My Shared Resources</h1>
            <p class="page-subtitle">Edit your listings, update availability, and manage incoming requests and returns.</p>
        </div>
        <a href="${pageContext.request.contextPath}/resources/add" class="btn btn-primary">+ Add New Listing</a>
    </div>
</section>

<div class="container">
    <section style="margin-bottom: 2.25rem;">
        <h2 style="font-size: 1.3rem; margin-bottom: 0.9rem;">Your Listed Items (<c:out value="${myResources.size()}"/>)</h2>
        <c:choose>
            <c:when test="${not empty myResources}">
                <div class="table-wrap">
                    <table class="data-table">
                        <thead>
                            <tr>
                                <th>Resource</th>
                                <th>Type</th>
                                <th>Condition</th>
                                <th>Availability</th>
                                <th>Requests</th>
                                <th>Actions</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach var="item" items="${myResources}">
                                <tr>
                                    <td>
                                        <a href="${pageContext.request.contextPath}/resource?id=${item.resourceId}">
                                            <strong><c:out value="${item.title}"/></strong>
                                        </a>
                                        <div style="font-size: 0.82rem; color: var(--grey-500);">
                                            <c:out value="${item.categoryName}"/> &bull; <c:out value="${item.location}"/>
                                        </div>
                                    </td>
                                    <td>
                                        <span class="badge ${item.resourceType == 'DONATION' ? 'badge-blue' : 'badge-green'}">
                                            <c:out value="${item.typeLabel}"/>
                                        </span>
                                    </td>
                                    <td><c:out value="${item.conditionLabel}"/></td>
                                    <td>
                                        <span class="badge ${item.availability == 'AVAILABLE' ? 'badge-green' : (item.availability == 'RESERVED' ? 'badge-amber' : 'badge-grey')}">
                                            <c:out value="${item.availability}"/>
                                        </span>
                                    </td>
                                    <td><c:out value="${item.totalRequests}"/></td>
                                    <td>
                                        <div style="display: flex; flex-wrap: wrap; gap: 0.4rem; align-items: flex-start;">
                                            <a href="${pageContext.request.contextPath}/resources/edit?id=${item.resourceId}" class="btn btn-secondary btn-sm">Edit</a>

                                            <c:if test="${item.availability != 'RESERVED'}">
                                                <form action="${pageContext.request.contextPath}/resources/toggle-availability" method="post" class="inline-form">
                                                    <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                                    <input type="hidden" name="resourceId" value="${item.resourceId}">
                                                    <button type="submit" class="btn btn-muted btn-sm">
                                                        <c:out value="${item.availability == 'AVAILABLE' ? 'Pause' : 'Make Available'}"/>
                                                    </button>
                                                </form>

                                                <details class="inline-confirm">
                                                    <summary class="btn btn-danger-outline btn-sm">Delete</summary>
                                                    <div class="confirm-box">
                                                        <p style="font-size: 0.84rem; margin-bottom: 0.55rem;">Remove this listing permanently?</p>
                                                        <form action="${pageContext.request.contextPath}/resources/delete" method="post" class="inline-form">
                                                            <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                                            <input type="hidden" name="resourceId" value="${item.resourceId}">
                                                            <button type="submit" class="btn btn-danger btn-sm">Confirm Delete</button>
                                                        </form>
                                                    </div>
                                                </details>
                                            </c:if>
                                        </div>
                                    </td>
                                </tr>
                            </c:forEach>
                        </tbody>
                    </table>
                </div>
            </c:when>
            <c:otherwise>
                <div class="empty-state">
                    <h3>You haven't listed any resources yet</h3>
                    <p>Share an unused book, tool, or gadget to start helping neighbors.</p>
                    <a href="${pageContext.request.contextPath}/resources/add" class="btn btn-primary">Create Your First Listing</a>
                </div>
            </c:otherwise>
        </c:choose>
    </section>

    <section>
        <h2 style="font-size: 1.3rem; margin-bottom: 0.9rem;">Incoming Requests &amp; Active Handovers</h2>
        <c:choose>
            <c:when test="${not empty incomingRequests}">
                <div class="table-wrap">
                    <table class="data-table">
                        <thead>
                            <tr>
                                <th>Resource</th>
                                <th>Requester Details</th>
                                <th>Message</th>
                                <th>Status &amp; Stage</th>
                                <th>Owner Actions</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach var="req" items="${incomingRequests}">
                                <tr>
                                    <td>
                                        <strong><c:out value="${req.resourceTitle}"/></strong>
                                        <div style="font-size: 0.8rem; color: var(--grey-500);"><c:out value="${req.requestType}"/></div>
                                    </td>
                                    <td>
                                        <a href="${pageContext.request.contextPath}/profile?id=${req.requesterId}">
                                            <strong><c:out value="${req.requesterName}"/></strong>
                                        </a>
                                        <div style="font-size: 0.82rem; color: var(--grey-500);">
                                            <c:out value="${req.requesterCommunity}"/>, <c:out value="${req.requesterLocation}"/><br>
                                            &#9733; <c:out value="${req.requesterTrustScore}"/> &bull; <c:out value="${req.requesterCompletedExchanges}"/> exchanges
                                            <c:if test="${req.status == 'ACCEPTED' or req.status == 'COMPLETED'}">
                                                <br>Phone: <c:out value="${req.requesterPhone}"/>
                                            </c:if>
                                        </div>
                                    </td>
                                    <td style="max-width: 260px;"><c:out value="${req.message}"/></td>
                                    <td>
                                        <span class="badge ${req.status == 'COMPLETED' ? 'badge-green' : (req.status == 'ACCEPTED' ? 'badge-blue' : (req.status == 'PENDING' ? 'badge-amber' : 'badge-grey'))}">
                                            <c:out value="${req.status}"/>
                                        </span>
                                        <c:if test="${not empty req.exchangeStatus}">
                                            <div style="font-size: 0.8rem; color: var(--grey-700); margin-top: 0.25rem;">
                                                Exchange: <strong><c:out value="${req.exchangeStatus}"/></strong>
                                                <c:if test="${not empty req.dueDate}">
                                                    <br>Due: <fmt:formatDate value="${req.dueDate}" pattern="dd MMM yyyy"/>
                                                </c:if>
                                            </div>
                                        </c:if>
                                    </td>
                                    <td>
                                        <c:choose>
                                            <c:when test="${req.status == 'PENDING'}">
                                                <div style="display: flex; gap: 0.4rem; flex-wrap: wrap;">
                                                    <form action="${pageContext.request.contextPath}/requests/accept" method="post" class="inline-form">
                                                        <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                                        <input type="hidden" name="requestId" value="${req.requestId}">
                                                        <input type="hidden" name="returnTo" value="my-resources">
                                                        <button type="submit" class="btn btn-primary btn-sm">Accept</button>
                                                    </form>
                                                    <form action="${pageContext.request.contextPath}/requests/reject" method="post" class="inline-form">
                                                        <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                                        <input type="hidden" name="requestId" value="${req.requestId}">
                                                        <input type="hidden" name="returnTo" value="my-resources">
                                                        <button type="submit" class="btn btn-danger-outline btn-sm">Reject</button>
                                                    </form>
                                                </div>
                                            </c:when>

                                            <c:when test="${req.status == 'ACCEPTED' and req.exchangeStatus == 'AWAITING_HANDOVER'}">
                                                <form action="${pageContext.request.contextPath}/exchanges/handover" method="post" class="inline-form">
                                                    <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                                    <input type="hidden" name="exchangeId" value="${req.exchangeId}">
                                                    <input type="hidden" name="returnTo" value="my-resources">
                                                    <button type="submit" class="btn btn-primary btn-sm">Mark Handed Over</button>
                                                </form>
                                            </c:when>

                                            <c:when test="${req.status == 'ACCEPTED' and req.exchangeStatus == 'IN_PROGRESS'}">
                                                <form action="${pageContext.request.contextPath}/exchanges/return" method="post" class="inline-form">
                                                    <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                                    <input type="hidden" name="exchangeId" value="${req.exchangeId}">
                                                    <input type="hidden" name="returnTo" value="my-resources">
                                                    <button type="submit" class="btn btn-primary btn-sm">Mark Returned</button>
                                                </form>
                                            </c:when>

                                            <c:when test="${req.status == 'COMPLETED' and not req.reviewedByCurrentUser}">
                                                <details class="inline-confirm">
                                                    <summary class="btn btn-secondary btn-sm">Leave Feedback</summary>
                                                    <div class="confirm-box" style="min-width: 260px;">
                                                        <form action="${pageContext.request.contextPath}/reviews/submit" method="post">
                                                            <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                                            <input type="hidden" name="exchangeId" value="${req.exchangeId}">
                                                            <input type="hidden" name="returnTo" value="my-resources">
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
                                                                          placeholder="How did the exchange go?"></textarea>
                                                            </div>
                                                            <button type="submit" class="btn btn-primary btn-sm">Submit Review</button>
                                                        </form>
                                                    </div>
                                                </details>
                                            </c:when>

                                            <c:when test="${req.status == 'COMPLETED' and req.reviewedByCurrentUser}">
                                                <span class="badge badge-green">Reviewed</span>
                                            </c:when>

                                            <c:otherwise>
                                                <span style="color: var(--grey-500); font-size: 0.85rem;">Closed</span>
                                            </c:otherwise>
                                        </c:choose>
                                    </td>
                                </tr>
                            </c:forEach>
                        </tbody>
                    </table>
                </div>
            </c:when>
            <c:otherwise>
                <div class="empty-state">No incoming requests on your resources yet.</div>
            </c:otherwise>
        </c:choose>
    </section>
</div>

<%@ include file="/WEB-INF/jsp/fragments/footer.jspf" %>
