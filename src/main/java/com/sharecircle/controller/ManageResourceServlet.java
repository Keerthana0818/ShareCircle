package com.sharecircle.controller;

import com.sharecircle.dao.CategoryDAO;
import com.sharecircle.dao.RequestDAO;
import com.sharecircle.dao.ResourceDAO;
import com.sharecircle.model.Resource;
import com.sharecircle.model.User;
import com.sharecircle.service.ActionResult;
import com.sharecircle.service.ResourceService;
import com.sharecircle.util.FlashUtil;
import com.sharecircle.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Handles creating, editing, deleting, toggling availability, and viewing owned listings.
 */
@WebServlet(urlPatterns = {
    "/resources/add", "/resources/edit", "/resources/delete",
    "/resources/toggle-availability", "/my-resources"
})
public class ManageResourceServlet extends HttpServlet {

    private final ResourceDAO resourceDAO = new ResourceDAO();
    private final CategoryDAO categoryDAO = new CategoryDAO();
    private final RequestDAO requestDAO = new RequestDAO();
    private final ResourceService resourceService = new ResourceService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User currentUser = ServletHelper.getCurrentUser(request);
        String path = request.getServletPath();

        switch (path) {
            case "/resources/add":
                request.setAttribute("categories", categoryDAO.findAll());
                request.setAttribute("editMode", false);
                request.getRequestDispatcher("/addResource.jsp").forward(request, response);
                break;

            case "/resources/edit":
                Integer resourceId = ValidationUtil.parsePositiveInt(request.getParameter("id"));
                Resource existing = resourceId != null ? resourceDAO.findById(resourceId) : null;
                if (existing == null || existing.getOwnerId() != currentUser.getUserId()) {
                    FlashUtil.setError(request, "Listing not found or you are not the owner.");
                    response.sendRedirect(request.getContextPath() + "/my-resources");
                    return;
                }
                request.setAttribute("categories", categoryDAO.findAll());
                request.setAttribute("resource", existing);
                request.setAttribute("editMode", true);
                request.getRequestDispatcher("/addResource.jsp").forward(request, response);
                break;

            case "/my-resources":
                request.setAttribute("myResources", resourceDAO.findByOwner(currentUser.getUserId()));
                request.setAttribute("incomingRequests", requestDAO.findIncomingForOwner(currentUser.getUserId()));
                request.getRequestDispatcher("/myResources.jsp").forward(request, response);
                break;

            default:
                response.sendRedirect(request.getContextPath() + "/my-resources");
                break;
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User currentUser = ServletHelper.getCurrentUser(request);
        String path = request.getServletPath();

        if ("/resources/add".equals(path) || "/resources/edit".equals(path)) {
            boolean isEdit = "/resources/edit".equals(path);
            Integer resourceId = isEdit ? ValidationUtil.parsePositiveInt(request.getParameter("resourceId")) : 0;
            String title = request.getParameter("title");
            String categoryId = request.getParameter("categoryId");
            String description = request.getParameter("description");
            String condition = request.getParameter("itemCondition");
            String resourceType = request.getParameter("resourceType");
            String availability = request.getParameter("availability");
            String location = request.getParameter("location");
            String returnPeriodDays = request.getParameter("returnPeriodDays");

            ActionResult<Resource> result;
            if (isEdit) {
                if (resourceId == null) {
                    FlashUtil.setError(request, "Invalid listing ID.");
                    response.sendRedirect(request.getContextPath() + "/my-resources");
                    return;
                }
                result = resourceService.updateResource(resourceId, currentUser.getUserId(),
                        title, categoryId, description, condition, resourceType, availability, location, returnPeriodDays);
            } else {
                result = resourceService.createResource(currentUser.getUserId(),
                        title, categoryId, description, condition, resourceType, availability, location, returnPeriodDays);
            }

            if (result.isSuccess()) {
                FlashUtil.setSuccess(request, result.getMessage());
                response.sendRedirect(request.getContextPath() + "/my-resources");
                return;
            }

            // Re-populate form on validation failure
            Resource draft = new Resource();
            if (resourceId != null) draft.setResourceId(resourceId);
            draft.setTitle(title);
            Integer catParsed = ValidationUtil.parsePositiveInt(categoryId);
            if (catParsed != null) draft.setCategoryId(catParsed);
            draft.setDescription(description);
            draft.setItemCondition(condition);
            draft.setResourceType(resourceType);
            draft.setAvailability(availability);
            draft.setLocation(location);
            draft.setReturnPeriodDays(ValidationUtil.parsePositiveInt(returnPeriodDays));

            request.setAttribute("flashError", result.getMessage());
            request.setAttribute("resource", draft);
            request.setAttribute("editMode", isEdit);
            request.setAttribute("categories", categoryDAO.findAll());
            request.getRequestDispatcher("/addResource.jsp").forward(request, response);
            return;
        }

        Integer id = ValidationUtil.parsePositiveInt(request.getParameter("resourceId"));
        if (id == null) {
            FlashUtil.setError(request, "Invalid resource ID.");
            response.sendRedirect(request.getContextPath() + "/my-resources");
            return;
        }

        if ("/resources/delete".equals(path)) {
            ServletHelper.applyFlash(request, resourceService.deleteResource(id, currentUser.getUserId()));
        } else if ("/resources/toggle-availability".equals(path)) {
            ServletHelper.applyFlash(request, resourceService.toggleAvailability(id, currentUser.getUserId()));
        }
        response.sendRedirect(request.getContextPath() + "/my-resources");
    }
}
