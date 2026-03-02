<%@page contentType="text/html" pageEncoding="UTF-8" %>
    <%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
        <jsp:include page="/common/header.jsp">
            <jsp:param name="pageTitle" value="Chi tiết thuốc" />
        </jsp:include>
        <div class="page-content">
            <c:set var="d" value="${ITEM_DATA}" />
            <div class="page-header">
                <h2><span class="icon">💊</span> ${d.drugName}</h2>
                <div class="d-flex">
                    <a href="${pageContext.request.contextPath}/DrugController?action=List" class="btn btn-secondary">←
                        Danh sách</a>
                    <a href="${pageContext.request.contextPath}/DrugController?action=Update&drugId=${d.drugId}"
                        class="btn btn-primary">✏️ Sửa</a>
                </div>
            </div>
            <div class="two-col">
                <div class="card">
                    <div class="card-header"><span class="card-title">📋 Thông tin thuốc</span></div>
                    <div class="detail-grid">
                        <div class="detail-item">
                            <div class="detail-label">Mã thuốc</div>
                            <div class="detail-value font-mono">${d.drugCode}</div>
                        </div>
                        <div class="detail-item">
                            <div class="detail-label">Tên thuốc</div>
                            <div class="detail-value"><strong>${d.drugName}</strong></div>
                        </div>
                        <div class="detail-item">
                            <div class="detail-label">Hoạt chất</div>
                            <div class="detail-value">${d.activeIngredient}</div>
                        </div>
                        <div class="detail-item">
                            <div class="detail-label">Dạng bào chế</div>
                            <div class="detail-value">${d.dosageForm}</div>
                        </div>
                        <div class="detail-item">
                            <div class="detail-label">Hàm lượng</div>
                            <div class="detail-value">${d.strength}</div>
                        </div>
                        <div class="detail-item">
                            <div class="detail-label">Đơn vị</div>
                            <div class="detail-value">${d.unit}</div>
                        </div>
                        <div class="detail-item">
                            <div class="detail-label">Tồn tối thiểu</div>
                            <div class="detail-value">${d.minStock}</div>
                        </div>
                        <div class="detail-item">
                            <div class="detail-label">Tổng số lượng còn hạn</div>
                            <div class="detail-value"><strong><c:out value="${totalStockInDate != null ? totalStockInDate : 0}"/> ${d.unit}</strong></div>
                        </div>
                        <div class="detail-item">
                            <div class="detail-label">Trạng thái</div>
                            <div class="detail-value">
                                <c:choose>
                                    <c:when test="${d.active}"><span class="badge badge-success">Hoạt động</span>
                                    </c:when>
                                    <c:otherwise><span class="badge badge-muted">Ngừng</span></c:otherwise>
                                </c:choose>
                            </div>
                        </div>
                    </div>
                    <c:if test="${not empty d.description}">
                        <div class="mt-16">
                            <div class="detail-label">Mô tả</div>
                            <div class="detail-value mt-4">${d.description}</div>
                        </div>
                    </c:if>
                </div>
                <div class="card">
                    <div class="card-header"><span class="card-title">🔗 Tra cứu nhanh</span></div>
                    <div class="d-flex flex-wrap gap-8" style="gap:8px;flex-wrap:wrap;">
                        <a href="${pageContext.request.contextPath}/BatchController?action=List"
                            class="btn btn-secondary">📦 Xem lô thuốc</a>
                        <a href="${pageContext.request.contextPath}/InventoryController?action=Search&keyword=${d.drugCode}"
                            class="btn btn-secondary">📊 Tồn kho</a>
                        <a href="${pageContext.request.contextPath}/LedgerController?action=Search&drugId=${d.drugId}"
                            class="btn btn-secondary">📋 Sổ cái</a>
                        <a href="${pageContext.request.contextPath}/ForecastController?action=Detail&drugId=${d.drugId}"
                            class="btn btn-secondary">🤖 Dự báo</a>
                    </div>
                </div>
            </div>
        </div>
        <jsp:include page="/common/footer.jsp" />