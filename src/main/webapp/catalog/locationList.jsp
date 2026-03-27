<%@page contentType="text/html" pageEncoding="UTF-8" %>
    <%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
        <jsp:include page="/common/header.jsp">
            <jsp:param name="pageTitle" value="Vị trí kho" />
        </jsp:include>
        <div class="page-content">
            <div class="page-header">
                <h2><span class="icon">📍</span> Vị trí lưu trữ</h2>
                <a href="${pageContext.request.contextPath}/MainController?controller=LocationController&action=Create" class="btn btn-primary">➕
                    Thêm vị trí</a>
            </div>

            <c:if test="${not empty ITEM_DATA or param.action eq 'Create'}">
                <div class="card" style="margin-bottom:20px;">
                    <div class="card-header"><span class="card-title">${not empty ITEM_DATA ? '✏️ Sửa vị trí' : '➕ Thêm
                            vị trí'}</span></div>
                    <form action="${pageContext.request.contextPath}/MainController" method="post">
                        <input type="hidden" name="controller" value="LocationController">
                        <input type="hidden" name="action" value="${not empty ITEM_DATA ? 'Update' : 'Create'}">
                        <c:if test="${not empty ITEM_DATA}"><input type="hidden" name="locationId"
                                value="${ITEM_DATA.locationId}"></c:if>
                        <div class="form-grid">
                            <div class="form-group"><label class="form-label">Mã vị trí *</label><input
                                    class="form-control" name="locationCode" required placeholder="WH-A1"
                                    value="${ITEM_DATA.locationCode}"></div>
                            <div class="form-group"><label class="form-label">Tên vị trí *</label><input
                                    class="form-control" name="locationName" required value="${ITEM_DATA.locationName}">
                            </div>
                            <div class="form-group">
                                <label class="form-label">Loại</label>
                                <select class="form-control" name="locationType">
                                    <option value="Warehouse" ${ITEM_DATA.locationType eq 'Warehouse' ? ' selected'
                                        :''}>Kho (Warehouse)</option>
                                    <option value="Cabinet" ${ITEM_DATA.locationType eq 'Cabinet' ? ' selected' :''}>Tủ
                                        (Cabinet)</option>
                                    <option value="Shelf" ${ITEM_DATA.locationType eq 'Shelf' ? ' selected' :''}>Kệ
                                        (Shelf)</option>
                                </select>
                            </div>
                            <div class="form-group full"><label class="form-label">Mô tả</label><input
                                    class="form-control" name="description" value="${ITEM_DATA.description}"></div>
                        </div>
                        <div class="form-actions">
                            <a href="${pageContext.request.contextPath}/MainController?controller=LocationController&action=List"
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
                                <th>Mã</th>
                                <th>Tên vị trí</th>
                                <th>Loại</th>
                                <th>Mô tả</th>
                                <th>Thao tác</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:choose>
                                <c:when test="${not empty LIST_DATA}">
                                    <c:forEach var="loc" items="${LIST_DATA}">
                                        <tr>
                                            <td class="font-mono">${loc.locationCode}</td>
                                            <td><strong>${loc.locationName}</strong></td>
                                            <td><span class="badge badge-muted">${loc.locationType}</span></td>
                                            <td>${loc.description}</td>
                                            <td>
                                                <div class="d-flex">
                                                    <a href="${pageContext.request.contextPath}/MainController?controller=LocationController&action=Update&locationId=${loc.locationId}"
                                                        class="btn btn-secondary btn-sm">✏️</a>
                                                    <form action="${pageContext.request.contextPath}/MainController"
                                                        method="post" style="display:inline"
                                                        onsubmit="return confirm('Xóa vị trí này?')">
                                                        <input type="hidden" name="controller" value="LocationController">
                                                        <input type="hidden" name="action" value="Delete"><input
                                                            type="hidden" name="locationId" value="${loc.locationId}">
                                                        <button class="btn btn-danger btn-sm">🗑</button>
                                                    </form>
                                                </div>
                                            </td>
                                        </tr>
                                    </c:forEach>
                                </c:when>
                                <c:otherwise>
                                    <tr>
                                        <td colspan="5">
                                            <div class="empty-state">
                                                <div class="empty-icon">📍</div>
                                                <p>Chưa có vị trí</p>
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