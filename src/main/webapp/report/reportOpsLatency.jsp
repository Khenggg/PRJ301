<%@page contentType="text/html" pageEncoding="UTF-8" %>
    <%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
        <jsp:include page="/common/header.jsp">
            <jsp:param name="pageTitle" value="Độ trễ vận hành" />
        </jsp:include>
        <div class="page-content">
            <div class="page-header">
                <h2><span class="icon">⏱️</span> Báo cáo: Độ trễ vận hành (Ops Latency)</h2>
            </div>
            <div class="filter-tabs">
                <a href="${pageContext.request.contextPath}/ReportController?action=Stockout" class="filter-tab">📦
                    Stockout</a>
                <a href="${pageContext.request.contextPath}/ReportController?action=ExpiryWaste" class="filter-tab">💊
                    Thất thoát HH</a>
                <a href="${pageContext.request.contextPath}/ReportController?action=ForecastQuality"
                    class="filter-tab">🤖 Chất lượng dự báo</a>
                <a href="${pageContext.request.contextPath}/ReportController?action=AlertQuality" class="filter-tab">🚨
                    Chất lượng cảnh báo</a>
                <a href="${pageContext.request.contextPath}/ReportController?action=OpsLatency"
                    class="filter-tab active">⏱️ Độ trễ vận hành</a>
            </div>
            <div class="stat-grid">
                <div class="stat-card">
                    <div class="stat-icon blue">📥</div>
                    <div>
                        <div class="stat-value">${avgInboundHours != null ? avgInboundHours.concat('h') : '–'}</div>
                        <div class="stat-label">TG duyệt phiếu nhập TB</div>
                    </div>
                </div>
                <div class="stat-card">
                    <div class="stat-icon green">📤</div>
                    <div>
                        <div class="stat-value">${avgOutboundHours != null ? avgOutboundHours.concat('h') : '–'}</div>
                        <div class="stat-label">TG duyệt phiếu xuất TB</div>
                    </div>
                </div>
                <div class="stat-card">
                    <div class="stat-icon yellow">📁</div>
                    <div>
                        <div class="stat-value">${avgCaseClosedHours != null ? avgCaseClosedHours.concat('h') : '–'}
                        </div>
                        <div class="stat-label">TG đóng case TB</div>
                    </div>
                </div>
                <div class="stat-card">
                    <div class="stat-icon red">🚨</div>
                    <div>
                        <div class="stat-value">${avgAlertAckHours != null ? avgAlertAckHours.concat('h') : '–'}</div>
                        <div class="stat-label">TG ACK cảnh báo TB</div>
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
                <div class="card-header"><span class="card-title">📊 Biểu đồ thời gian xử lý (giờ)</span></div>
                <div style="padding:16px;min-height:220px;">
                    <canvas id="chartOpsLatency" width="400" height="200"></canvas>
                </div>
            </div>
            <div class="two-col">
                <div class="card">
                    <div class="card-header"><span class="card-title">📥 Phiếu nhập – Thời gian duyệt</span></div>
                    <div class="table-wrapper">
                        <table>
                            <thead>
                                <tr>
                                    <th>Mã phiếu</th>
                                    <th>Tạo lúc</th>
                                    <th>Duyệt lúc</th>
                                    <th>Thời gian (h)</th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:forEach var="r" items="${inboundLatency}">
                                    <tr>
                                        <td class="font-mono">${r.orderCode}</td>
                                        <td>${r.orderDate}</td>
                                        <td>${r.approvedDate}</td>
                                        <td class="text-center ${r.latencyHours > 48 ? 'text-danger' : 'text-success'}">
                                            ${r.latencyHours}h</td>
                                    </tr>
                                </c:forEach>
                                <c:if test="${empty inboundLatency}">
                                    <tr>
                                        <td colspan="4" class="text-center text-muted" style="padding:16px;">Chưa có dữ
                                            liệu</td>
                                    </tr>
                                </c:if>
                            </tbody>
                        </table>
                    </div>
                </div>
                <div class="card">
                    <div class="card-header"><span class="card-title">📁 Case – Thời gian đóng</span></div>
                    <div class="table-wrapper">
                        <table>
                            <thead>
                                <tr>
                                    <th>#ID</th>
                                    <th>Tiêu đề</th>
                                    <th>Tạo lúc</th>
                                    <th>Đóng lúc</th>
                                    <th>Thời gian (h)</th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:forEach var="r" items="${caseLatency}">
                                    <tr>
                                        <td class="font-mono">${r.caseId}</td>
                                        <td>${r.title}</td>
                                        <td>${r.createdAt}</td>
                                        <td>${r.closedAt}</td>
                                        <td class="text-center ${r.latencyHours > 72 ? 'text-danger' : 'text-success'}">
                                            ${r.latencyHours}h</td>
                                    </tr>
                                </c:forEach>
                                <c:if test="${empty caseLatency}">
                                    <tr>
                                        <td colspan="5" class="text-center text-muted" style="padding:16px;">Chưa có dữ
                                            liệu</td>
                                    </tr>
                                </c:if>
                            </tbody>
                        </table>
                    </div>
                </div>
            </div>
        </div>
        <script src="https://cdn.jsdelivr.net/npm/chart.js@4.4.1/dist/chart.umd.min.js"></script>
        <script>
            (function() {
                var chartLabelsJson = ${empty chartLabelsJson ? '[]' : chartLabelsJson};
                var chartDataJson = ${empty chartDataJson ? '[]' : chartDataJson};
                if (chartLabelsJson.length && document.getElementById('chartOpsLatency')) {
                    new Chart(document.getElementById('chartOpsLatency'), {
                        type: 'bar',
                        data: { labels: chartLabelsJson, datasets: [{ label: 'Giờ', data: chartDataJson, backgroundColor: 'rgba(74,144,217,0.6)' }] },
                        options: { responsive: true, scales: { y: { beginAtZero: true } } }
                    });
                }
            })();
        </script>
        <jsp:include page="/common/footer.jsp" />