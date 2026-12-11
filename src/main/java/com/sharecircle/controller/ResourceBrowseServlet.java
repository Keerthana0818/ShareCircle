package com.sharecircle.controller;

import com.sharecircle.dao.CategoryDAO;
import com.sharecircle.dao.ResourceDAO;
import com.sharecircle.model.Resource;
import com.sharecircle.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/**
 * Handles resource discovery, keyword searching, and multi-attribute filtering.
 */
@WebServlet("/resources")
public class ResourceBrowseServlet extends HttpServlet {

    private final ResourceDAO resourceDAO = new ResourceDAO();
    private final CategoryDAO categoryDAO = new CategoryDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        ServletHelper.populateNavNotifications(request);

        String keyword = ValidationUtil.trimToNull(request.getParameter("q"));
        Integer categoryId = ValidationUtil.parsePositiveInt(request.getParameter("categoryId"));
        String location = ValidationUtil.trimToNull(request.getParameter("location"));
        String availability = ValidationUtil.trimToNull(request.getParameter("availability"));
        String resourceType = ValidationUtil.trimToNull(request.getParameter("type"));

        if (availability != null && !ValidationUtil.isValidAvailability(availability)) {
            availability = null;
        }
        if (resourceType != null && !ValidationUtil.isValidResourceType(resourceType)) {
            resourceType = null;
        }

        List<Resource> resources = resourceDAO.searchResources(keyword, categoryId, location, availability, resourceType);

        request.setAttribute("resources", resources);
        request.setAttribute("categories", categoryDAO.findAll());
        request.setAttribute("locations", resourceDAO.findDistinctLocations());
        request.setAttribute("filterKeyword", keyword);
        request.setAttribute("filterCategoryId", categoryId);
        request.setAttribute("filterLocation", location);
        request.setAttribute("filterAvailability", availability);
        request.setAttribute("filterType", resourceType);

        request.getRequestDispatcher("/resources.jsp").forward(request, response);
    }
}
