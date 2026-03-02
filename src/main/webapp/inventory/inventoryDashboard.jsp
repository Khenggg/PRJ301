<%@page contentType="text/html" pageEncoding="UTF-8" %>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<jsp:include page="../common/header.jsp">
    <jsp:param name="pageTitle" value="Dashboard Ton kho" />
</jsp:include>
        <div class="page-content">
            <div class="page-header">
                <h2><span class="icon">📊</span> Dashboard Tồn kho</h2>
                <div class="d-flex">
                    <a href="${pageContext.request.contextPath}/InventoryController?action=NearExpiry&days=30"
                        class="btn btn-warning">⏰ Cận hạn</a>
                    <a href="${pageContext.request.contextPath}/InventoryController?action=LowStock"
                        class="btn btn-danger">📉 Tồn thấp</a>
                </div>
            </div>

            <!-- Stat cards -->
            <div class="stat-grid">
                <div class="stat-card">
                    <div class="stat-icon blue">📦</div>
                    <div>
                        <div class="stat-value">${fn:length(LIST_DATA)}</div>
                        <div class="stat-label">Lô đang tồn</div>
                    </div>
                </div>
                <div class="stat-card">
                    <div class="stat-icon green">💊</div>
                    <div>
                        <div class="stat-value"><c:out value="${drugCount != null ? drugCount : '–'}"/></div>
                        <div class="stat-label">Loại thuốc</div>
                    </div>
                </div>
                <div class="stat-card">
                    <div class="stat-icon yellow">⏰</div>
                    <div>
                        <div class="stat-value"><c:out value="${nearExpiryCount != null ? nearExpiryCount : '–'}"/></div>
                        <div class="stat-label">Lô cận hạn 30 ngày</div>
                    </div>
                </div>
                <div class="stat-card">
                    <div class="stat-icon red">📉</div>
                    <div>
                        <div class="stat-value"><c:out value="${lowStockCount != null ? lowStockCount : '–'}"/></div>
                        <div class="stat-label">Mặt hàng tồn thấp</div>
                    </div>
                </div>
            </div>

            <!-- Search -->
            <form action="${pageContext.request.contextPath}/InventoryController" method="get" class="search-bar">
                <input type="hidden" name="action" value="Search">
                <div class="search-input-wrap">
                    <span class="search-icon">🔍</span>
                    <input type="text" name="keyword" class="form-control"
                        placeholder="Tìm theo tên thuốc, mã thuốc, số lô...">
                </div>
                <button type="submit" class="btn btn-primary">Tìm</button>
            </form>

            <!-- Table -->
            <div class="card">
                <div class="card-header"><span class="card-title">📋 Tất cả lô đang tồn kho</span></div>
                <div class="table-wrapper">
                    <table>
                        <thead>
                            <tr>
                                <th>Thuốc</th>
                                <th>Mã thuốc</th>
                                <th>Số lô</th>
                                <th>Vị trí</th>
                                <th>Số lượng</th>
                                <th>Ngày hết hạn</th>
                                <th>Cập nhật</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:choose>
                                <c:when test="${not empty LIST_DATA}">
                                    <c:forEach var="ib" items="${LIST_DATA}">
                                        <tr>
                                            <td><strong>${ib.drugName}</strong></td>
                                            <td><span class="badge badge-muted font-mono">${ib.drugCode}</span></td>
                                            <td class="font-mono">${ib.batchNumber}</td>
                                            <td>${ib.locationName}</td>
                                            <td class="text-center"><strong>${ib.quantity}</strong></td>
                                            <td style="color:var(--warning);">${ib.expiryDate}</td>
                                            <td class="text-muted">${ib.updatedAt}</td>
                                        </tr>
                                    </c:forEach>
                                </c:when>
                                <c:otherwise>
                                    <tr>
                                        <td colspan="7">
                                            <div class="empty-state">
                                                <div class="empty-icon">📦</div>
                                                <p>Kho trống hoặc chưa có dữ liệu</p>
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
        <jsp:include page="../common/footer.jsp" />