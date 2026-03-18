<%@page contentType="text/html" pageEncoding="UTF-8" %>
    <%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
        <jsp:include page="/common/header.jsp">
            <jsp:param name="pageTitle" value="Báo cáo thất thoát hết hạn" />
        </jsp:include>
        <div class="page-content">
            <div class="page-header">
                <h2><span class="icon">💊</span> Báo cáo: Thất thoát do hết hạn dùng</h2>
            </div>
            <div class="filter-tabs">
                <a href="${pageContext.request.contextPath}/MainController?controller=ReportController&action=Stockout" class="filter-tab">📦
                    Stockout</a>
                <a href="${pageContext.request.contextPath}/MainController?controller=ReportController&action=ExpiryWaste"
                    class="filter-tab active">💊 Thất thoát HH</a>
                <a href="${pageContext.request.contextPath}/MainController?controller=ReportController&action=ForecastQuality"
                    class="filter-tab">🤖 Chất lượng dự báo</a>
                <a href="${pageContext.request.contextPath}/MainController?controller=ReportController&action=AlertQuality" class="filter-tab">🚨
                    Chất lượng cảnh báo</a>
                <a href="${pageContext.request.contextPath}/MainController?controller=ReportController&action=OpsLatency" class="filter-tab">⏱️ Độ
                    trễ vận hành</a>
            </div>
            <form action="${pageContext.request.contextPath}/MainController" method="get" class="search-bar">
                <input type="hidden" name="controller" value="ReportController">
                <input type="hidden" name="action" value="ExpiryWaste">
                <input type="date" name="fromDate" class="form-control" style="width:160px;" value="${fromDate}">
                <input type="date" name="toDate" class="form-control" style="width:160px;" value="${toDate}">
                <button type="submit" class="btn btn-primary">Lọc</button>
            </form>
            <div class="stat-grid">
                <div class="stat-card">
                    <div class="stat-icon red">💊</div>
                    <div>
                        <div class="stat-value">${totalExpiredBatches != null ? totalExpiredBatches : '–'}</div>
                        <div class="stat-label">Lô đã hết hạn</div>
                    </div>
                </div>
                <div class="stat-card">
                    <div class="stat-icon yellow">📦</div>
                    <div>
                        <div class="stat-value">${totalExpiredQty != null ? totalExpiredQty : '–'}</div>
                        <div class="stat-label">Tổng SL thất thoát</div>
                    </div>
                </div>
                <div class="stat-card">
                    <div class="stat-icon blue">💰</div>
                    <div>
                        <div class="stat-value">${totalExpiredValue != null ? totalExpiredValue : '–'}</div>
                        <div class="stat-label">Giá trị thất thoát (VNĐ)</div>
                    </div>
                </div>
            </div>
            <div class="chart-placeholder" style="margin:16px 0;">
                <div class="chart-icon">📊</div>
                <p>Biểu đồ thất thoát theo tháng</p>
            </div>
            <div class="card">
                <div class="table-wrapper">
                    <table>
                        <thead>
                            <tr>
                                <th>Thuốc</th>
                                <th>Số lô</th>
                                <th>Ngày hết hạn</th>
                                <th>SL hủy</th>
                                <th>Đơn giá</th>
                                <th>Giá trị hủy</th>
                                <th>Lý do</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:choose>
                                <c:when test="${not empty LIST_DATA}">
                                    <c:forEach var="r" items="${LIST_DATA}">
                                        <tr>
                                            <td><strong>${r.drugName}</strong></td>
                                            <td class="font-mono">${r.batchNumber}</td>
                                            <td><span class="badge badge-danger">${r.expiryDate}</span></td>
                                            <td class="text-center text-danger">${r.quantity}</td>
                                            <td class="text-right">${r.unitPrice}</td>
                                            <td class="text-right text-danger"><strong>${r.totalValue}</strong></td>
                                            <td>${r.reason}</td>
                                        </tr>
                                    </c:forEach>
                                </c:when>
                                <c:otherwise>
                                    <tr>
                                        <td colspan="7">
                                            <div class="empty-state">
                                                <div class="empty-icon">✅</div>
                                                <p>Không có thất thoát trong kỳ</p>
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