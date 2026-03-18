<%@page contentType="text/html" pageEncoding="UTF-8" %>
    <%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
        <jsp:include page="/common/header.jsp">
            <jsp:param name="pageTitle" value="AI Giải thích cảnh báo" />
        </jsp:include>
        <div class="page-content">
            <div class="page-header">
                <h2><span class="icon">🤖</span> AI Giải thích cảnh báo #${ITEM_DATA.eventId}</h2>
                <a href="${pageContext.request.contextPath}/MainController?controller=AlertController&action=AlertDetail&eventId=${ITEM_DATA.eventId}"
                    class="btn btn-secondary">← Chi tiết cảnh báo</a>
            </div>
            <div class="card">
                <div class="card-header"><span class="card-title">🤖 Phân tích AI</span><span
                        class="badge badge-purple">AI Generated</span></div>
                <div class="alert-box info">ℹ️ Phân tích tự động dựa trên dữ liệu lịch sử tồn kho và xu hướng sử dụng.
                </div>
                <div
                    style="background:var(--bg-hover);border-radius:var(--radius);padding:16px;margin-top:12px;line-height:1.8;color:var(--text-primary);">
                    <c:choose>
                        <c:when test="${not empty aiExplanation}">
                            <c:out value="${aiExplanation}" />
                        </c:when>
                        <c:otherwise>
                            <p><strong>Phân tích:</strong> Cảnh báo <em>${ITEM_DATA.ruleType}</em> được kích hoạt cho
                                thuốc <strong>${ITEM_DATA.drugName}</strong>
                                (Lô <code>${ITEM_DATA.batchNumber}</code>) vì giá trị thực tế
                                (<strong>${ITEM_DATA.description}</strong>)
                                đã vượt ngưỡng cấu hình (<strong>${ITEM_DATA.thresholdValue}</strong>).</p>
                            <br>
                            <p><strong>Khuyến nghị:</strong></p>
                            <ul style="margin-left:20px;margin-top:8px;">
                                <li>Xem xét đặt hàng bổ sung nếu là cảnh báo tồn thấp</li>
                                <li>Kiểm tra và xử lý hủy nếu là cảnh báo hết hạn</li>
                                <li>Tạo case xử lý để theo dõi tiến trình giải quyết</li>
                            </ul>
                        </c:otherwise>
                    </c:choose>
                </div>
            </div>
            <div class="card" style="margin-top:16px;">
                <div class="card-header"><span class="card-title">⚡ Hành động đề xuất</span></div>
                <div class="d-flex flex-wrap" style="gap:8px;flex-wrap:wrap;">
                    <a href="${pageContext.request.contextPath}/MainController?controller=CaseController&action=List"
                        class="btn btn-primary">📁 Danh sách Case</a>
                    <a href="${pageContext.request.contextPath}/MainController?controller=ForecastController&action=ReorderSuggest"
                        class="btn btn-secondary">🔄 Xem gợi ý nhập hàng</a>
                    <a href="${pageContext.request.contextPath}/MainController?controller=InboundController&action=Create"
                        class="btn btn-secondary">📥 Tạo phiếu nhập</a>
                </div>
            </div>
        </div>
        <jsp:include page="/common/footer.jsp" />