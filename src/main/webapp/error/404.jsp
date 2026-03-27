<%@page contentType="text/html" pageEncoding="UTF-8" isErrorPage="true"%>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>404 - Không tìm thấy</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css">
</head>
<body>
    <div style="max-width:900px;margin:48px auto;padding:0 16px;">
        <div class="card" style="padding:20px;">
            <h2 style="margin:0 0 8px;">404 - Không tìm thấy</h2>
            <div style="opacity:.9;margin-bottom:12px;">
                Đường dẫn bạn truy cập không tồn tại hoặc servlet không load được.
            </div>
            <div style="font-family:ui-monospace, SFMono-Regular, Menlo, Monaco, Consolas, 'Liberation Mono', 'Courier New', monospace;
                        background:#111827;color:#e5e7eb;border-radius:10px;padding:12px;overflow:auto;font-size:13px;">
                <div><strong>Original URI:</strong> <%= request.getAttribute("javax.servlet.error.request_uri") %></div>
                <div><strong>Servlet:</strong> <%= request.getAttribute("javax.servlet.error.servlet_name") %></div>
                <div><strong>Message:</strong> <%= request.getAttribute("javax.servlet.error.message") %></div>
                <div><strong>Status:</strong> <%= request.getAttribute("javax.servlet.error.status_code") %></div>
                <div><strong>Query:</strong> <%= request.getQueryString() %></div>
                <div><strong>Error page URI:</strong> <%= request.getRequestURI() %></div>
            </div>
            <div style="margin-top:16px;display:flex;gap:10px;flex-wrap:wrap;">
                <a class="btn btn-primary" href="${pageContext.request.contextPath}/MainController?controller=AuthController">Về đăng nhập</a>
                <a class="btn" href="${pageContext.request.contextPath}/MainController?controller=DrugController&action=List">Danh sách thuốc</a>
            </div>
        </div>
    </div>
</body>
</html>

