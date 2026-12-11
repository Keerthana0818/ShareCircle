<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="${profileUser.fullName} – Profile – ShareCircle" scope="request"/>
<%@ include file="/WEB-INF/jsp/fragments/header.jspf" %>

<section class="page-banner">
    <div class="container page-banner-row">
        <div>
            <h1><c:out value="${profileUser.fullName}"/></h1>
            <p class="page-subtitle">
                <c:out value="${profileUser.community}"/> &bull; <c:out value="${profileUser.location}"/>
                &bull; Member since <fmt:formatDate value="${profileUser.createdAt}" pattern="MMM yyyy"/>
            </p>
        </div>
        <div style="display: flex; gap: 0.75rem; align-items: center; flex-wrap: wrap;">
            <span class="trust-pill">&#9733; Trust Score: <c:out value="${profileUser.trustScore}"/> / 5.00</span>
            <span class="badge badge-green"><c:out value="${profileUser.completedExchanges}"/> Successful Exchanges</span>
        </div>
    </div>
</section>

<div class="container">
    <div class="grid-2" style="align-items: start; margin-bottom: 2rem;">
        <div>
            <c:if test="${isOwnProfile}">
                <div class="card" style="margin-bottom: 1.25rem;">
                    <h2 style="font-size: 1.2rem; margin-bottom: 1rem;">Edit Profile Details</h2>
                    <form action="${pageContext.request.contextPath}/profile/update" method="post">
                        <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                        <div class="form-group">
                            <label for="fullName">Full Name</label>
                            <input type="text" id="fullName" name="fullName" class="form-control" required minlength="2" maxlength="100"
                                   value="<c:out value='${profileUser.fullName}'/>">
                        </div>
                        <div class="form-group">
                            <label>Email Address</label>
                            <input type="email" class="form-control" value="<c:out value='${profileUser.email}'/>" disabled>
                        </div>
                        <div class="form-group">
                            <label for="phone">Phone Number</label>
                            <input type="tel" id="phone" name="phone" class="form-control" required minlength="7" maxlength="20"
                                   value="<c:out value='${profileUser.phone}'/>">
                        </div>
                        <div class="grid-2">
                            <div class="form-group">
                                <label for="location">Location</label>
                                <input type="text" id="location" name="location" class="form-control" required minlength="2" maxlength="120"
                                       value="<c:out value='${profileUser.location}'/>">
                            </div>
                            <div class="form-group">
                                <label for="community">Community / Locality</label>
                                <input type="text" id="community" name="community" class="form-control" required minlength="2" maxlength="120"
                                       value="<c:out value='${profileUser.community}'/>">
                            </div>
                        </div>
                        <button type="submit" class="btn btn-primary">Save Profile</button>
                    </form>
                </div>

                <div class="card">
                    <h2 style="font-size: 1.2rem; margin-bottom: 1rem;">Change Password</h2>
                    <form action="${pageContext.request.contextPath}/profile/password" method="post">
                        <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                        <div class="form-group">
                            <label for="currentPassword">Current Password</label>
                            <input type="password" id="currentPassword" name="currentPassword" class="form-control" required>
                        </div>
                        <div class="grid-2">
                            <div class="form-group">
                                <label for="newPassword">New Password</label>
                                <input type="password" id="newPassword" name="newPassword" class="form-control" required minlength="6" maxlength="100">
                            </div>
                            <div class="form-group">
                                <label for="confirmPassword">Confirm New Password</label>
                                <input type="password" id="confirmPassword" name="confirmPassword" class="form-control" required minlength="6" maxlength="100">
                            </div>
                        </div>
                        <button type="submit" class="btn btn-secondary">Update Password</button>
                    </form>
                </div>
            </c:if>

            <c:if test="${not isOwnProfile}">
                <div class="card" style="margin-bottom: 1.25rem;">
                    <h2 style="font-size: 1.2rem; margin-bottom: 0.75rem;">Member Overview</h2>
                    <p style="color: var(--grey-700);">
                        <strong>Location:</strong> <c:out value="${profileUser.location}"/><br>
                        <strong>Community:</strong> <c:out value="${profileUser.community}"/><br>
                        <strong>Successful Exchanges:</strong> <c:out value="${profileUser.completedExchanges}"/><br>
                        <strong>Community Trust Score:</strong> <c:out value="${profileUser.trustScore}"/> / 5.00
                    </p>
                    <details>
                        <summary style="cursor: pointer; font-weight: 600; color: var(--red-600);">Report Suspicious Behavior</summary>
                        <form action="${pageContext.request.contextPath}/reports/submit" method="post" style="margin-top: 0.85rem;">
                            <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                            <input type="hidden" name="reportedUserId" value="${profileUser.userId}">
                            <div class="form-group">
                                <label>Reason</label>
                                <select name="reason" class="form-control" required>
                                    <option value="Suspicious behavior">Suspicious behavior</option>
                                    <option value="Unreturned borrowed item">Unreturned borrowed item</option>
                                    <option value="Commercial solicitation">Commercial solicitation</option>
                                </select>
                            </div>
                            <div class="form-group">
                                <label>Details</label>
                                <textarea name="details" class="form-control" required minlength="10" maxlength="600"
                                          placeholder="Describe what happened..."></textarea>
                            </div>
                            <button type="submit" class="btn btn-danger btn-sm">Submit Report</button>
                        </form>
                    </details>
                </div>
            </c:if>
        </div>

        <div class="card">
            <h2 style="font-size: 1.2rem; margin-bottom: 0.85rem;">Community Reviews (<c:out value="${reviews.size()}"/>)</h2>
            <c:choose>
                <c:when test="${not empty reviews}">
                    <c:forEach var="rv" items="${reviews}">
                        <div style="border-top: 1px solid var(--grey-100); padding: 0.85rem 0;">
                            <div style="display: flex; justify-content: space-between; align-items: center;">
                                <strong><c:out value="${rv.reviewerName}"/></strong>
                                <span class="trust-pill">&#9733; <c:out value="${rv.rating}"/> / 5</span>
                            </div>
                            <p style="margin: 0.35rem 0; color: var(--grey-700);">"<c:out value="${rv.comment}"/>"</p>
                            <div style="font-size: 0.8rem; color: var(--grey-500);">
                                Resource: <c:out value="${rv.resourceTitle}"/> &bull;
                                <fmt:formatDate value="${rv.createdAt}" pattern="dd MMM yyyy"/>
                            </div>
                        </div>
                    </c:forEach>
                </c:when>
                <c:otherwise>
                    <p style="color: var(--grey-500); margin: 0;">No exchange reviews yet.</p>
                </c:otherwise>
            </c:choose>
        </div>
    </div>

    <section>
        <h2 style="font-size: 1.25rem; margin-bottom: 0.9rem;">Resources Shared by <c:out value="${profileUser.fullName}"/></h2>
        <c:choose>
            <c:when test="${not empty memberListings}">
                <div class="resource-grid">
                    <c:forEach var="cardItem" items="${memberListings}">
                        <%@ include file="/WEB-INF/jsp/fragments/resourceCard.jspf" %>
                    </c:forEach>
                </div>
            </c:when>
            <c:otherwise>
                <div class="empty-state">No active listings from this member.</div>
            </c:otherwise>
        </c:choose>
    </section>
</div>

<%@ include file="/WEB-INF/jsp/fragments/footer.jspf" %>
