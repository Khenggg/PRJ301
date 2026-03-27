<%@page contentType="text/html" pageEncoding="UTF-8" %>
    <%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
        <jsp:include page="/common/header.jsp">
            <jsp:param name="pageTitle" value="Vai trò hệ thống" />
        </jsp:include>
        <div class="page-content">
            <div class="page-header">
                <h2><span class="icon">🛡️</span> Vai trò hệ thống</h2>
            </div>
            <div class="card">
                <div class="table-wrapper">
                    <table>
                        <thead>
                            <tr>
                                <th>Mã vai trò</th>
                                <th>Tên vai trò</th>
                                <th>Mô tả quyền hạn</th>
                            </tr>
                        </thead>
                        <tbody>
                            <tr>
                                <td><span class="badge badge-danger">AD</span></td>
                                <td><strong>Admin</strong></td>
                                <td>Toàn quyền: CRUD Users, cấu hình rules, duyệt phiếu nhập/xuất, xem tất cả báo cáo
                                </td>
                            </tr>
                            <tr>
                                <td><span class="badge badge-info">PH</span></td>
                                <td><strong>Dược sĩ</strong></td>
                                <td>Quản lý kho, tạo phiếu nhập/xuất, xử lý cảnh báo và case</td>
                            </tr>
                            <tr>
                                <td><span class="badge badge-muted">AU</span></td>
                                <td><strong>Kiểm toán</strong></td>
                                <td>Chỉ xem: Dashboard, sổ cái, báo cáo. Không được thêm/sửa/xóa</td>
                            </tr>
                        </tbody>
                    </table>
                </div>
            </div>
            <div class="alert-box info" style="margin-top:16px;">
                ℹ️ Vai trò được gán khi tạo người dùng. Để thay đổi vai trò, chỉnh sửa tại trang
                <a href="${pageContext.request.contextPath}/MainController?controller=UserController&action=List">Quản lý người dùng</a>.
            </div>
        </div>
        <jsp:include page="/common/footer.jsp" />