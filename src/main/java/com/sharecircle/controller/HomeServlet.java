package com.sharecircle.controller;

import com.sharecircle.dao.CategoryDAO;
import com.sharecircle.dao.ResourceDAO;
import com.sharecircle.service.DemandIntelligenceService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Serves the ShareCircle landing page with featured resources, recent listings, and impact stats.
 */
@WebServlet(urlPatterns = {"/home", ""})
public class HomeServlet extends HttpServlet {

    private final ResourceDAO resourceDAO = new ResourceDAO();
    private final CategoryDAO categoryDAO = new CategoryDAO();
    private final DemandIntelligenceService demandService = new DemandIntelligenceService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        ServletHelper.populateNavNotifications(request);
        request.setAttribute("featuredResources", resourceDAO.findFeatured(6));
        request.setAttribute("recentResources", resourceDAO.findRecent(6));
        request.setAttribute("categories", categoryDAO.findAll());
        request.setAttribute("stats", demandService.getCommunityStats());
        request.getRequestDispatcher("/index.jsp").forward(request, response);
    }
}
