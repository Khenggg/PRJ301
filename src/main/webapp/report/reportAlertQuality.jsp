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
                <a href="${pageContext.request.contextPath}/MainController?controller=ReportController&action=Stockout" class="filter-tab">📦
                    Stockout</a>
                <a href="${pageContext.request.contextPath}/MainController?controller=ReportController&action=ExpiryWaste" class="filter-tab">💊
                    Thất thoát HH</a>
                <a href="${pageContext.request.contextPath}/MainController?controller=ReportController&action=ForecastQuality"
                    class="filter-tab">🤖 Chất lượng dự báo</a>
                <a href="${pageContext.request.contextPath}/MainController?controller=ReportController&action=AlertQuality"
                    class="filter-tab active">🚨 Chất lượng cảnh báo</a>
                <a href="${pageContext.request.contextPath}/MainController?controller=ReportController&action=OpsLatency" class="filter-tab">⏱️ Độ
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
            <div class="chart-placeholder" style="margin:16px 0;">
                <div class="chart-icon">📊</div>
                <p>Biểu đồ cảnh báo theo loại và mức độ</p>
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
        <jsp:include page="/common/footer.jsp" />