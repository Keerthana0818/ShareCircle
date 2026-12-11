<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="${resource.title} – ShareCircle" scope="request"/>
<%@ include file="/WEB-INF/jsp/fragments/header.jspf" %>

<section class="page-banner">
    <div class="container page-banner-row">
        <div>
            <div style="display: flex; gap: 0.5rem; flex-wrap: wrap; margin-bottom: 0.5rem;">
                <span class="badge ${resource.resourceType == 'DONATION' ? 'badge-blue' : 'badge-green'}">
                    <c:out value="${resource.typeLabel}"/>
                </span>
                <span class="badge ${resource.availability == 'AVAILABLE' ? 'badge-green' : (resource.availability == 'RESERVED' ? 'badge-amber' : 'badge-grey')}">
                    <c:out value="${resource.availability}"/>
                </span>
                <span class="badge badge-grey"><c:out value="${resource.categoryName}"/></span>
            </div>
            <h1><c:out value="${resource.title}"/></h1>
            <p class="page-subtitle">
                Located in <c:out value="${resource.location}"/> &bull; Condition: <c:out value="${resource.conditionLabel}"/>
                <c:if test="${resource.resourceType == 'LENDING' and not empty resource.returnPeriodDays}">
                    &bull; Return period: <c:out value="${resource.returnPeriodDays}"/> days
                </c:if>
            </p>
        </div>
        <a href="${pageContext.request.contextPath}/resources" class="btn btn-muted">Back to Listings</a>
    </div>
</section>

