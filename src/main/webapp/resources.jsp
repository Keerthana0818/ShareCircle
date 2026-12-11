<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Browse Resources – ShareCircle" scope="request"/>
<%@ include file="/WEB-INF/jsp/fragments/header.jspf" %>

<section class="page-banner">
    <div class="container page-banner-row">
        <div>
            <h1>Discover Community Resources</h1>
            <p class="page-subtitle">Search and filter items shared by trusted neighbors for borrowing or donation.</p>
        </div>
        <c:if test="${not empty sessionScope.currentUser and not sessionScope.currentUser.admin}">
            <a href="${pageContext.request.contextPath}/resources/add" class="btn btn-primary">+ Share a Resource</a>
        </c:if>
    </div>
</section>

<div class="container">
    <form action="${pageContext.request.contextPath}/resources" method="get" class="filter-bar">
        <div class="filter-grid">
            <div class="form-group" style="margin-bottom: 0;">
                <label for="q">Search by Name or Keyword</label>
                <input type="text" id="q" name="q" class="form-control" placeholder="e.g., Java, Drill, Calculator..."
                       value="<c:out value='${filterKeyword}'/>">
            </div>

            <div class="form-group" style="margin-bottom: 0;">
                <label for="categoryId">Category</label>
                <select id="categoryId" name="categoryId" class="form-control">
                    <option value="">All Categories</option>
                    <c:forEach var="cat" items="${categories}">
                        <option value="${cat.categoryId}" ${filterCategoryId == cat.categoryId ? 'selected' : ''}>
                            <c:out value="${cat.name}"/>
                        </option>
                    </c:forEach>
                </select>
            </div>

            <div class="form-group" style="margin-bottom: 0;">
                <label for="location">Location</label>
                <select id="location" name="location" class="form-control">
                    <option value="">All Locations</option>
                    <c:forEach var="loc" items="${locations}">
                        <option value="<c:out value='${loc}'/>" ${filterLocation == loc ? 'selected' : ''}>
                            <c:out value="${loc}"/>
                        </option>
                    </c:forEach>
                </select>
            </div>

            <div class="form-group" style="margin-bottom: 0;">
                <label for="availability">Availability</label>
                <select id="availability" name="availability" class="form-control">
                    <option value="">Any Status</option>
                    <option value="AVAILABLE" ${filterAvailability == 'AVAILABLE' ? 'selected' : ''}>Available</option>
                    <option value="RESERVED" ${filterAvailability == 'RESERVED' ? 'selected' : ''}>Reserved</option>
                    <option value="UNAVAILABLE" ${filterAvailability == 'UNAVAILABLE' ? 'selected' : ''}>Unavailable</option>
                </select>
            </div>

            <div class="form-group" style="margin-bottom: 0;">
                <label for="type">Sharing Type</label>
                <select id="type" name="type" class="form-control">
                    <option value="">Lending &amp; Donation</option>
                    <option value="LENDING" ${filterType == 'LENDING' ? 'selected' : ''}>Lending</option>
                    <option value="DONATION" ${filterType == 'DONATION' ? 'selected' : ''}>Donation</option>
                </select>
            </div>

            <div style="display: flex; gap: 0.45rem;">
                <button type="submit" class="btn btn-primary">Search</button>
                <a href="${pageContext.request.contextPath}/resources" class="btn btn-muted">Reset</a>
            </div>
        </div>
    </form>

    <p style="color: var(--grey-500); font-size: 0.9rem; margin-bottom: 1rem;">
        Showing <strong><c:out value="${resources.size()}"/></strong> resource(s)
    </p>

    <c:choose>
        <c:when test="${not empty resources}">
            <div class="resource-grid">
                <c:forEach var="cardItem" items="${resources}">
                    <%@ include file="/WEB-INF/jsp/fragments/resourceCard.jspf" %>
                </c:forEach>
            </div>
        </c:when>
        <c:otherwise>
            <div class="empty-state">
                <h3>No matching resources found</h3>
                <p>Try clearing some filters or searching with a broader keyword.</p>
                <a href="${pageContext.request.contextPath}/resources" class="btn btn-secondary">View All Resources</a>
            </div>
        </c:otherwise>
    </c:choose>
</div>

<%@ include file="/WEB-INF/jsp/fragments/footer.jspf" %>
