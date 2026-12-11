<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Community Demand Intelligence – ShareCircle" scope="request"/>
<%@ include file="/WEB-INF/jsp/fragments/header.jspf" %>

<section class="page-banner">
    <div class="container page-banner-row">
        <div>
            <h1>Community Demand Intelligence</h1>
            <p class="page-subtitle">Real-time supply, demand, and shortage analytics computed from community requests using Java &amp; SQL.</p>
        </div>
        <a href="${pageContext.request.contextPath}/resources/add" class="btn btn-primary">+ Help Fill a Gap</a>
    </div>
</section>

<div class="container">
    <div class="grid-4" style="margin-bottom: 1.75rem;">
        <div class="stat-card">
            <div class="stat-value"><c:out value="${report.communityStats.totalResources}"/></div>
            <div class="stat-label">Total Active Listings (<c:out value="${report.communityStats.lendingResources}"/> Lending / <c:out value="${report.communityStats.donationResources}"/> Donation)</div>
        </div>
        <div class="stat-card">
            <div class="stat-value"><c:out value="${report.communityStats.totalRequests}"/></div>
            <div class="stat-label">Total Community Requests (<c:out value="${report.communityStats.pendingRequests}"/> Pending)</div>
        </div>
        <div class="stat-card">
            <div class="stat-value"><c:out value="${report.communityStats.completedExchanges}"/></div>
            <div class="stat-label">Completed Exchanges</div>
        </div>
        <div class="stat-card">
            <div class="stat-value"><c:out value="${report.communityStats.fulfillmentRatePercent}"/>%</div>
            <div class="stat-label">Request Fulfillment Rate</div>
        </div>
    </div>

    <div class="grid-2" style="margin-bottom: 1.75rem; align-items: start;">
        <section class="card">
            <h2 style="font-size: 1.2rem; margin-bottom: 0.25rem;">Most Requested Resources</h2>
            <p style="color: var(--grey-500); font-size: 0.88rem; margin-bottom: 1.15rem;">
                Items generating the highest total and pending demand across the community.
            </p>
            <c:choose>
                <c:when test="${not empty report.mostRequestedResources}">
                    <c:forEach var="item" items="${report.mostRequestedResources}">
                        <div class="bar-row">
                            <div class="bar-header">
                                <span>
                                    <a href="${pageContext.request.contextPath}/resource?id=${item.id}">
                                        <strong><c:out value="${item.label}"/></strong>
                                    </a>
                                    <span style="font-size: 0.8rem; color: var(--grey-500);">(<c:out value="${item.categoryName}"/>)</span>
                                </span>
                                <strong><c:out value="${item.requestCount}"/> req (<c:out value="${item.pendingCount}"/> waiting)</strong>
                            </div>
                            <div class="bar-track">
                                <div class="bar-fill" style="width: ${item.barPercentage}%;"></div>
                            </div>
                        </div>
                    </c:forEach>
                </c:when>
                <c:otherwise>
                    <p style="color: var(--grey-500);">No request activity recorded yet.</p>
                </c:otherwise>
            </c:choose>
        </section>

        <section class="card">
            <h2 style="font-size: 1.2rem; margin-bottom: 0.25rem;">Categories with Highest Demand</h2>
            <p style="color: var(--grey-500); font-size: 0.88rem; margin-bottom: 1.15rem;">
                Aggregated request volume across every resource category.
            </p>
            <c:forEach var="cat" items="${report.highestDemandCategories}">
                <div class="bar-row">
                    <div class="bar-header">
                        <strong><c:out value="${cat.label}"/></strong>
                        <span><strong><c:out value="${cat.requestCount}"/></strong> requests &bull; <c:out value="${cat.availableCount}"/> available</span>
                    </div>
                    <div class="bar-track">
                        <div class="bar-fill" style="width: ${cat.barPercentage}%;"></div>
                    </div>
                </div>
            </c:forEach>
        </section>
    </div>

    <div class="grid-2" style="align-items: start;">
        <section class="card">
            <h2 style="font-size: 1.2rem; margin-bottom: 0.25rem;">Resources with Insufficient Availability</h2>
            <p style="color: var(--grey-500); font-size: 0.88rem; margin-bottom: 1rem;">
                Items where active demand exceeds available community supply&mdash;great candidates for new listings.
            </p>
            <c:choose>
                <c:when test="${not empty report.insufficientAvailabilityResources}">
                    <c:forEach var="gap" items="${report.insufficientAvailabilityResources}">
                        <div class="bar-row" style="padding-bottom: 0.75rem; border-bottom: 1px solid var(--grey-100);">
                            <div class="bar-header">
                                <strong><c:out value="${gap.label}"/></strong>
                                <span class="badge badge-amber">Shortage Gap: <c:out value="${gap.shortageGap}"/></span>
                            </div>
                            <p style="font-size: 0.84rem; color: var(--grey-500); margin: 0 0 0.45rem;">
                                <c:out value="${gap.categoryName}"/> &bull; <c:out value="${gap.insightNote}"/>
                            </p>
                            <div class="bar-track">
                                <div class="bar-fill bar-fill-amber" style="width: ${gap.barPercentage}%;"></div>
                            </div>
                        </div>
                    </c:forEach>
                </c:when>
                <c:otherwise>
                    <p style="color: var(--grey-500); margin: 0;">Supply currently meets active demand across all listings!</p>
                </c:otherwise>
            </c:choose>
        </section>

        <section class="card">
            <h2 style="font-size: 1.2rem; margin-bottom: 0.25rem;">Most Frequently Available Supply</h2>
            <p style="color: var(--grey-500); font-size: 0.88rem; margin-bottom: 1rem;">
                Categories with the highest number of immediately borrowable or donatable items.
            </p>
            <c:forEach var="sup" items="${report.mostAvailableResources}">
                <div class="bar-row">
                    <div class="bar-header">
                        <strong><c:out value="${sup.label}"/></strong>
                        <span><strong><c:out value="${sup.availableCount}"/></strong> available of <c:out value="${sup.totalSupplyCount}"/> listed</span>
                    </div>
                    <div class="bar-track">
                        <div class="bar-fill" style="width: ${sup.barPercentage}%;"></div>
                    </div>
                </div>
            </c:forEach>
        </section>
    </div>
</div>

<%@ include file="/WEB-INF/jsp/fragments/footer.jspf" %>
