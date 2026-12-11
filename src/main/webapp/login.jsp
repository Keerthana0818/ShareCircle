<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Sign In – ShareCircle" scope="request"/>
<%@ include file="/WEB-INF/jsp/fragments/header.jspf" %>

<div class="container">
    <div class="auth-wrapper">
        <div class="form-card">
            <div class="tab-bar" style="margin-bottom: 1.25rem;">
                <a href="${pageContext.request.contextPath}/login?mode=user"
                   class="tab-link ${loginMode != 'admin' ? 'active' : ''}">Member Login</a>
                <a href="${pageContext.request.contextPath}/login?mode=admin"
                   class="tab-link ${loginMode == 'admin' ? 'active' : ''}">Administrator Login</a>
            </div>

            <h1 style="font-size: 1.55rem; margin-bottom: 0.35rem;">
                <c:choose>
                    <c:when test="${loginMode == 'admin'}">Administrator Sign In</c:when>
                    <c:otherwise>Welcome Back to ShareCircle</c:otherwise>
                </c:choose>
            </h1>
            <p style="color: var(--grey-500); margin-bottom: 1.4rem;">
                <c:choose>
                    <c:when test="${loginMode == 'admin'}">Sign in with your administrator credentials to manage users, listings, and reports.</c:when>
                    <c:otherwise>Sign in to manage your shared items, borrowing requests, and notifications.</c:otherwise>
                </c:choose>
            </p>

            <form action="${pageContext.request.contextPath}/login" method="post">
                <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                <input type="hidden" name="loginMode" value="<c:out value='${loginMode}'/>">

                <div class="form-group">
                    <label for="email">Email Address</label>
                    <input type="email" id="email" name="email" class="form-control" required maxlength="150"
                           placeholder="you@example.com" value="<c:out value='${formEmail}'/>">
                </div>

                <div class="form-group">
                    <label for="password">Password</label>
                    <input type="password" id="password" name="password" class="form-control" required
                           placeholder="Enter your password">
                </div>

                <button type="submit" class="btn btn-primary btn-lg" style="width: 100%; margin-top: 0.4rem;">
                    <c:choose>
                        <c:when test="${loginMode == 'admin'}">Sign In as Administrator</c:when>
                        <c:otherwise>Sign In</c:otherwise>
                    </c:choose>
                </button>
            </form>

            <c:if test="${loginMode != 'admin'}">
                <p style="text-align: center; color: var(--grey-500); margin: 1.25rem 0 0; font-size: 0.92rem;">
                    New to ShareCircle? <a href="${pageContext.request.contextPath}/register">Register for free</a>
                </p>
            </c:if>
        </div>
    </div>
</div>

<%@ include file="/WEB-INF/jsp/fragments/footer.jspf" %>
