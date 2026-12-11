<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Contact Us – ShareCircle" scope="request"/>
<%@ include file="/WEB-INF/jsp/fragments/header.jspf" %>

<section class="page-banner">
    <div class="container">
        <h1>Contact ShareCircle Coordinators</h1>
        <p class="page-subtitle">Questions, neighborhood chapter requests, or support inquiries? Reach out directly.</p>
    </div>
</section>

<div class="container">
    <div class="grid-2" style="align-items: start;">
        <div class="form-card">
            <h2 style="font-size: 1.25rem; margin-bottom: 1rem;">Send a Message</h2>
            <form action="${pageContext.request.contextPath}/contact" method="post">
                <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">

                <div class="form-group">
                    <label for="name">Your Name</label>
                    <input type="text" id="name" name="name" class="form-control" required minlength="2" maxlength="100"
                           value="<c:out value='${empty formName ? sessionScope.currentUser.fullName : formName}'/>">
                </div>

                <div class="form-group">
                    <label for="email">Email Address</label>
                    <input type="email" id="email" name="email" class="form-control" required maxlength="150"
                           value="<c:out value='${empty formEmail ? sessionScope.currentUser.email : formEmail}'/>">
                </div>

                <div class="form-group">
                    <label for="subject">Subject</label>
                    <input type="text" id="subject" name="subject" class="form-control" required minlength="3" maxlength="100"
                           placeholder="e.g., Start a chapter in our apartment block"
                           value="<c:out value='${formSubject}'/>">
                </div>

                <div class="form-group">
                    <label for="message">Message</label>
                    <textarea id="message" name="message" class="form-control" required minlength="10" maxlength="400"
                              placeholder="How can our community coordinators help?"><c:out value="${formMessage}"/></textarea>
                </div>

                <button type="submit" class="btn btn-primary btn-lg">Send Inquiry</button>
            </form>
        </div>

        <div class="card">
            <h2 style="font-size: 1.25rem; margin-bottom: 0.75rem;">Community Hub Details</h2>
            <p style="color: var(--grey-700);">
                <strong>Support Email:</strong> support@sharecircle.org<br>
                <strong>Community Hours:</strong> Monday &ndash; Saturday, 9:00 AM &ndash; 6:00 PM<br>
                <strong>Neighborhood Chapters:</strong> Indiranagar, Koramangala, Jayanagar &amp; surrounding blocks
            </p>
            <hr style="border: 0; border-top: 1px solid var(--grey-100); margin: 1rem 0;">
            <h3 style="font-size: 1.05rem;">Need to flag an issue?</h3>
            <p style="color: var(--grey-500); margin-bottom: 0;">
                Logged-in members can report inappropriate listings directly from any resource details page for fast moderator review.
            </p>
        </div>
    </div>
</div>

<%@ include file="/WEB-INF/jsp/fragments/footer.jspf" %>
