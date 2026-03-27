package com.pharmaledger.controllers;

import com.pharmaledger.dao.UserDAO;
import com.pharmaledger.dto.UserDTO;
import com.pharmaledger.utils.Constants;

import javax.servlet.*;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;

/**
 * Controller xác thực: đăng nhập / đăng xuất
 */
@WebServlet(name = "AuthController", urlPatterns = { "/controller/AuthController" })
public class AuthController extends HttpServlet {

    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String action = req.getParameter("action");
        if (action == null)
            action = "";

        switch (action) {
            case Constants.ACTION_LOGOUT:
                handleLogout(req, resp);
                break;
            default:
                // Hiển thị form đăng nhập
                req.getRequestDispatcher(Constants.PAGE_LOGIN).forward(req, resp);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String action = req.getParameter("action");
        if (Constants.ACTION_LOGIN.equals(action)) {
            handleLogin(req, resp);
        } else {
            resp.sendRedirect(req.getContextPath()
                    + MainController.buildRedirectUrl(Constants.CONTROLLER_LOGIN, null));
        }
    }

    // ===================== LOGIN =====================
    private void handleLogin(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String username = req.getParameter("username");
        String password = req.getParameter("password");

        try {
            UserDTO user = userDAO.findByUsernameAndPassword(username, password);
            if (user != null) {
                HttpSession session = req.getSession(true);
                session.setAttribute(Constants.SESSION_USER, user);
                session.setAttribute(Constants.SESSION_ROLE, user.getRoleId());
                session.setMaxInactiveInterval(30 * 60); // 30 phút
                System.out.println("[AuthController] login ok user=" + username
                        + " sessionId=" + session.getId()
                        + " role=" + user.getRoleId());
                String target = req.getContextPath()
                        + MainController.buildRedirectUrl(Constants.CONTROLLER_INVENTORY, "Dashboard");
                resp.sendRedirect(resp.encodeRedirectURL(target));
            } else {
                System.out.println("[AuthController] login failed user=" + username);
                req.setAttribute(Constants.ATTR_ERROR, "Tên đăng nhập hoặc mật khẩu không đúng!");
                req.getRequestDispatcher(Constants.PAGE_LOGIN).forward(req, resp);
            }
        } catch (Exception e) {
            e.printStackTrace();
            req.setAttribute(Constants.ATTR_ERROR, "Lỗi hệ thống: " + e.getMessage());
            req.getRequestDispatcher(Constants.PAGE_LOGIN).forward(req, resp);
        }
    }

    // ===================== LOGOUT =====================
    private void handleLogout(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {
        HttpSession session = req.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        resp.sendRedirect(req.getContextPath()
                + MainController.buildRedirectUrl(Constants.CONTROLLER_LOGIN, null));
    }
}
