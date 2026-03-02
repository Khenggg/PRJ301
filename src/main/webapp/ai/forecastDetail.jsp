<%@page contentType="text/html" pageEncoding="UTF-8" %>
    <%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
        <jsp:include page="/common/header.jsp">
            <jsp:param name="pageTitle" value="Chi tiết dự báo" />
        </jsp:include>
        <div class="page-content">
            <c:set var="fs" value="${ITEM_DATA}" />
            <c:if test="${empty fs}">
                <div class="page-header">
                    <h2><span class="icon">📈</span> Chi tiết dự báo</h2>
                </div>
                <div class="card">
                    <p class="text-muted" style="padding:24px;">Chưa chọn chuỗi dự báo. Từ <a href="${pageContext.request.contextPath}/ForecastController?action=Dashboard">Dashboard</a> chọn thuốc và bấm <strong>Xem dự báo</strong> hoặc bấm <strong>Chi tiết</strong> ở một chuỗi dự báo.</p>
                </div>
            </c:if>
            <c:if test="${not empty fs}">
            <c:if test="${param.created == '1'}">
                <div class="alert alert-success" style="margin-bottom:16px;">Đã tạo dự báo bằng AI thành công.</div>
            </c:if>
            <div class="page-header">
                <h2><span class="icon">📈</span> Dự báo: ${fs.drugName}</h2>
                <div class="d-flex">
                    <a href="${pageContext.request.contextPath}/ForecastController?action=Dashboard"
                        class="btn btn-secondary">← Dashboard</a>
                    <a href="${pageContext.request.contextPath}/ForecastController?action=ReorderSuggest"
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
                            <div class="detail-value">${fs.horizonDays} ngày</div>
                        </div>
                        <div class="detail-item">
                            <div class="detail-label">Tạo lúc</div>
                            <div class="detail-value">${fs.createdAt}</div>
                        </div>
                    </div>
                </div>
                <div class="card">
                    <div class="card-header"><span class="card-title">📊 Biểu đồ dự báo</span></div>
                    <div style="padding:16px;min-height:200px;">
                        <canvas id="chartForecastDetail" width="400" height="200"></canvas>
                        <c:if test="${empty chartLabelsJson}"><p class="text-muted" style="margin-top:8px;">Chưa có dữ liệu để vẽ biểu đồ.</p></c:if>
                    </div>
                </div>
            </div>

            <div class="card">
                <div class="card-header"><span class="card-title">📋 Dữ liệu dự báo chi tiết</span></div>
                <p class="text-muted" style="padding:0 16px 8px;margin:0;font-size:12px;">Giới hạn dưới/trên: khoảng dự báo tối thiểu và tối đa (khi mô hình hỗ trợ).</p>
                <div class="table-wrapper">
                    <table>
                        <thead>
                            <tr>
                                <th>Ngày dự báo</th>
                                <th>Dự báo (SL)</th>
                                <th>Giới hạn dưới</th>
                                <th>Giới hạn trên</th>
                                <th>Độ tin cậy</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:choose>
                                <c:when test="${not empty fs.points}">
                                    <c:forEach var="pt" items="${fs.points}">
                                        <tr>
                                            <td>${pt.forecastDate}</td>
                                            <td class="text-center"><strong>${pt.predictedQuantity}</strong></td>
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
            </c:if>
        </div>
        <script src="https://cdn.jsdelivr.net/npm/chart.js@4.4.1/dist/chart.umd.min.js"></script>
        <script>
            (function() {
                var chartLabelsJson = ${chartLabelsJson != null ? chartLabelsJson : '[]'};
                var chartDataJson = ${chartDataJson != null ? chartDataJson : '[]'};
                var el = document.getElementById('chartForecastDetail');
                if (el && chartLabelsJson && chartLabelsJson.length > 0 && chartDataJson && chartDataJson.length > 0) {
                    new Chart(el, {
                        type: 'line',
                        data: {
                            labels: chartLabelsJson,
                            datasets: [{ label: 'Dự báo (SL)', data: chartDataJson, borderColor: '#4a90d9', fill: false, tension: 0.2 }]
                        },
                        options: { responsive: true, maintainAspectRatio: true, plugins: { legend: { display: true } }, scales: { y: { beginAtZero: true } } }
                    });
                }
            })();
        </script>
        <jsp:include page="/common/footer.jsp" />