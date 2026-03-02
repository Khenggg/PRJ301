<%@page contentType="text/html" pageEncoding="UTF-8" %>
    <%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
        <jsp:include page="/common/header.jsp">
            <jsp:param name="pageTitle" value="Báo cáo Stockout" />
        </jsp:include>
        <div class="page-content">
            <div class="page-header">
                <h2><span class="icon">📈</span> Báo cáo: Nguy cơ hết hàng (Stockout)</h2>
                <div class="d-flex">
                    <a href="${pageContext.request.contextPath}/ReportController?action=ExpiryWaste"
                        class="btn btn-secondary">Báo cáo khác →</a>
                </div>
            </div>

            <!-- Report nav tabs -->
            <div class="filter-tabs" style="margin-bottom:20px;">
                <a href="${pageContext.request.contextPath}/ReportController?action=Stockout"
                    class="filter-tab active">📦 Stockout</a>
                <a href="${pageContext.request.contextPath}/ReportController?action=ExpiryWaste" class="filter-tab">💊
                    Thất thoát HH</a>
                <a href="${pageContext.request.contextPath}/ReportController?action=ForecastQuality"
                    class="filter-tab">🤖 Chất lượng dự báo</a>
                <a href="${pageContext.request.contextPath}/ReportController?action=AlertQuality" class="filter-tab">🚨
                    Chất lượng cảnh báo</a>
                <a href="${pageContext.request.contextPath}/ReportController?action=OpsLatency" class="filter-tab">⏱️ Độ
                    trễ vận hành</a>
            </div>

            <!-- Date filter -->
            <form action="${pageContext.request.contextPath}/ReportController" method="get" class="search-bar">
                <input type="hidden" name="action" value="Stockout">
                <label class="form-label" style="white-space:nowrap;margin:0;">Từ ngày:</label>
                <input type="date" name="fromDate" class="form-control" style="width:160px;" value="${fromDate}">
                <label class="form-label" style="white-space:nowrap;margin:0;">Đến ngày:</label>
                <input type="date" name="toDate" class="form-control" style="width:160px;" value="${toDate}">
                <button type="submit" class="btn btn-primary">Lọc</button>
            </form>

            <c:if test="${not empty aiInsight}">
                <div class="card" style="margin-bottom:16px;">
                    <div class="card-header"><span class="card-title">🤖 Gợi ý AI</span></div>
                    <p style="padding:12px 16px;margin:0;">${aiInsight}</p>
                </div>
            </c:if>

            <div class="card" style="margin-bottom:16px;">
                <div class="card-header"><span class="card-title">📊 Biểu đồ tồn kho (nguy cơ hết hàng)</span></div>
                <div style="padding:16px;min-height:220px;">
                    <canvas id="chartStockout" width="400" height="200"></canvas>
                </div>
            </div>

            <div class="card">
                <div class="table-wrapper">
                    <table>
                        <thead>
                            <tr>
                                <th>Thuốc</th>
                                <th>Mã thuốc</th>
                                <th>Tồn hiện tại</th>
                                <th>Tiêu thụ TB/ngày</th>
                                <th>Ngày còn tồn</th>
                                <th>Nguy cơ</th>
                                <th>Hành động</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:choose>
                                <c:when test="${not empty LIST_DATA}">
                                    <c:forEach var="r" items="${LIST_DATA}">
                                        <tr>
                                            <td><strong>${r.drugName}</strong></td>
                                            <td><span class="badge badge-muted font-mono">${r.drugCode}</span></td>
                                            <td class="text-center">${r.currentStock}</td>
                                            <td class="text-center">${r.avgDailyUsage}</td>
                                            <td
                                                class="text-center ${r.daysOfStock < 7 ? 'text-danger font-bold' : r.daysOfStock < 14 ? 'text-warning' : ''}">
                                                ${r.daysOfStock}</td>
                                            <td>
                                                <c:choose>
                                                    <c:when test="${r.daysOfStock < 7}"><span
                                                            class="badge badge-danger">🔴 Cao</span></c:when>
                                                    <c:when test="${r.daysOfStock < 14}"><span
                                                            class="badge badge-warning">🟡 Trung bình</span></c:when>
                                                    <c:otherwise><span class="badge badge-success">🟢 Thấp</span>
                                                    </c:otherwise>
                                                </c:choose>
                                            </td>
                                            <td><a href="${pageContext.request.contextPath}/InboundController?action=Create"
                                                    class="btn btn-primary btn-sm">📥 Nhập</a></td>
                                        </tr>
                                    </c:forEach>
                                </c:when>
                                <c:otherwise>
                                    <tr>
                                        <td colspan="7">
                                            <div class="empty-state">
                                                <div class="empty-icon">✅</div>
                                                <p>Không có mặt hàng đang có nguy cơ hết hàng</p>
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
        <script src="https://cdn.jsdelivr.net/npm/chart.js@4.4.1/dist/chart.umd.min.js"></script>
        <script>
            (function() {
                var chartLabelsJson = ${empty chartLabelsJson ? '[]' : chartLabelsJson};
                var chartDataJson = ${empty chartDataJson ? '[]' : chartDataJson};
                if (chartLabelsJson.length && document.getElementById('chartStockout')) {
                    new Chart(document.getElementById('chartStockout'), {
                        type: 'bar',
                        data: {
                            labels: chartLabelsJson,
                            datasets: [{ label: 'Tồn hiện tại', data: chartDataJson, backgroundColor: 'rgba(74,144,217,0.6)' }]
                        },
                        options: { responsive: true, plugins: { legend: { display: false } }, scales: { y: { beginAtZero: true } } }
                    });
                }
            })();
        </script>
        <jsp:include page="/common/footer.jsp" />