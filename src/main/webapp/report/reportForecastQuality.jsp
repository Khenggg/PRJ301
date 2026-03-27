<%@page contentType="text/html" pageEncoding="UTF-8" %>
    <%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
        <jsp:include page="/common/header.jsp">
            <jsp:param name="pageTitle" value="Chất lượng dự báo AI" />
        </jsp:include>
        <div class="page-content">
            <div class="page-header">
                <h2><span class="icon">🤖</span> Báo cáo: Chất lượng dự báo AI</h2>
            </div>
            <div class="filter-tabs">
                <a href="${pageContext.request.contextPath}/MainController?controller=ReportController&action=Stockout" class="filter-tab">📦
                    Stockout</a>
                <a href="${pageContext.request.contextPath}/MainController?controller=ReportController&action=ExpiryWaste" class="filter-tab">💊
                    Thất thoát HH</a>
                <a href="${pageContext.request.contextPath}/MainController?controller=ReportController&action=ForecastQuality"
                    class="filter-tab active">🤖 Chất lượng dự báo</a>
                <a href="${pageContext.request.contextPath}/MainController?controller=ReportController&action=AlertQuality" class="filter-tab">🚨
                    Chất lượng cảnh báo</a>
                <a href="${pageContext.request.contextPath}/MainController?controller=ReportController&action=OpsLatency" class="filter-tab">⏱️ Độ
                    trễ vận hành</a>
            </div>
            <div class="stat-grid">
                <div class="stat-card">
                    <div class="stat-icon blue">🎯</div>
                    <div>
                        <div class="stat-value">${mape != null ? mape.concat('%') : '–'}</div>
                        <div class="stat-label">MAPE (Trung bình)</div>
                    </div>
                </div>
                <div class="stat-card">
                    <div class="stat-icon green">✅</div>
                    <div>
                        <div class="stat-value">${accuracy != null ? accuracy : '–'}</div>
                        <div class="stat-label">Độ chính xác</div>
                    </div>
                </div>
                <div class="stat-card">
                    <div class="stat-icon purple">🔢</div>
                    <div>
                        <div class="stat-value">${totalSeries != null ? totalSeries : '–'}</div>
                        <div class="stat-label">Chuỗi dự báo</div>
                    </div>
                </div>
            </div>
            <div class="chart-placeholder" style="margin:16px 0;">
                <div class="chart-icon">📊</div>
                <p>Biểu đồ so sánh dự báo vs thực tế</p>
            </div>
            <div class="card">
                <div class="table-wrapper">
                    <table>
                        <thead>
                            <tr>
                                <th>Thuốc</th>
                                <th>Mô hình</th>
                                <th>Ngày dự báo</th>
                                <th>Dự báo (SL)</th>
                                <th>Thực tế (SL)</th>
                                <th>Sai số (%)</th>
                                <th>Đánh giá</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:choose>
                                <c:when test="${not empty LIST_DATA}">
                                    <c:forEach var="r" items="${LIST_DATA}">
                                        <tr>
                                            <td>${r.drugName}</td>
                                            <td><span class="badge badge-purple">${r.modelName}</span></td>
                                            <td>${r.forecastDate}</td>
                                            <td class="text-center">${r.predictedQty}</td>
                                            <td class="text-center">${r.actualQty}</td>
                                            <td
                                                class="text-center ${r.mapeVal > 20 ? 'text-danger' : r.mapeVal > 10 ? 'text-warning' : 'text-success'}">
                                                ${r.mapeVal}%</td>
                                            <td>
                                                <c:choose>
                                                    <c:when test="${r.mapeVal <= 10}"><span
                                                            class="badge badge-success">Tốt</span></c:when>
                                                    <c:when test="${r.mapeVal <= 20}"><span
                                                            class="badge badge-warning">TB</span></c:when>
                                                    <c:otherwise><span class="badge badge-danger">Kém</span>
                                                    </c:otherwise>
                                                </c:choose>
                                            </td>
                                        </tr>
                                    </c:forEach>
                                </c:when>
                                <c:otherwise>
                                    <tr>
                                        <td colspan="7">
                                            <div class="empty-state">
                                                <div class="empty-icon">🤖</div>
                                                <p>Chưa có dữ liệu so sánh dự báo</p>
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