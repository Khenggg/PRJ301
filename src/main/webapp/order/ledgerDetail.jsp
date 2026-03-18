<%@page contentType="text/html" pageEncoding="UTF-8" %>
    <%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
        <jsp:include page="/common/header.jsp">
            <jsp:param name="pageTitle" value="Chi tiết giao dịch kho" />
        </jsp:include>
        <div class="page-content">
            <c:set var="sl" value="${ITEM_DATA}" />
            <div class="page-header">
                <h2><span class="icon">📋</span> Giao dịch #${sl.ledgerId}</h2>
                <a href="${pageContext.request.contextPath}/MainController?controller=LedgerController&action=List" class="btn btn-secondary">← Sổ
                    cái</a>
            </div>
            <div class="two-col">
                <div class="card">
                    <div class="card-header"><span class="card-title">📦 Thông tin giao dịch</span></div>
                    <div class="detail-grid">
                        <div class="detail-item">
                            <div class="detail-label">Loại GD</div>
                            <div class="detail-value">
                                <c:choose>
                                    <c:when test="${sl.transactionType eq 'INBOUND'}"><span
                                            class="badge badge-success">📥 NHẬP KHO</span></c:when>
                                    <c:when test="${sl.transactionType eq 'OUTBOUND'}"><span
                                            class="badge badge-warning">📤 XUẤT KHO</span></c:when>
                                    <c:otherwise><span class="badge badge-muted">${sl.transactionType}</span>
                                    </c:otherwise>
                                </c:choose>
                            </div>
                        </div>
                        <div class="detail-item">
                            <div class="detail-label">Số lượng</div>
                            <div class="detail-value font-bold ${sl.quantity < 0 ? 'text-danger' : 'text-success'}">
                                ${sl.quantity > 0 ? '+' : ''}${sl.quantity}</div>
                        </div>
                        <div class="detail-item">
                            <div class="detail-label">Thuốc</div>
                            <div class="detail-value">${sl.drugName}</div>
                        </div>
                        <div class="detail-item">
                            <div class="detail-label">Mã thuốc</div>
                            <div class="detail-value font-mono">${sl.drugCode}</div>
                        </div>
                        <div class="detail-item">
                            <div class="detail-label">Số lô</div>
                            <div class="detail-value font-mono">${sl.batchNumber}</div>
                        </div>
                        <div class="detail-item">
                            <div class="detail-label">Vị trí</div>
                            <div class="detail-value">${sl.locationName}</div>
                        </div>
                        <div class="detail-item">
                            <div class="detail-label">Tồn trước</div>
                            <div class="detail-value">${sl.balanceBefore}</div>
                        </div>
                        <div class="detail-item">
                            <div class="detail-label">Tồn sau</div>
                            <div class="detail-value">${sl.balanceAfter}</div>
                        </div>
                        <div class="detail-item">
                            <div class="detail-label">Tham chiếu</div>
                            <div class="detail-value">${sl.referenceType} #${sl.referenceId}</div>
                        </div>
                        <div class="detail-item">
                            <div class="detail-label">Người thực hiện</div>
                            <div class="detail-value">${sl.userName}</div>
                        </div>
                        <div class="detail-item">
                            <div class="detail-label">Ngày GD</div>
                            <div class="detail-value">${sl.transactionDate}</div>
                        </div>
                        <div class="detail-item">
                            <div class="detail-label">Lý do</div>
                            <div class="detail-value">${sl.reason}</div>
                        </div>
                    </div>
                </div>
                <div class="card">
                    <div class="card-header"><span class="card-title">🔗 Truy xuất</span></div>
                    <div class="d-flex flex-wrap" style="gap:8px;flex-wrap:wrap;">
                        <a href="${pageContext.request.contextPath}/MainController?controller=DrugController&action=Detail&drugId=${sl.drugId}"
                            class="btn btn-secondary">💊 Xem thuốc</a>
                        <a href="${pageContext.request.contextPath}/MainController?controller=LedgerController&action=Search&drugId=${sl.drugId}"
                            class="btn btn-secondary">📋 GD cùng thuốc</a>
                    </div>
                </div>
            </div>
        </div>
        <jsp:include page="/common/footer.jsp" />