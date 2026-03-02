<%@page contentType="text/html" pageEncoding="UTF-8" %>
    <%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
        <jsp:include page="/common/header.jsp">
            <jsp:param name="pageTitle" value="AI Giải thích gợi ý nhập" />
        </jsp:include>
        <div class="page-content">
            <div class="page-header">
                <h2><span class="icon">🤖</span> AI Giải thích – Gợi ý nhập hàng</h2>
                <a href="${pageContext.request.contextPath}/ForecastController?action=ReorderSuggest"
                    class="btn btn-secondary">← Danh sách gợi ý</a>
            </div>
            <c:set var="d" value="${ITEM_DATA}" />
            <c:if test="${empty d}">
                <div class="alert-box warning">Không có dữ liệu gợi ý cho thuốc này.</div>
            </c:if>
            <c:if test="${not empty d}">
            <div class="card">
                <div class="card-header"><span class="card-title">💊 ${d.drugName}</span><span
                        class="badge badge-muted font-mono">${d.drugCode}</span></div>
                <div class="two-col">
                    <div>
                        <div class="detail-item" style="margin-bottom:12px;">
                            <div class="detail-label">Tồn hiện tại</div>
                            <div class="detail-value text-danger font-bold">${d.currentStock} ${d.unit}</div>
                        </div>
                        <div class="detail-item" style="margin-bottom:12px;">
                            <div class="detail-label">SL gợi ý nhập</div>
                            <div class="detail-value text-success font-bold">${d.suggestedQty} ${d.unit}</div>
                        </div>
                        <div class="detail-item" style="margin-bottom:12px;">
                            <div class="detail-label">Tiêu thụ bình quân/ngày</div>
                            <div class="detail-value">${d.avgDailyUsage} ${d.unit}</div>
                        </div>
                        <div class="detail-item">
                            <div class="detail-label">Ước tính chi phí</div>
                            <div class="detail-value"><c:choose><c:when test="${d.estimatedCost != null}"><fmt:formatNumber value="${d.estimatedCost}" maxFractionDigits="0" groupingUsed="true"/></c:when><c:otherwise>–</c:otherwise></c:choose> (SL gợi ý × đơn giá)</div>
                        </div>
                    </div>
                    <div>
                        <div class="detail-item" style="margin-bottom:12px;">
                            <div class="detail-label">Ngày tồn kho ước tính</div>
                            <div class="detail-value">${d.daysOfStock} ngày</div>
                        </div>
                        <div class="detail-item" style="margin-bottom:12px;">
                            <div class="detail-label">Thời gian giao hàng</div>
                            <div class="detail-value">${d.leadTimeDays} ngày</div>
                        </div>
                    </div>
                </div>
            </div>
            <div class="card">
                <div class="card-header"><span class="card-title">🤖 Phân tích AI</span><span
                        class="badge badge-purple">AI Generated</span></div>
                <div style="background:var(--bg-hover);border-radius:var(--radius);padding:20px;line-height:1.9;">
                    <c:choose>
                        <c:when test="${not empty aiExplanation}">
                            <c:out value="${aiExplanation}" />
                        </c:when>
                        <c:otherwise>
                            <p><strong>Căn cứ gợi ý:</strong> Tồn kho hiện tại của <em>${d.drugName}</em> là
                                <strong>${d.currentStock} ${d.unit}</strong>,
                                với mức tiêu thụ bình quân <strong>${d.avgDailyUsage} ${d.unit}/ngày</strong>,
                                ước tính chỉ còn đủ dùng trong <strong>${d.daysOfStock} ngày</strong>.</p>
                            <br>
                            <p>Với thời gian giao hàng thông thường là <strong>${d.leadTimeDays} ngày</strong>, cần đặt
                                hàng ngay để tránh thiếu hụt.</p>
                            <br>
                            <p><strong>Số lượng gợi ý: <span class="text-success">${d.suggestedQty}
                                        ${d.unit}</span></strong>
                                (bao gồm nhu cầu dự kiến + buffer an toàn 20%).</p>
                        </c:otherwise>
                    </c:choose>
                </div>
            </div>
            <div class="d-flex" style="margin-top:16px;gap:8px;">
                <a href="${pageContext.request.contextPath}/InboundController?action=Create" class="btn btn-primary">📥
                    Tạo phiếu nhập</a>
                <a href="${pageContext.request.contextPath}/ForecastController?action=Detail&drugId=${d.drugId}"
                    class="btn btn-secondary">📈 Xem dự báo chi tiết</a>
            </div>
            </c:if>
        </div>
        <jsp:include page="/common/footer.jsp" />