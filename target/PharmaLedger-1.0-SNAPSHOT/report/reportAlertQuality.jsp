<%@page contentType="text/html" pageEncoding="UTF-8" %>
    <%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
        <jsp:include page="/common/header.jsp">
            <jsp:param name="pageTitle" value="Chất lượng cảnh báo" />
        </jsp:include>
        <div class="page-content">
            <div class="page-header">
                <h2><span class="icon">🚨</span> Báo cáo: Chất lượng cảnh báo</h2>
            </div>
            <div class="filter-tabs">
                <a href="${pageContext.request.contextPath}/ReportController?action=Stockout" class="filter-tab">📦
                    Stockout</a>
                <a href="${pageContext.request.contextPath}/ReportController?action=ExpiryWaste" class="filter-tab">💊
                    Thất thoát HH</a>
                <a href="${pageContext.request.contextPath}/ReportController?action=ForecastQuality"
                    class="filter-tab">🤖 Chất lượng dự báo</a>
                <a href="${pageContext.request.contextPath}/ReportController?action=AlertQuality"
                    class="filter-tab active">🚨 Chất lượng cảnh báo</a>
                <a href="${pageContext.request.contextPath}/ReportController?action=OpsLatency" class="filter-tab">⏱️ Độ
                    trễ vận hành</a>
            </div>
            <div class="stat-grid">
                <div class="stat-card">
                    <div class="stat-icon red">🚨</div>
                    <div>
                        <div class="stat-value">${totalAlerts != null ? totalAlerts : '–'}</div>
                        <div class="stat-label">Tổng cảnh báo</div>
                    </div>
                </div>
                <div class="stat-card">
                    <div class="stat-icon green">✅</div>
                    <div>
                        <div class="stat-value">${resolvedAlerts != null ? resolvedAlerts : '–'}</div>
                        <div class="stat-label">Đã giải quyết</div>
                    </div>
                </div>
                <div class="stat-card">
                    <div class="stat-icon yellow">⏱️</div>
                    <div>
                        <div class="stat-value">${avgResolutionHours != null ? avgResolutionHours.concat('h') : '–'}
                        </div>
                        <div class="stat-label">TG xử lý TB</div>
                    </div>
                </div>
                <div class="stat-card">
                    <div class="stat-icon blue">🎯</div>
                    <div>
                        <div class="stat-value">${resolutionRate != null ? resolutionRate.concat('%') : '–'}</div>
                        <div class="stat-label">Tỷ lệ xử lý</div>
                    </div>
                </div>
            </div>
            <c:if test="${not empty aiInsight}">
                <div class="card" style="margin-bottom:16px;">
                    <div class="card-header"><span class="card-title">🤖 Gợi ý AI</span></div>
                    <p style="padding:12px 16px;margin:0;">${aiInsight}</p>
                </div>
            </c:if>
            <div class="card" style="margin-bottom:16px;">
                <div class="card-header"><span class="card-title">📊 Biểu đồ số lượng cảnh báo theo loại</span></div>
                <div style="padding:16px;min-height:220px;">
                    <canvas id="chartAlertQuality" width="400" height="200"></canvas>
                </div>
            </div>
            <div class="card">
                <div class="table-wrapper">
                    <table>
                        <thead>
                            <tr>
                                <th>Loại cảnh báo</th>
                                <th>Tổng phát sinh</th>
                                <th>Đã ACK</th>
                                <th>Đã Resolve</th>
                                <th>Đang OPEN</th>
                                <th>TG xử lý TB</th>
                                <th>Tỷ lệ</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:choose>
                                <c:when test="${not empty LIST_DATA}">
                                    <c:forEach var="r" items="${LIST_DATA}">
                                        <tr>
                                            <td><span class="badge badge-info">${r.ruleType}</span></td>
                                            <td class="text-center">${r.total}</td>
                                            <td class="text-center">${r.acked}</td>
                                            <td class="text-center text-success">${r.resolved}</td>
                                            <td class="text-center text-danger">${r.open}</td>
                                            <td class="text-center">${r.avgResolutionHours}h</td>
                                            <td class="text-center">
                                                <div class="progress-bar"
                                                    style="width:80px;display:inline-block;vertical-align:middle;">
                                                    <div class="progress-bar-fill ${r.resolutionRate > 80 ? 'green' : r.resolutionRate > 50 ? 'blue' : 'red'}"
                                                        style="width:${r.resolutionRate}%;"></div>
                                                </div>
                                                ${r.resolutionRate}%
                                            </td>
                                        </tr>
                                    </c:forEach>
                                </c:when>
                                <c:otherwise>
                                    <tr>
                                        <td colspan="7">
                                            <div class="empty-state">
                                                <div class="empty-icon">🚨</div>
                                                <p>Chưa có dữ liệu</p>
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
                if (chartLabelsJson.length && document.getElementById('chartAlertQuality')) {
                    new Chart(document.getElementById('chartAlertQuality'), {
                        type: 'pie',
                        data: { labels: chartLabelsJson, datasets: [{ data: chartDataJson, backgroundColor: ['#4a90d9','#e8a838','#c85050','#50c878'] }] },
                        options: { responsive: true, plugins: { legend: { position: 'right' } } }
                    });
                }
            })();
        </script>
        <jsp:include page="/common/footer.jsp" />