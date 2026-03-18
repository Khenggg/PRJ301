package com.pharmaledger.controllers;

import com.pharmaledger.dao.NotificationChannelDAO;
import com.pharmaledger.dao.UserDAO;
import com.pharmaledger.dto.NotificationChannelDTO;
import com.pharmaledger.dto.UserDTO;
import com.pharmaledger.utils.Constants;

import javax.servlet.*;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.util.List;

/**
 * Controller quản lý kênh thông báo (Email, Telegram, SMS)
 */
@WebServlet(name = "NotificationChannelController", urlPatterns = { "/controller/NotificationChannelController" })
public class NotificationChannelController extends HttpServlet {

    private final NotificationChannelDAO channelDAO = new NotificationChannelDAO();
    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String action = req.getParameter("action");
        if (action == null) action = Constants.ACTION_LIST;
        try {
            switch (action) {
                case Constants.ACTION_LIST:
                    showList(req, resp);
                    break;
                case Constants.ACTION_CREATE:
                    showForm(req, resp, null);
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
            req.getRequestDispatcher(Constants.PAGE_CHANNEL_LIST).forward(req, resp);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String action = req.getParameter("action");
        try {
            if (Constants.ACTION_CREATE.equals(action)) {
                createChannel(req, resp);
            } else if (Constants.ACTION_UPDATE.equals(action)) {
                updateChannel(req, resp);
            } else if (Constants.ACTION_DELETE.equals(action)) {
                deleteChannel(req, resp);
            } else {
                showList(req, resp);
            }
        } catch (Exception e) {
            e.printStackTrace();
            req.setAttribute(Constants.ATTR_ERROR, "Lỗi: " + e.getMessage());
            req.getRequestDispatcher(Constants.PAGE_CHANNEL_LIST).forward(req, resp);
        }
    }

    private void showList(HttpServletRequest req, HttpServletResponse resp)
            throws Exception, ServletException, IOException {
        List<NotificationChannelDTO> list = channelDAO.findAll();
        req.setAttribute(Constants.ATTR_LIST, list);
        req.getRequestDispatcher(Constants.PAGE_CHANNEL_LIST).forward(req, resp);
    }

    private void showForm(HttpServletRequest req, HttpServletResponse resp, NotificationChannelDTO item)
            throws Exception, ServletException, IOException {
        req.setAttribute(Constants.ATTR_ITEM, item);
        req.setAttribute("userList", userDAO.findAll());
        req.getRequestDispatcher(Constants.PAGE_CHANNEL_FORM).forward(req, resp);
    }

    private void showEditForm(HttpServletRequest req, HttpServletResponse resp)
            throws Exception, ServletException, IOException {
        int id = Integer.parseInt(req.getParameter("channelId"));
        NotificationChannelDTO item = channelDAO.findById(id);
        showForm(req, resp, item);
    }

    private void createChannel(HttpServletRequest req, HttpServletResponse resp) throws Exception, IOException {
        NotificationChannelDTO n = new NotificationChannelDTO();
        n.setUserId(Integer.parseInt(req.getParameter("userId")));
        n.setChannelType(req.getParameter("channelType"));
        n.setChannelAddress(req.getParameter("channelAddress"));
        channelDAO.insert(n);
        resp.sendRedirect(req.getContextPath()
                + MainController.buildRedirectUrl(Constants.CONTROLLER_NOTIFICATION_CHANNEL, Constants.ACTION_LIST,
                        Constants.ATTR_SUCCESS + "=Created"));
    }

    private void updateChannel(HttpServletRequest req, HttpServletResponse resp) throws Exception, IOException {
        NotificationChannelDTO n = new NotificationChannelDTO();
        n.setChannelId(Integer.parseInt(req.getParameter("channelId")));
        n.setUserId(Integer.parseInt(req.getParameter("userId")));
        n.setChannelType(req.getParameter("channelType"));
        n.setChannelAddress(req.getParameter("channelAddress"));
        n.setActive("1".equals(req.getParameter("isActive")));
        channelDAO.update(n);
        resp.sendRedirect(req.getContextPath()
                + MainController.buildRedirectUrl(Constants.CONTROLLER_NOTIFICATION_CHANNEL, Constants.ACTION_LIST,
                        Constants.ATTR_SUCCESS + "=Updated"));
    }

    private void deleteChannel(HttpServletRequest req, HttpServletResponse resp) throws Exception, IOException {
        int id = Integer.parseInt(req.getParameter("channelId"));
        channelDAO.delete(id);
        resp.sendRedirect(req.getContextPath()
                + MainController.buildRedirectUrl(Constants.CONTROLLER_NOTIFICATION_CHANNEL, Constants.ACTION_LIST,
                        Constants.ATTR_SUCCESS + "=Deleted"));
    }
}
