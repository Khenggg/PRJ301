<%@page contentType="text/html" pageEncoding="UTF-8" %>
    <%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
        <jsp:include page="/common/header.jsp">
            <jsp:param name="pageTitle" value="Quản lý người dùng" />
        </jsp:include>
        <div class="page-content">
            <div class="page-header">
                <h2><span class="icon">👤</span> Quản lý người dùng</h2>
                <a href="${pageContext.request.contextPath}/MainController?controller=UserController&action=Create" class="btn btn-primary">➕ Thêm
                    người dùng</a>
            </div>

            <c:if test="${not empty ITEM_DATA or param.action eq 'Create' or param.action eq 'Update'}">
                <div class="card" style="margin-bottom:20px;">
                    <div class="card-header">
                        <span class="card-title">${not empty ITEM_DATA ? '✏️ Sửa người dùng' : '➕ Thêm người dùng
                            mới'}</span>
                    </div>
                    <form action="${pageContext.request.contextPath}/MainController" method="post">
                        <input type="hidden" name="controller" value="UserController">
                        <input type="hidden" name="action" value="${not empty ITEM_DATA ? 'Update' : 'Create'}">
                        <c:if test="${not empty ITEM_DATA}"><input type="hidden" name="userId"
                                value="${ITEM_DATA.userId}"></c:if>
                        <div class="form-grid">
                            <div class="form-group">
                                <label class="form-label">Username *</label>
                                <input class="form-control" name="username" value="${ITEM_DATA.username}" ${not empty
                                    ITEM_DATA ? 'readonly' : 'required' } placeholder="pharmacist01">
                            </div>
                            <div class="form-group">
                                <label class="form-label">Mật khẩu${not empty ITEM_DATA ? '' : ' *'}</label>
                                <input type="password" class="form-control" name="password" ${empty ITEM_DATA
                                    ? 'required' : '' }
                                    placeholder="${not empty ITEM_DATA ? '(để trống = không đổi)' : ''}">
                            </div>
                            <div class="form-group">
                                <label class="form-label">Họ tên đầy đủ *</label>
                                <input class="form-control" name="fullname" value="${ITEM_DATA.fullname}" required>
                            </div>
                            <div class="form-group">
                                <label class="form-label">Email</label>
                                <input type="email" class="form-control" name="email" value="${ITEM_DATA.email}">
                            </div>
                            <div class="form-group">
                                <label class="form-label">Điện thoại</label>
                                <input class="form-control" name="phone" value="${ITEM_DATA.phone}">
                            </div>
                            <div class="form-group">
                                <label class="form-label">Vai trò</label>
                                <select class="form-control" name="roleId">
                                    <option value="PH" ${ITEM_DATA.roleId eq 'PH' ? 'selected' :''}>Dược sĩ (PH)
                                    </option>
                                    <option value="AD" ${ITEM_DATA.roleId eq 'AD' ? 'selected' :''}>Admin (AD)</option>
                                    <option value="AU" ${ITEM_DATA.roleId eq 'AU' ? 'selected' :''}>Kiểm toán (AU)
                                    </option>
                                </select>
                            </div>
                        </div>
                        <div class="form-actions" style="margin-top:16px;">
                            <a href="${pageContext.request.contextPath}/MainController?controller=UserController&action=List"
                                class="btn btn-secondary">Hủy</a>
                            <button type="submit" class="btn btn-primary">${not empty ITEM_DATA ? '💾 Lưu' : '➕
                                Tạo'}</button>
                        </div>
                    </form>
                </div>
            </c:if>

            <div class="card">
                <div class="table-wrapper">
                    <table>
                        <thead>
                            <tr>
                                <th>#ID</th>
                                <th>Username</th>
                                <th>Họ tên</th>
                                <th>Email</th>
                                <th>Điện thoại</th>
                                <th>Vai trò</th>
                                <th>Trạng thái</th>
                                <th>Thao tác</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:choose>
                                <c:when test="${not empty LIST_DATA}">
                                    <c:forEach var="u" items="${LIST_DATA}">
                                        <tr>
                                            <td class="font-mono">${u.userId}</td>
                                            <td><strong>${u.username}</strong></td>
                                            <td>${u.fullname}</td>
                                            <td>${u.email}</td>
                                            <td>${u.phone}</td>
                                            <td>
                                                <c:choose>
                                                    <c:when test="${u.roleId eq 'AD'}"><span
                                                            class="badge badge-danger">Admin</span></c:when>
                                                    <c:when test="${u.roleId eq 'PH'}"><span
                                                            class="badge badge-info">Dược sĩ</span></c:when>
                                                    <c:otherwise><span class="badge badge-muted">Kiểm toán</span>
                                                    </c:otherwise>
                                                </c:choose>
                                            </td>
                                            <td>
                                                <c:choose>
                                                    <c:when test="${u.active}"><span class="badge badge-success">Hoạt
                                                            động</span></c:when>
                                                    <c:otherwise><span class="badge badge-muted">Vô hiệu</span>
                                                    </c:otherwise>
                                                </c:choose>
                                            </td>
                                            <td>
                                                <div class="d-flex">
                                                    <a href="${pageContext.request.contextPath}/MainController?controller=UserController&action=Update&userId=${u.userId}"
                                                        class="btn btn-secondary btn-sm">✏️</a>
                                                    <form action="${pageContext.request.contextPath}/MainController"
                                                        method="post" style="display:inline"
                                                        onsubmit="return confirm('Vô hiệu hóa?')">
                                                        <input type="hidden" name="controller" value="UserController">
                                                        <input type="hidden" name="action" value="Delete">
                                                        <input type="hidden" name="userId" value="${u.userId}">
                                                        <button class="btn btn-danger btn-sm">🚫</button>
                                                    </form>
                                                </div>
                                            </td>
                                        </tr>
                                    </c:forEach>
                                </c:when>
                                <c:otherwise>
                                    <tr>
                                        <td colspan="8">
                                            <div class="empty-state">
                                                <div class="empty-icon">👤</div>
                                                <p>Chưa có người dùng</p>
                                            </div>
                                        </td>
                                    </tr>
                                </c:otherwise>
                            </c:choose>
                        </tbody>
                    </table>
                </div>
            </div>
        </div>
        <jsp:include page="/common/footer.jsp" />