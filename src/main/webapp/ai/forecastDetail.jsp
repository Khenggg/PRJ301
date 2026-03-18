<%@page contentType="text/html" pageEncoding="UTF-8" %>
    <%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
        <jsp:include page="/common/header.jsp">
            <jsp:param name="pageTitle" value="Chi tiết dự báo" />
        </jsp:include>
        <div class="page-content">
            <c:set var="fs" value="${ITEM_DATA}" />
            <div class="page-header">
                <h2><span class="icon">📈</span> Dự báo: ${fs.drugName}</h2>
                <div class="d-flex">
                    <a href="${pageContext.request.contextPath}/MainController?controller=ForecastController&action=Dashboard"
                        class="btn btn-secondary">← Dashboard</a>
                    <a href="${pageContext.request.contextPath}/MainController?controller=ForecastController&action=ReorderSuggest"
                        class="btn btn-primary">🔄 Gợi ý nhập</a>
                </div>
            </div>

            <div class="two-col">
                <div class="card">
                    <div class="card-header"><span class="card-title">🤖 Thông tin chuỗi dự báo</span></div>
                    <div class="detail-grid">
                        <div class="detail-item">
                            <div class="detail-label">Thuốc</div>
                            <div class="detail-value"><strong>${fs.drugName}</strong></div>
                        </div>
                        <div class="detail-item">
                            <div class="detail-label">Mã thuốc</div>
                            <div class="detail-value font-mono">${fs.drugCode}</div>
                        </div>
                        <div class="detail-item">
                            <div class="detail-label">Loại dự báo</div>
                            <div class="detail-value"><span class="badge badge-info">${fs.forecastType}</span></div>
                        </div>
                        <div class="detail-item">
                            <div class="detail-label">Mô hình AI</div>
                            <div class="detail-value"><span class="badge badge-purple">${fs.modelName}</span></div>
                        </div>
                        <div class="detail-item">
                            <div class="detail-label">Chu kỳ</div>
                            <div class="detail-value">${fs.periodDays} ngày</div>
                        </div>
                        <div class="detail-item">
                            <div class="detail-label">Tạo lúc</div>
                            <div class="detail-value">${fs.createdAt}</div>
                        </div>
                    </div>
                </div>
                <div class="card">
                    <div class="card-header"><span class="card-title">📊 Biểu đồ dự báo</span><span
                            class="badge badge-muted">Placeholder</span></div>
                    <div class="chart-placeholder">
                        <div class="chart-icon">📈</div>
                        <p>Biểu đồ dự báo sẽ hiển thị ở đây</p>
                        <p class="text-muted" style="font-size:11px;">Tích hợp Chart.js hoặc D3.js</p>
                    </div>
                </div>
            </div>

            <div class="card">
                <div class="card-header"><span class="card-title">📋 Dữ liệu dự báo chi tiết</span></div>
                <div class="table-wrapper">
                    <table>
                        <thead>
                            <tr>
                                <th>Ngày dự báo</th>
                                <th>Dự báo (SL)</th>
                                <th>Hạ giới</th>
                                <th>Thượng giới</th>
                                <th>Độ tin cậy</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:choose>
                                <c:when test="${not empty fs.points}">
                                    <c:forEach var="pt" items="${fs.points}">
                                        <tr>
                                            <td>${pt.forecastDate}</td>
                                            <td class="text-center"><strong>${pt.predictedQty}</strong></td>
                                            <td class="text-center text-muted">${pt.lowerBound}</td>
                                            <td class="text-center text-muted">${pt.upperBound}</td>
                                            <td class="text-center">
                                                <div class="progress-bar" style="width:100px;display:inline-block;">
                                                    <div class="progress-bar-fill blue"
                                                        style="width:${pt.confidence*100}%;"></div>
                                                </div>
                                                ${pt.confidence*100}%
                                            </td>
                                        </tr>
                                    </c:forEach>
                                </c:when>
                                <c:otherwise>
                                    <tr>
                                        <td colspan="5" class="text-center text-muted" style="padding:24px;">Chưa có
                                            điểm dự báo</td>
                                    </tr>
                                </c:otherwise>
                            </c:choose>
                        </tbody>
                    </table>
                </div>
            </div>
        </div>
        <jsp:include page="/common/footer.jsp" />