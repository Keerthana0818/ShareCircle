package com.sharecircle.controller;

import com.sharecircle.service.DemandIntelligenceService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Serves the Community Demand Intelligence analytics view.
 */
@WebServlet("/insights")
public class InsightsServlet extends HttpServlet {

    private final DemandIntelligenceService demandService = new DemandIntelligenceService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("report", demandService.analyzeDemand());
        request.getRequestDispatcher("/communityInsights.jsp").forward(request, response);
    }
}
