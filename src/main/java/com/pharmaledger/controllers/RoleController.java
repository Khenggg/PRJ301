package com.pharmaledger.controllers;

import com.pharmaledger.utils.Constants;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

@WebServlet(name = "RoleController", urlPatterns = {"/controller/RoleController"})
public class RoleController extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        String role = session != null ? (String) session.getAttribute(Constants.SESSION_ROLE) : null;
        if (!Constants.ROLE_ADMIN.equals(role)) {
            resp.sendRedirect(req.getContextPath()
                    + MainController.buildRedirectUrl(Constants.CONTROLLER_INVENTORY, "Dashboard"));
            return;
        }

        req.getRequestDispatcher(Constants.PAGE_ROLE_LIST).forward(req, resp);
    }
}

