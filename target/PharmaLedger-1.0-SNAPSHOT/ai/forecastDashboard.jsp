<%@page contentType="text/html" pageEncoding="UTF-8" %>
    <%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
        <jsp:include page="/common/header.jsp">
            <jsp:param name="pageTitle" value="Dự báo nhu cầu" />
        </jsp:include>
        <div class="page-content">
            <div class="page-header">
                <h2><span class="icon">🤖</span> Dự báo nhu cầu (AI Forecast)</h2>
                <a href="${pageContext.request.contextPath}/ForecastController?action=ReorderSuggest"
                    class="btn btn-primary">🔄 Gợi ý nhập hàng</a>
            </div>

            <c:if test="${not empty param.error}">
                <div class="alert alert-danger" style="margin-bottom:16px;">${param.error}</div>
            </c:if>
            <!-- Tạo dự báo bằng Gemini AI -->
            <div class="card" style="margin-bottom:16px;">
                <div class="card-header"><span class="card-title">🤖 Tạo dự báo bằng AI (Gemini)</span></div>
                <form action="${pageContext.request.contextPath}/ForecastController" method="get"
                    class="d-flex flex-wrap" style="gap:8px;align-items:flex-end;padding:16px;">
                    <input type="hidden" name="action" value="GenerateForecast">
                    <div class="form-group" style="min-width:220px;">
                        <label class="form-label">Thuốc</label>
                        <select class="form-control" name="drugId" required>
                            <option value="">-- Chọn thuốc --</option>
                            <c:forEach var="d" items="${drugList}">
                                <option value="${d.drugId}">[${d.drugCode}] ${d.drugName}</option>
                            </c:forEach>
                        </select>
                    </div>
                    <div class="form-group" style="min-width:100px;">
                        <label class="form-label">Số ngày dự báo</label>
                        <select class="form-control" name="horizonDays">
                            <option value="7" selected>7</option>
                            <option value="14">14</option>
                            <option value="30">30</option>
                        </select>
                    </div>
                    <button type="submit" class="btn btn-primary">✨ Tạo dự báo AI</button>
                </form>
            </div>
            <!-- Chọn thuốc để xem dự báo -->
            <div class="card" style="margin-bottom:16px;">
                <form action="${pageContext.request.contextPath}/ForecastController" method="get"
                    class="d-flex flex-wrap" style="gap:8px;align-items:flex-end;">
                    <input type="hidden" name="action" value="Detail">
                    <div class="form-group" style="flex:1;min-width:200px;">
                        <label class="form-label">Chọn thuốc để xem dự báo</label>
                        <select class="form-control" name="drugId">
                            <option value="">-- Chọn thuốc --</option>
                            <c:forEach var="d" items="${drugList}">
                                <option value="${d.drugId}">[${d.drugCode}] ${d.drugName}</option>
                            </c:forEach>
                        </select>
                    </div>
                    <button type="submit" class="btn btn-primary">📈 Xem dự báo</button>
                </form>
            </div>

            <!-- Series list -->
            <div class="card">
                <div class="card-header"><span class="card-title">📊 Tất cả chuỗi dự báo</span></div>
                <div class="table-wrapper">
                    <table>
                        <thead>
                            <tr>
                                <th>Thuốc</th>
                                <th>Loại dự báo</th>
                                <th>Mô hình AI</th>
                                <th>Tạo lúc</th>
                                <th>Chu kỳ</th>
                                <th>Thao tác</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:choose>
                                <c:when test="${not empty LIST_DATA}">
                                    <c:forEach var="fs" items="${LIST_DATA}">
                                        <tr>
                                            <td><strong>${fs.drugName}</strong> <span
                                                    class="badge badge-muted font-mono">${fs.drugCode}</span></td>
                                            <td><span class="badge badge-info">${fs.forecastType}</span></td>
                                            <td><span class="badge badge-purple">${fs.modelName}</span></td>
                                            <td>${fs.createdAt}</td>
                                            <td>${fs.horizonDays} ngày</td>
                                            <td><a href="${pageContext.request.contextPath}/ForecastController?action=Detail&seriesId=${fs.seriesId}"
                                                    class="btn btn-secondary btn-sm">📈 Chi tiết</a></td>
                                        </tr>
                                    </c:forEach>
                                </c:when>
                                <c:otherwise>
                                    <tr>
                                        <td colspan="6">
                                            <div class="empty-state">
                                                <div class="empty-icon">🤖</div>
                                                <p>Chưa có dữ liệu dự báo. <a
                                                        href="${pageContext.request.contextPath}/ForecastController?action=ReorderSuggest">Xem
                                                        gợi ý nhập hàng</a></p>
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