<div class="container">
    <div class="grid-2" style="grid-template-columns: 1.45fr 1fr; align-items: start;">
        <div>
            <article class="card" style="margin-bottom: 1.25rem;">
                <h2 style="font-size: 1.2rem; margin-bottom: 0.75rem;">Resource Description</h2>
                <p style="white-space: pre-line; color: var(--grey-700); margin-bottom: 1.25rem;">
                    <c:out value="${resource.description}"/>
                </p>

                <div class="grid-2" style="background: var(--grey-50); padding: 1rem; border-radius: var(--radius-md); gap: 0.75rem;">
                    <div>
                        <div style="font-size: 0.8rem; color: var(--grey-500);">Sharing Model</div>
                        <strong><c:out value="${resource.typeLabel}"/></strong>
                    </div>
                    <div>
                        <div style="font-size: 0.8rem; color: var(--grey-500);">Condition</div>
                        <strong><c:out value="${resource.conditionLabel}"/></strong>
                    </div>
                    <div>
                        <div style="font-size: 0.8rem; color: var(--grey-500);">Pickup Area</div>
                        <strong><c:out value="${resource.location}"/></strong>
                    </div>
                    <div>
                        <div style="font-size: 0.8rem; color: var(--grey-500);">Community Interest</div>
                        <strong><c:out value="${resource.totalRequests}"/> request(s) &bull; <c:out value="${resource.viewCount}"/> views</strong>
                    </div>
                </div>
            </article>

            <section class="card">
                <h2 style="font-size: 1.15rem; margin-bottom: 0.85rem;">Community Feedback on Owner</h2>
                <c:choose>
                    <c:when test="${not empty ownerReviews}">
                        <c:forEach var="rv" items="${ownerReviews}" begin="0" end="4">
                            <div style="border-top: 1px solid var(--grey-100); padding: 0.8rem 0;">
                                <div style="display: flex; justify-content: space-between; align-items: center;">
                                    <strong><c:out value="${rv.reviewerName}"/></strong>
                                    <span class="trust-pill">&#9733; <c:out value="${rv.rating}"/> / 5</span>
                                </div>
                                <p style="margin: 0.35rem 0 0.2rem; color: var(--grey-700); font-size: 0.92rem;">
                                    "<c:out value="${rv.comment}"/>"
                                </p>
                                <span style="font-size: 0.8rem; color: var(--grey-500);">
                                    Exchange: <c:out value="${rv.resourceTitle}"/>
                                </span>
                            </div>
                        </c:forEach>
                    </c:when>
                    <c:otherwise>
                        <p style="color: var(--grey-500); margin: 0;">No reviews recorded for this member yet.</p>
                    </c:otherwise>
                </c:choose>
            </section>
        </div>

        <div>
            <aside class="card" style="margin-bottom: 1.25rem;">
                <h2 style="font-size: 1.15rem; margin-bottom: 0.75rem;">Shared By</h2>
                <div style="display: flex; justify-content: space-between; align-items: center; gap: 0.5rem; margin-bottom: 0.65rem;">
                    <div>
                        <strong style="font-size: 1.05rem;">
                            <c:choose>
                                <c:when test="${not empty sessionScope.currentUser}">
                                    <a href="${pageContext.request.contextPath}/profile?id=${resource.ownerId}">
                                        <c:out value="${resource.ownerName}"/>
                                    </a>
                                </c:when>
                                <c:otherwise>
                                    <c:out value="${resource.ownerName}"/>
                                </c:otherwise>
                            </c:choose>
                        </strong>
                        <div style="font-size: 0.86rem; color: var(--grey-500);">
                            <c:out value="${resource.ownerCommunity}"/>, <c:out value="${resource.ownerLocation}"/>
                        </div>
                    </div>
                    <span class="trust-pill">&#9733; <c:out value="${resource.ownerTrustScore}"/></span>
                </div>
                <p style="font-size: 0.88rem; color: var(--grey-700); margin-bottom: 1.1rem;">
                    Completed Exchanges: <strong><c:out value="${resource.ownerCompletedExchanges}"/></strong>
                </p>

                <hr style="border: 0; border-top: 1px solid var(--grey-100); margin: 1rem 0;">

                <c:choose>
                    <c:when test="${empty sessionScope.currentUser}">
                        <div class="alert alert-info" style="margin-bottom: 0.85rem;">
                            Sign in to request this resource from <c:out value="${resource.ownerName}"/>.
                        </div>
                        <a href="${pageContext.request.contextPath}/login" class="btn btn-primary" style="width: 100%;">
                            Login to Request
                        </a>
                    </c:when>

                    <c:when test="${sessionScope.currentUser.userId == resource.ownerId}">
                        <div class="alert alert-info" style="margin-bottom: 0.85rem;">
                            This is your listing.
                        </div>
                        <a href="${pageContext.request.contextPath}/resources/edit?id=${resource.resourceId}" class="btn btn-secondary" style="width: 100%;">
                            Edit Listing
                        </a>
                    </c:when>

                    <c:when test="${alreadyRequested}">
                        <div class="alert alert-success" style="margin-bottom: 0.85rem;">
                            You have an active request for this resource.
                        </div>
                        <a href="${pageContext.request.contextPath}/my-requests" class="btn btn-secondary" style="width: 100%;">
                            View My Requests
                        </a>
                    </c:when>

                    <c:when test="${not resource.available}">
                        <div class="alert alert-error" style="margin-bottom: 0;">
                            This resource is currently <strong><c:out value="${resource.availability}"/></strong> and cannot be reserved right now.
                        </div>
                    </c:when>

                    <c:otherwise>
                        <h3 style="font-size: 1.05rem; margin-bottom: 0.5rem;">
                            <c:out value="${resource.resourceType == 'DONATION' ? 'Send Donation Request' : 'Send Borrowing Request'}"/>
                        </h3>
                        <form action="${pageContext.request.contextPath}/requests/create" method="post">
                            <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                            <input type="hidden" name="resourceId" value="${resource.resourceId}">
                            <div class="form-group">
                                <label for="message">Why do you need this item &amp; preferred pickup time?</label>
                                <textarea id="message" name="message" class="form-control" required minlength="5" maxlength="500"
                                          placeholder="Hi! I live nearby and would love to pick this up..."></textarea>
                            </div>
                            <button type="submit" class="btn btn-primary btn-lg" style="width: 100%;">
                                <c:out value="${resource.resourceType == 'DONATION' ? 'Request Donation' : 'Request to Borrow'}"/>
                            </button>
                        </form>
                    </c:otherwise>
                </c:choose>
            </aside>

            <c:if test="${not empty sessionScope.currentUser and sessionScope.currentUser.userId != resource.ownerId}">
                <div class="card">
                    <details>
                        <summary style="cursor: pointer; font-weight: 600; color: var(--red-600);">
                            Report Inappropriate Listing or Issue
                        </summary>
                        <form action="${pageContext.request.contextPath}/reports/submit" method="post" style="margin-top: 0.9rem;">
                            <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                            <input type="hidden" name="resourceId" value="${resource.resourceId}">
                            <input type="hidden" name="reportedUserId" value="${resource.ownerId}">
                            <div class="form-group">
                                <label for="reason">Reason</label>
                                <select id="reason" name="reason" class="form-control" required>
                                    <option value="Commercial selling attempt">Commercial selling attempt</option>
                                    <option value="Misleading or inaccurate description">Misleading or inaccurate description</option>
                                    <option value="Inappropriate or unsafe item">Inappropriate or unsafe item</option>
                                    <option value="Suspicious behavior">Suspicious behavior</option>
                                </select>
                            </div>
                            <div class="form-group">
                                <label for="details">Details</label>
                                <textarea id="details" name="details" class="form-control" required minlength="10" maxlength="600"
                                          placeholder="Explain what seems wrong so moderators can review..."></textarea>
                            </div>
                            <button type="submit" class="btn btn-danger btn-sm">Submit Report</button>
                        </form>
                    </details>
                </div>
            </c:if>
        </div>
    </div>
</div>

<%@ include file="/WEB-INF/jsp/fragments/footer.jspf" %>
