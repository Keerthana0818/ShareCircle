<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="About ShareCircle – Community Resource Sharing Network" scope="request"/>
<%@ include file="/WEB-INF/jsp/fragments/header.jspf" %>

<section class="page-banner">
    <div class="container">
        <h1>About ShareCircle</h1>
        <p class="page-subtitle">Building sustainable, cooperative neighborhoods through non-commercial resource sharing.</p>
    </div>
</section>

<div class="container">
    <div class="grid-2" style="margin-bottom: 1.75rem;">
        <article class="card">
            <h2 style="font-size: 1.3rem; margin-bottom: 0.65rem;">Our Mission</h2>
            <p style="color: var(--grey-700);">
                Every household and student room holds items used only a few days a year&mdash;drills, textbooks,
                calculators, HDMI adapters, camping tents, and kitchen appliances. ShareCircle replaces duplicate
                buying with local lending and generosity.
            </p>
            <p style="color: var(--grey-700); margin-bottom: 0;">
                Unlike commercial marketplaces, ShareCircle operates strictly on community trust, verified exchanges,
                and zero monetary transactions.
            </p>
        </article>

        <article class="card">
            <h2 style="font-size: 1.3rem; margin-bottom: 0.65rem;">Community Impact So Far</h2>
            <div class="grid-2" style="gap: 0.85rem;">
                <div class="stat-card">
                    <div class="stat-value"><c:out value="${stats.activeUsers}"/></div>
                    <div class="stat-label">Active Members</div>
                </div>
                <div class="stat-card">
                    <div class="stat-value"><c:out value="${stats.totalResources}"/></div>
                    <div class="stat-label">Shared Listings</div>
                </div>
                <div class="stat-card">
                    <div class="stat-value"><c:out value="${stats.completedExchanges}"/></div>
                    <div class="stat-label">Completed Exchanges</div>
                </div>
                <div class="stat-card">
                    <div class="stat-value"><c:out value="${stats.fulfillmentRatePercent}"/>%</div>
                    <div class="stat-label">Fulfillment Rate</div>
                </div>
            </div>
        </article>
    </div>

    <div class="card">
        <h2 style="font-size: 1.25rem; margin-bottom: 0.75rem;">Community Guidelines</h2>
        <div class="grid-3">
            <div>
                <h3>1. Non-Commercial Only</h3>
                <p style="color: var(--grey-500); margin: 0;">All listings must be free lending or free donations. Selling or rental fees are prohibited.</p>
            </div>
            <div>
                <h3>2. Honest Descriptions</h3>
                <p style="color: var(--grey-500); margin: 0;">Accurately state item condition, included accessories, and expected return timelines.</p>
            </div>
            <div>
                <h3>3. Respect Return Dates</h3>
                <p style="color: var(--grey-500); margin: 0;">Return borrowed items clean and on time to build a strong neighborhood trust score.</p>
            </div>
        </div>
    </div>
</div>

<%@ include file="/WEB-INF/jsp/fragments/footer.jspf" %>
