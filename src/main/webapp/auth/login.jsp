<%@page contentType="text/html" pageEncoding="UTF-8" %>
    <%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
        <!DOCTYPE html>
        <html lang="vi">

        <head>
            <meta charset="UTF-8">
            <meta name="viewport" content="width=device-width, initial-scale=1">
            <title>Đăng nhập – PharmaLedger Auto Alert</title>
            <meta name="description" content="Đăng nhập vào hệ thống quản lý tồn kho dược phẩm PharmaLedger">
            <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css">
        </head>

        <body>
            <div class="login-bg">
                <div class="login-card">
                    <div class="login-logo">
                        <div class="logo-icon">💊</div>
                        <h1>PharmaLedger</h1>
                        <p>Hệ thống quản lý tồn kho dược phẩm & cảnh báo tự động</p>
                    </div>

                    <c:if test="${not empty ERROR_MESSAGE or not empty param.ERROR_MESSAGE}">
                        <div class="alert-box error" style="margin-bottom:16px;">❌
                            ${not empty ERROR_MESSAGE ? ERROR_MESSAGE : param.ERROR_MESSAGE}
                        </div>
                    </c:if>

                    <form action="${pageContext.request.contextPath}/MainController" method="post" id="login-form"
                        class="login-form">
                        <input type="hidden" name="controller" value="AuthController">
                        <input type="hidden" name="action" value="Login">
                        <div class="form-group">
                            <label class="form-label" for="username">Tên đăng nhập</label>
                            <input type="text" id="username" name="username" class="form-control"
                                placeholder="Nhập username..." required autofocus>
                        </div>
                        <div class="form-group" style="margin-top:12px;">
                            <label class="form-label" for="password">Mật khẩu</label>
                            <input type="password" id="password" name="password" class="form-control"
                                placeholder="Nhập mật khẩu..." required>
                        </div>
                        <button type="submit" class="btn btn-primary login-submit" style="margin-top:20px;">
                            🔐 Đăng nhập
                        </button>
                    </form>

                    <div class="login-footer">
                        <p>Tài khoản mặc định: <strong>admin</strong> / <strong>admin123</strong></p>
                        <p style="margin-top:4px;">© 2025 PharmaLedger Auto Alert System</p>
                    </div>
                </div>
            </div>
        </body>

        </html>