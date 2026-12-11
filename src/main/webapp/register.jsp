<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Create Account – ShareCircle" scope="request"/>
<%@ include file="/WEB-INF/jsp/fragments/header.jspf" %>

<div class="container">
    <div class="auth-wrapper">
        <div class="form-card">
            <h1 style="font-size: 1.6rem; margin-bottom: 0.35rem;">Join ShareCircle</h1>
            <p style="color: var(--grey-500); margin-bottom: 1.4rem;">
                Create your free community account to lend, borrow, and donate resources locally.
            </p>

            <form action="${pageContext.request.contextPath}/register" method="post">
                <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">

                <div class="form-group">
                    <label for="fullName">Full Name</label>
                    <input type="text" id="fullName" name="fullName" class="form-control" required minlength="2" maxlength="100"
                           placeholder="e.g., Ananya Sharma" value="<c:out value='${formFullName}'/>">
                </div>

                <div class="form-group">
                    <label for="email">Email Address</label>
                    <input type="email" id="email" name="email" class="form-control" required maxlength="150"
                           placeholder="you@example.com" value="<c:out value='${formEmail}'/>">
                </div>

                <div class="grid-2">
                    <div class="form-group">
                        <label for="password">Password</label>
                        <input type="password" id="password" name="password" class="form-control" required minlength="6" maxlength="100"
                               placeholder="Minimum 6 characters">
                    </div>
                    <div class="form-group">
                        <label for="confirmPassword">Confirm Password</label>
                        <input type="password" id="confirmPassword" name="confirmPassword" class="form-control" required minlength="6" maxlength="100"
                               placeholder="Re-enter password">
                    </div>
                </div>

                <div class="form-group">
                    <label for="phone">Phone Number</label>
                    <input type="tel" id="phone" name="phone" class="form-control" required minlength="7" maxlength="20"
                           placeholder="e.g., 9845011223" value="<c:out value='${formPhone}'/>">
                </div>

                <div class="grid-2">
                    <div class="form-group">
                        <label for="location">Location / Area</label>
                        <input type="text" id="location" name="location" class="form-control" required minlength="2" maxlength="120"
                               placeholder="e.g., Indiranagar" value="<c:out value='${formLocation}'/>">
                    </div>
                    <div class="form-group">
                        <label for="community">Community / Locality</label>
                        <input type="text" id="community" name="community" class="form-control" required minlength="2" maxlength="120"
                               placeholder="e.g., Greenwood Residency" value="<c:out value='${formCommunity}'/>">
                    </div>
                </div>

                <button type="submit" class="btn btn-primary btn-lg" style="width: 100%; margin-top: 0.4rem;">
                    Create Community Account
                </button>
            </form>

            <p style="text-align: center; color: var(--grey-500); margin: 1.25rem 0 0; font-size: 0.92rem;">
                Already a member? <a href="${pageContext.request.contextPath}/login">Sign in here</a>
            </p>
        </div>
    </div>
</div>

<%@ include file="/WEB-INF/jsp/fragments/footer.jspf" %>
