<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="${editMode ? 'Edit Listing' : 'Share a Resource'} – ShareCircle" scope="request"/>
<%@ include file="/WEB-INF/jsp/fragments/header.jspf" %>

<section class="page-banner">
    <div class="container page-banner-row">
        <div>
            <h1><c:out value="${editMode ? 'Update Resource Listing' : 'Share a Community Resource'}"/></h1>
            <p class="page-subtitle">List an item you are willing to lend or donate to neighbors.</p>
        </div>
        <a href="${pageContext.request.contextPath}/my-resources" class="btn btn-muted">Back to My Listings</a>
    </div>
</section>

<div class="container">
    <div style="max-width: 740px; margin: 0 auto;">
        <div class="form-card">
            <form action="${pageContext.request.contextPath}${editMode ? '/resources/edit' : '/resources/add'}" method="post">
                <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                <c:if test="${editMode}">
                    <input type="hidden" name="resourceId" value="${resource.resourceId}">
                </c:if>

                <div class="form-group">
                    <label for="title">Resource Name</label>
                    <input type="text" id="title" name="title" class="form-control" required minlength="3" maxlength="140"
                           placeholder="e.g., Bosch Cordless Drill Kit or Java Complete Reference"
                           value="<c:out value='${resource.title}'/>">
                </div>

                <div class="grid-2">
                    <div class="form-group">
                        <label for="categoryId">Category</label>
                        <select id="categoryId" name="categoryId" class="form-control" required>
                            <option value="">Select Category</option>
                            <c:forEach var="cat" items="${categories}">
                                <option value="${cat.categoryId}" ${resource.categoryId == cat.categoryId ? 'selected' : ''}>
                                    <c:out value="${cat.name}"/>
                                </option>
                            </c:forEach>
                        </select>
                    </div>

                    <div class="form-group">
                        <label for="itemCondition">Condition</label>
                        <select id="itemCondition" name="itemCondition" class="form-control" required>
                            <option value="NEW" ${resource.itemCondition == 'NEW' ? 'selected' : ''}>Brand New</option>
                            <option value="LIKE_NEW" ${resource.itemCondition == 'LIKE_NEW' ? 'selected' : ''}>Like New</option>
                            <option value="GOOD" ${empty resource.itemCondition or resource.itemCondition == 'GOOD' ? 'selected' : ''}>Good</option>
                            <option value="FAIR" ${resource.itemCondition == 'FAIR' ? 'selected' : ''}>Fair</option>
                        </select>
                    </div>
                </div>

                <div class="grid-2">
                    <div class="form-group">
                        <label for="resourceType">Resource Type</label>
                        <select id="resourceType" name="resourceType" class="form-control" required>
                            <option value="LENDING" ${empty resource.resourceType or resource.resourceType == 'LENDING' ? 'selected' : ''}>Lending (To be returned)</option>
                            <option value="DONATION" ${resource.resourceType == 'DONATION' ? 'selected' : ''}>Donation (Keep permanently)</option>
                        </select>
                    </div>

                    <div class="form-group">
                        <label for="returnPeriodDays">Expected Return Period (Days)</label>
                        <input type="number" id="returnPeriodDays" name="returnPeriodDays" class="form-control"
                               min="1" max="365" placeholder="e.g., 14 (Required for Lending)"
                               value="<c:out value='${resource.returnPeriodDays}'/>">
                        <span class="form-hint">Required for Lending items; ignored automatically for Donations.</span>
                    </div>
                </div>

                <div class="grid-2">
                    <div class="form-group">
                        <label for="location">Pickup Location / Area</label>
                        <input type="text" id="location" name="location" class="form-control" required minlength="2" maxlength="120"
                               placeholder="e.g., Indiranagar"
                               value="<c:out value='${empty resource.location ? sessionScope.currentUser.location : resource.location}'/>">
                    </div>

                    <div class="form-group">
                        <label for="availability">Availability</label>
                        <select id="availability" name="availability" class="form-control" required>
                            <option value="AVAILABLE" ${empty resource.availability or resource.availability == 'AVAILABLE' ? 'selected' : ''}>Available</option>
                            <option value="UNAVAILABLE" ${resource.availability == 'UNAVAILABLE' ? 'selected' : ''}>Unavailable (Paused)</option>
                            <c:if test="${resource.availability == 'RESERVED'}">
                                <option value="RESERVED" selected>Reserved (Active Exchange)</option>
                            </c:if>
                        </select>
                    </div>
                </div>

                <div class="form-group">
                    <label for="description">Description</label>
                    <textarea id="description" name="description" class="form-control" required minlength="10" maxlength="2000"
                              placeholder="Describe condition, included accessories, and convenient pickup timings..."><c:out value="${resource.description}"/></textarea>
                </div>

                <div style="display: flex; gap: 0.75rem; justify-content: flex-end; margin-top: 1.25rem;">
                    <a href="${pageContext.request.contextPath}/my-resources" class="btn btn-muted">Cancel</a>
                    <button type="submit" class="btn btn-primary btn-lg">
                        <c:out value="${editMode ? 'Save Changes' : 'Publish Resource'}"/>
                    </button>
                </div>
            </form>
        </div>
    </div>
</div>

<%@ include file="/WEB-INF/jsp/fragments/footer.jspf" %>
