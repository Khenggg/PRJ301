<%@page contentType="text/html" pageEncoding="UTF-8" %>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<jsp:include page="/common/header.jsp">
            <jsp:param name="pageTitle" value="Gợi ý nhập hàng" />
        </jsp:include>
        <div class="page-content">
            <div class="page-header">
                <h2><span class="icon">🔄</span> Gợi ý nhập hàng (AI Reorder)</h2>
                <a href="${pageContext.request.contextPath}/InboundController?action=Create" class="btn btn-primary">📥
                    Tạo phiếu nhập</a>
            </div>

            <div class="alert-box info" style="margin-bottom:16px;">
                🤖 Danh sách dưới đây do AI tính toán dựa trên mức tồn kho hiện tại, mức tiêu thụ trung bình và dự báo
                nhu cầu.
            </div>

            <!-- Summary Stats -->
            <div class="stat-grid" style="margin-bottom:20px;">
                <div class="stat-card">
                    <div class="stat-icon red">🚨</div>
                    <div>
                        <div class="stat-value">${fn:length(LIST_DATA)}</div>
                        <div class="stat-label">Mặt hàng cần nhập</div>
                    </div>
                </div>
                <div class="stat-card">
                    <div class="stat-icon yellow">⏰</div>
                    <div>
                        <div class="stat-value">${needIn7Days != null ? needIn7Days : 0}</div>
                        <div class="stat-label">Cần nhập trong 7 ngày</div>
                    </div>
                </div>
                <div class="stat-card">
                    <div class="stat-icon blue">💰</div>
                    <div>
                        <div class="stat-value"><c:choose><c:when test="${totalEstimatedCost != null}"><fmt:formatNumber value="${totalEstimatedCost}" maxFractionDigits="0" groupingUsed="true"/></c:when><c:otherwise>–</c:otherwise></c:choose></div>
                        <div class="stat-label">Ước tính chi phí</div>
                    </div>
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
                                <th>SL gợi ý nhập</th>
                                <th>Đơn vị</th>
                                <th>Lý do</th>
                                <th>Độ ưu tiên</th>
                                <th>Thao tác</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:choose>
                                <c:when test="${not empty LIST_DATA}">
                                    <c:forEach var="r" items="${LIST_DATA}">
                                        <tr>
                                            <td><strong>${r.drugName}</strong></td>
                                            <td><span class="badge badge-muted font-mono">${r.drugCode}</span></td>
                                            <td class="text-center text-danger"><strong>${r.quantity}</strong></td>
                                            <td class="text-center"><strong
                                                    class="text-success">${r.suggestedQty}</strong></td>
                                            <td>${r.unit}</td>
                                            <td>${r.reason}</td>
                                            <td>
                                                <c:choose>
                                                    <c:when test="${r.priority eq 'CRITICAL'}"><span
                                                            class="badge badge-critical">⛔ URGENT</span></c:when>
                                                    <c:when test="${r.priority eq 'HIGH'}"><span
                                                            class="badge badge-danger">HIGH</span></c:when>
                                                    <c:otherwise><span class="badge badge-warning">MEDIUM</span>
                                                    </c:otherwise>
                                                </c:choose>
                                            </td>
                                            <td>
                                                <a href="${pageContext.request.contextPath}/ForecastController?action=ReorderExplain&drugId=${r.drugId}"
                                                    class="btn btn-secondary btn-sm">🤖 Giải thích</a>
                                                <a href="${pageContext.request.contextPath}/InboundController?action=Create"
                                                    class="btn btn-primary btn-sm">📥 Đặt nhập</a>
                                            </td>
                                        </tr>
                                    </c:forEach>
                                </c:when>
                                <c:otherwise>
                                    <tr>
                                        <td colspan="8">
                                            <div class="empty-state">
                                                <div class="empty-icon">✅</div>
                                                <p>Không có mặt hàng nào cần nhập thêm!</p>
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