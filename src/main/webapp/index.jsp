<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="ShareCircle – Community Resource Sharing Network" scope="request"/>
<%@ include file="/WEB-INF/jsp/fragments/header.jspf" %>

<section class="hero">
    <div class="container hero-grid">
        <div>
            <span class="hero-eyebrow">Community-Powered &bull; Zero Commerce &bull; Zero Waste</span>
            <h1>Share What You Have. Borrow What You Need.</h1>
            <p>
                ShareCircle connects neighbors to lend, borrow, and donate everyday books, tools, electronics,
                household items, and sports gear&mdash;saving money, cutting clutter, and strengthening local trust.
            </p>
            <div class="hero-cta">
                <c:choose>
                    <c:when test="${not empty sessionScope.currentUser}">
                        <a class="btn btn-hero-light btn-lg" href="${pageContext.request.contextPath}/resources">Explore Resources</a>
                        <a class="btn btn-hero-outline btn-lg" href="${pageContext.request.contextPath}/resources/add">List a Resource</a>
                    </c:when>
                    <c:otherwise>
                        <a class="btn btn-hero-light btn-lg" href="${pageContext.request.contextPath}/register">Join ShareCircle</a>
                        <a class="btn btn-hero-outline btn-lg" href="${pageContext.request.contextPath}/login">Member Login</a>
                        <a class="btn btn-hero-outline btn-lg" href="${pageContext.request.contextPath}/resources">Browse Listings</a>
                    </c:otherwise>
                </c:choose>
            </div>
        </div>

        <aside class="hero-impact-card">
            <h3>Live Community Impact</h3>
            <div class="impact-mini-grid">
                <div class="impact-mini-stat">
                    <span class="num"><c:out value="${stats.activeUsers}"/></span>
                    <span class="lbl">Active Neighbors</span>
                </div>
                <div class="impact-mini-stat">
                    <span class="num"><c:out value="${stats.availableResources}"/></span>
                    <span class="lbl">Ready to Share</span>
                </div>
                <div class="impact-mini-stat">
                    <span class="num"><c:out value="${stats.completedExchanges}"/></span>
                    <span class="lbl">Successful Exchanges</span>
                </div>
                <div class="impact-mini-stat">
                    <span class="num"><c:out value="${stats.fulfillmentRatePercent}"/>%</span>
                    <span class="lbl">Fulfillment Rate</span>
                </div>
            </div>
        </aside>
    </div>
</section>

<section class="section">
    <div class="container">
        <div class="section-header">
            <div>
                <h2>How ShareCircle Works</h2>
                <p>Simple, trustworthy neighborhood sharing in three steps.</p>
            </div>
        </div>
        <div class="grid-3">
            <div class="card">
                <span class="step-number">1</span>
                <h3>List or Discover</h3>
                <p style="color: var(--grey-500); margin-bottom: 0;">
                    Share unused books, tools, chargers, or household items for lending or donation, or filter nearby listings by category and locality.
                </p>
            </div>
            <div class="card">
                <span class="step-number">2</span>
                <h3>Request &amp; Coordinate</h3>
                <p style="color: var(--grey-500); margin-bottom: 0;">
                    Send a borrowing or donation request with a quick note. Owners review requester profiles and reserve the item exclusively upon acceptance.
                </p>
            </div>
            <div class="card">
                <span class="step-number">3</span>
                <h3>Exchange &amp; Build Trust</h3>
                <p style="color: var(--grey-500); margin-bottom: 0;">
                    Track handover and return dates smoothly. Completed exchanges earn verified community reviews and strengthen neighborhood trust scores.
                </p>
            </div>
        </div>
    </div>
</section>

<section class="section">
    <div class="container">
        <div class="section-header">
            <div>
                <h2>Featured Community Resources</h2>
                <p>Popular items currently available across local neighborhoods.</p>
            </div>
            <a class="btn btn-secondary btn-sm" href="${pageContext.request.contextPath}/resources">Browse All Resources</a>
        </div>
        <div class="resource-grid">
            <c:forEach var="cardItem" items="${featuredResources}">
                <%@ include file="/WEB-INF/jsp/fragments/resourceCard.jspf" %>
            </c:forEach>
            <c:if test="${empty featuredResources}">
                <div class="empty-state">No featured resources are available right now.</div>
            </c:if>
        </div>
    </div>
</section>

<section class="section">
    <div class="container">
        <div class="section-header">
            <div>
                <h2>Recently Added Listings</h2>
                <p>Fresh items shared by neighbors this week.</p>
            </div>
            <a class="btn btn-muted btn-sm" href="${pageContext.request.contextPath}/resources">Filter by Category</a>
        </div>
        <div class="resource-grid">
            <c:forEach var="cardItem" items="${recentResources}">
                <%@ include file="/WEB-INF/jsp/fragments/resourceCard.jspf" %>
            </c:forEach>
        </div>
    </div>
</section>

<section class="section">
    <div class="container">
        <div class="section-header">
            <div>
                <h2>Why Community Sharing Matters</h2>
                <p>Every shared item avoids duplicate manufacturing and strengthens local bonds.</p>
            </div>
        </div>
        <div class="grid-4">
            <div class="card">
                <div class="icon-circle" aria-hidden="true">
                    <svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                        <path d="M12 22s8-4 8-10V5l-8-3-8 3v7c0 6 8 10 8 10z"/>
                    </svg>
                </div>
                <h3>Verified Trust</h3>
                <p style="color: var(--grey-500); font-size: 0.9rem; margin: 0;">
                    Reviews are restricted strictly to completed exchanges, keeping member trust scores authentic.
                </p>
            </div>
            <div class="card">
                <div class="icon-circle" aria-hidden="true">
                    <svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                        <path d="M3 6h18M7 12h10M10 18h4"/>
                    </svg>
                </div>
                <h3>Reduce Waste</h3>
                <p style="color: var(--grey-500); font-size: 0.9rem; margin: 0;">
                    Extend the useful life of tools, textbooks, and electronics instead of letting them sit idle.
                </p>
            </div>
            <div class="card">
                <div class="icon-circle" aria-hidden="true">
                    <svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                        <circle cx="12" cy="12" r="10"/><path d="M12 6v6l4 2"/>
                    </svg>
                </div>
                <h3>Smart Savings</h3>
                <p style="color: var(--grey-500); font-size: 0.9rem; margin: 0;">
                    Borrow specialized equipment for a weekend project rather than purchasing items used once.
                </p>
            </div>
            <div class="card">
                <div class="icon-circle" aria-hidden="true">
                    <svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                        <path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2"/><circle cx="9" cy="7" r="4"/>
                        <path d="M23 21v-2a4 4 0 0 0-3-3.87"/><path d="M16 3.13a4 4 0 0 1 0 7.75"/>
                    </svg>
                </div>
                <h3>Connected Communities</h3>
                <p style="color: var(--grey-500); font-size: 0.9rem; margin: 0;">
                    Meet neighbors in your own locality and turn everyday generosity into a community habit.
                </p>
            </div>
        </div>
    </div>
</section>

<%@ include file="/WEB-INF/jsp/fragments/footer.jspf" %>
