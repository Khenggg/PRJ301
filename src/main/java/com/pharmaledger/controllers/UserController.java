package com.pharmaledger.controllers;

import com.pharmaledger.dao.UserDAO;
import com.pharmaledger.dto.UserDTO;
import com.pharmaledger.utils.Constants;

import javax.servlet.*;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * Controller quản lý người dùng (CRUD)
 */
@WebServlet(name = "UserController", urlPatterns = { "/controller/UserController" })
public class UserController extends HttpServlet {

    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String action = req.getParameter("action");
        if (action == null)
            action = Constants.ACTION_LIST;

        try {
            switch (action) {
                case Constants.ACTION_LIST:
                    showList(req, resp);
                    break;
                case Constants.ACTION_CREATE:
                    req.getRequestDispatcher(Constants.PAGE_USER_LIST).forward(req, resp);
                    break;
                case Constants.ACTION_UPDATE:
                    showEditForm(req, resp);
                    break;
                default:
                    showList(req, resp);
            }
        } catch (Exception e) {
            e.printStackTrace();
            req.setAttribute(Constants.ATTR_ERROR, "Lỗi: " + e.getMessage());
            req.getRequestDispatcher(Constants.PAGE_USER_LIST).forward(req, resp);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String action = req.getParameter("action");
        if (action == null)
            action = "";

        try {
            switch (action) {
                case Constants.ACTION_CREATE:
                    createUser(req, resp);
                    break;
                case Constants.ACTION_UPDATE:
                    updateUser(req, resp);
                    break;
                case Constants.ACTION_DELETE:
                    deleteUser(req, resp);
                    break;
                default:
                    resp.sendRedirect(req.getContextPath()
                            + MainController.buildRedirectUrl(Constants.CONTROLLER_USER, Constants.ACTION_LIST));
            }
        } catch (Exception e) {
            e.printStackTrace();
            req.setAttribute(Constants.ATTR_ERROR, "Lỗi: " + e.getMessage());
            req.getRequestDispatcher(Constants.PAGE_USER_LIST).forward(req, resp);
        }
    }

    private void showList(HttpServletRequest req, HttpServletResponse resp)
            throws Exception, ServletException, IOException {
        List<UserDTO> list = userDAO.findAll();
        req.setAttribute(Constants.ATTR_LIST, list);
        req.getRequestDispatcher(Constants.PAGE_USER_LIST).forward(req, resp);
    }

    private void showEditForm(HttpServletRequest req, HttpServletResponse resp)
            throws Exception, ServletException, IOException {
        int id = Integer.parseInt(req.getParameter("userId"));
        UserDTO user = userDAO.findById(id);
        req.setAttribute(Constants.ATTR_ITEM, user);
        req.getRequestDispatcher(Constants.PAGE_USER_LIST).forward(req, resp);
    }

    private void createUser(HttpServletRequest req, HttpServletResponse resp)
            throws Exception, IOException {
        UserDTO u = buildFromRequest(req);
        userDAO.insert(u);
        resp.sendRedirect(req.getContextPath()
                + MainController.buildRedirectUrl(Constants.CONTROLLER_USER, Constants.ACTION_LIST,
                        Constants.ATTR_SUCCESS + "=" + urlEncode("Tạo người dùng thành công")));
    }

    private void updateUser(HttpServletRequest req, HttpServletResponse resp)
            throws Exception, IOException {
        UserDTO u = buildFromRequest(req);
        u.setUserId(Integer.parseInt(req.getParameter("userId")));
        userDAO.update(u);
        resp.sendRedirect(req.getContextPath()
                + MainController.buildRedirectUrl(Constants.CONTROLLER_USER, Constants.ACTION_LIST,
                        Constants.ATTR_SUCCESS + "=" + urlEncode("Cập nhật thành công")));
    }

    private void deleteUser(HttpServletRequest req, HttpServletResponse resp)
            throws Exception, IOException {
        int id = Integer.parseInt(req.getParameter("userId"));
        userDAO.deactivate(id);
        resp.sendRedirect(req.getContextPath()
                + MainController.buildRedirectUrl(Constants.CONTROLLER_USER, Constants.ACTION_LIST,
                        Constants.ATTR_SUCCESS + "=" + urlEncode("Vô hiệu hóa thành công")));
    }

    private UserDTO buildFromRequest(HttpServletRequest req) {
        UserDTO u = new UserDTO();
        u.setUsername(req.getParameter("username"));
        u.setPassword(req.getParameter("password"));
        u.setFullname(req.getParameter("fullname"));
        u.setEmail(req.getParameter("email"));
        u.setPhone(req.getParameter("phone"));
        u.setRoleId(req.getParameter("roleId"));
        return u;
    }

    private static String urlEncode(String v) {
        return URLEncoder.encode(v == null ? "" : v, StandardCharsets.UTF_8);
    }
}
