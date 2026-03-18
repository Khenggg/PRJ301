<%@page contentType="text/html" pageEncoding="UTF-8" %>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<jsp:include page="/common/header.jsp">
            <jsp:param name="pageTitle" value="Tra cứu tồn kho" />
        </jsp:include>
        <div class="page-content">
            <div class="page-header">
                <h2><span class="icon">🔍</span> Tra cứu tồn kho</h2>
            </div>
            <form action="${pageContext.request.contextPath}/MainController" method="get" class="search-bar" style="flex-wrap:wrap;gap:12px;align-items:center;">
                <input type="hidden" name="controller" value="InventoryController">
                <input type="hidden" name="action" value="Search">
                <div class="search-input-wrap" style="min-width:200px;">
                    <span class="search-icon">🔍</span>
                    <input type="text" name="keyword" class="form-control" placeholder="Tên thuốc, mã, hoạt chất, số lô" value="${keyword}">
                </div>
                <select name="locationId" class="form-control" style="width:160px;">
                    <option value="">-- Tất cả vị trí --</option>
                    <c:forEach var="loc" items="${locationList}">
                        <option value="${loc.locationId}" ${locationId eq loc.locationId ? 'selected' : ''}>${loc.locationName}</option>
                    </c:forEach>
                </select>
                <input type="number" name="maxDaysToExpiry" class="form-control" placeholder="Ngày tới hạn (tối đa)" value="${maxDaysToExpiry}" style="width:140px;" min="1">
                <label style="display:flex;align-items:center;gap:6px;white-space:nowrap;">
                    <input type="checkbox" name="belowMinStock" value="1" ${belowMinStock ? 'checked' : ''}> Dưới min
                </label>
                <button type="submit" class="btn btn-primary">Tìm kiếm</button>
                <a href="${pageContext.request.contextPath}/MainController?controller=InventoryController&action=Dashboard" class="btn btn-secondary">← Dashboard</a>
            </form>
            <p class="text-muted mt-8">${totalCount} lô tìm thấy
                <c:if test="${totalPages > 1}"> — Trang ${page}/${totalPages}</c:if>
            </p>
            <div class="card">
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
                                <th>Thao tác</th>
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
                                            <td>
                                                <a href="${pageContext.request.contextPath}/MainController?controller=BatchController&action=Update&batchId=${ib.batchId}" class="btn-link">Chi tiết lô</a>
                                                <c:if test="${ib.drugId != null}">
                                                    | <a href="${pageContext.request.contextPath}/MainController?controller=LedgerController&action=Search&drugId=${ib.drugId}" class="btn-link">Sổ cái</a>
                                                </c:if>
                                            </td>
                                        </tr>
                                    </c:forEach>
                                </c:when>
                                <c:otherwise>
                                    <tr>
                                        <td colspan="7">
                                            <div class="empty-state">
                                                <div class="empty-icon">🔍</div>
                                                <p>Không có kết quả. Thử thay đổi bộ lọc.</p>
                                            </div>
                                        </td>
                                    </tr>
                                </c:otherwise>
                            </c:choose>
                        </tbody>
                    </table>
                </div>
            </div>
            <c:if test="${totalPages > 1}">
                <div class="pagination" style="margin-top:16px;display:flex;gap:8px;align-items:center;flex-wrap:wrap;">
                    <c:if test="${page > 1}">
                        <a href="${pageContext.request.contextPath}/MainController?controller=InventoryController&action=Search&keyword=${keyword}&locationId=${locationId}&maxDaysToExpiry=${maxDaysToExpiry}&belowMinStock=${belowMinStock ? 1 : ''}&page=${page - 1}" class="btn btn-secondary">← Trước</a>
                    </c:if>
                    <span>Trang ${page} / ${totalPages}</span>
                    <c:if test="${page < totalPages}">
                        <a href="${pageContext.request.contextPath}/MainController?controller=InventoryController&action=Search&keyword=${keyword}&locationId=${locationId}&maxDaysToExpiry=${maxDaysToExpiry}&belowMinStock=${belowMinStock ? 1 : ''}&page=${page + 1}" class="btn btn-secondary">Sau →</a>
                    </c:if>
                </div>
            </c:if>
        </div>
        <jsp:include page="/common/footer.jsp" />