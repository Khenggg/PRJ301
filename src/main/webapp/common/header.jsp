<%@page contentType="text/html" pageEncoding="UTF-8" %>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%
    String ctx = request.getContextPath();
    if (session == null || session.getAttribute("LOGIN_USER") == null) {
        String requestURI = (String) request.getAttribute("javax.servlet.forward.request_uri");
        if (requestURI == null) requestURI = request.getRequestURI();
        if (requestURI != null && !requestURI.contains("AuthController") && !requestURI.contains("login")) {
            response.sendRedirect(ctx + "/AuthController");
            return;
        }
    }
%>
                <!DOCTYPE html>
                <html lang="vi">

                <head>
                    <meta charset="UTF-8">
                    <meta name="viewport" content="width=device-width, initial-scale=1.0">
                    <title><c:if test="${not empty param.pageTitle}"><c:out value="${param.pageTitle}"/> – </c:if>PharmaLedger Auto Alert</title>
                    <meta name="description"
                        content="Hệ thống quản lý tồn kho dược phẩm và cảnh báo tự động PharmaLedger">
                    <link rel="stylesheet" href="<%= ctx %>/assets/css/style.css">
                </head>

                <body>
                    <div class="app-layout">
                        <!-- ===== SIDEBAR ===== -->
                        <aside class="sidebar">
                            <div class="sidebar-brand">
                                <a href="<%= ctx %>/InventoryController?action=Dashboard">
                                    <div class="brand-icon">💊</div>
                                    PharmaLedger
                                </a>
                            </div>

                            <div class="sidebar-section">
                                <ul class="sidebar-nav">
                                    <li><a href="<%= ctx %>/InventoryController?action=Dashboard">
                                            <span class="nav-icon">📊</span>Dashboard
                                        </a></li>
                                </ul>
                            </div>

                            <div class="sidebar-divider"></div>

                            <div class="sidebar-section">
                                <div class="sidebar-label">Danh mục</div>
                                <ul class="sidebar-nav">
                                    <li><a href="<%= ctx %>/DrugController?action=List"><span
                                                class="nav-icon">💊</span>Thuốc</a></li>
                                    <li><a href="<%= ctx %>/SupplierController?action=List"><span
                                                class="nav-icon">🏪</span>Nhà cung cấp</a></li>
                                    <li><a href="<%= ctx %>/BatchController?action=List"><span
                                                class="nav-icon">📦</span>Lô
                                            thuốc</a></li>
                                    <li><a href="<%= ctx %>/LocationController?action=List"><span
                                                class="nav-icon">📍</span>Vị trí kho</a></li>
                                </ul>
                            </div>

                            <div class="sidebar-divider"></div>

                            <div class="sidebar-section">
                                <div class="sidebar-label">Tồn kho</div>
                                <ul class="sidebar-nav">
                                    <li><a href="<%= ctx %>/InventoryController?action=Search"><span
                                                class="nav-icon">🔍</span>Tra cứu tồn kho</a></li>
                                    <li><a href="<%= ctx %>/InventoryController?action=NearExpiry"><span
                                                class="nav-icon">⏰</span>Cận hạn dùng</a></li>
                                    <li><a href="<%= ctx %>/InventoryController?action=LowStock"><span
                                                class="nav-icon">📉</span>Tồn kho thấp</a></li>
                                </ul>
                            </div>

                            <div class="sidebar-divider"></div>

                            <div class="sidebar-section">
                                <div class="sidebar-label">Nhập / Xuất kho</div>
                                <ul class="sidebar-nav">
                                    <li><a href="<%= ctx %>/InboundController?action=List"><span
                                                class="nav-icon">📥</span>Phiếu nhập</a></li>
                                    <li><a href="<%= ctx %>/OutboundController?action=List"><span
                                                class="nav-icon">📤</span>Phiếu xuất</a></li>
                                    <li><a href="<%= ctx %>/LedgerController?action=List"><span
                                                class="nav-icon">📋</span>Sổ
                                            cái</a></li>
                                </ul>
                            </div>

                            <div class="sidebar-divider"></div>

                            <div class="sidebar-section">
                                <div class="sidebar-label">Cảnh báo & Case</div>
                                <ul class="sidebar-nav">
                                    <li><a href="<%= ctx %>/AlertController?action=AlertList"><span
                                                class="nav-icon">🚨</span>Cảnh báo</a></li>
                                    <li><a href="<%= ctx %>/AlertController?action=List"><span
                                                class="nav-icon">⚙️</span>Quy
                                            tắc</a></li>
                                    <li><a href="<%= ctx %>/CaseController?action=List"><span
                                                class="nav-icon">📁</span>Case
                                            xử lý</a></li>
                                </ul>
                            </div>

                            <div class="sidebar-divider"></div>

                            <div class="sidebar-section">
                                <div class="sidebar-label">AI & Báo cáo</div>
                                <ul class="sidebar-nav">
                                    <li><a href="<%= ctx %>/ForecastController?action=Dashboard"><span
                                                class="nav-icon">🤖</span>Dự báo nhu cầu</a></li>
                                    <li><a href="<%= ctx %>/ForecastController?action=ReorderSuggest"><span
                                                class="nav-icon">🔄</span>Gợi ý nhập hàng</a></li>
                                    <li><a href="<%= ctx %>/ReportController?action=Stockout"><span
                                                class="nav-icon">📈</span>Báo cáo</a></li>
                                </ul>
                            </div>

                            <c:if test="${sessionScope.USER_ROLE eq 'AD'}">
                                <div class="sidebar-divider"></div>
                                <div class="sidebar-section">
                                    <div class="sidebar-label">Quản trị</div>
                                    <ul class="sidebar-nav">
                                        <li><a href="<%= ctx %>/UserController?action=List"><span
                                                    class="nav-icon">👤</span>Người dùng</a></li>
                                        <li><a href="<%= ctx %>/NotificationChannelController?action=List"><span
                                                    class="nav-icon">📬</span>Kênh thông báo</a></li>
                                    </ul>
                                </div>
                            </c:if>

                            <div class="sidebar-footer">
                                <div class="sidebar-user">
                                    <div class="sidebar-avatar">
                                        <c:choose>
                                            <c:when test="${not empty sessionScope.LOGIN_USER}">
                                                <c:out value="${fn:substring(sessionScope.LOGIN_USER.fullname,0,1)}" default="U" />
                                            </c:when>
                                            <c:otherwise>U</c:otherwise>
                                        </c:choose>
                                    </div>
                                    <div>
                                        <div style="font-size:12px;color:var(--text-primary);font-weight:500;">
                                            <c:out value="${sessionScope.LOGIN_USER.fullname}" default="Nguoi dung" />
                                        </div>
                                        <div style="font-size:11px;">
                                            <a href="<%= ctx %>/AuthController?action=Logout"
                                                style="color:var(--danger);">Đăng xuất</a>
                                        </div>
                                    </div>
                                </div>
                            </div>
                        </aside>

                        <!-- ===== MAIN ===== -->
                        <div class="main-content">
                            <div class="topbar">
                                <span class="topbar-title">${param.pageTitle}</span>
                                <a href="<%= ctx %>/InventoryController?action=NearExpiry&days=7"
                                    style="color:var(--warning);font-size:12px;" class="d-flex">⏰ Cận hạn 7 ngày</a>
                                <a href="<%= ctx %>/InventoryController?action=LowStock"
                                    style="color:var(--danger);font-size:12px;" class="d-flex">📉 Tồn thấp</a>
                                <a href="<%= ctx %>/AlertController?action=AlertList&status=OPEN"
                                    style="color:var(--danger);font-size:12px;" class="d-flex">🚨 Cảnh báo OPEN</a>
                            </div>
                            <c:if test="${not empty requestScope.ERROR_MESSAGE}">
                                <div style="margin:16px 24px 0;">
                                    <div class="alert-box error">❌ ${requestScope.ERROR_MESSAGE}</div>
                                </div>
                            </c:if>
                            <c:if test="${not empty requestScope.SUCCESS_MESSAGE}">
                                <div style="margin:16px 24px 0;">
                                    <div class="alert-box success">✅ ${requestScope.SUCCESS_MESSAGE}</div>
                                </div>
                            </c:if>