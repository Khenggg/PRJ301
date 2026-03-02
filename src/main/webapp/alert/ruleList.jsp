<%@page contentType="text/html" pageEncoding="UTF-8" %>
    <%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
        <jsp:include page="/common/header.jsp">
            <jsp:param name="pageTitle" value="Quy tắc cảnh báo" />
        </jsp:include>
        <div class="page-content">
            <div class="page-header">
                <h2><span class="icon">⚙️</span> Quy tắc cảnh báo</h2>
                <a href="${pageContext.request.contextPath}/AlertController?action=Create" class="btn btn-primary">➕
                    Thêm quy tắc</a>
            </div>
            <div class="card">
                <div class="table-wrapper">
                    <table>
                        <thead>
                            <tr>
                                <th>Tên quy tắc</th>
                                <th>Loại</th>
                                <th>Ngưỡng</th>
                                <th>Mức độ</th>
                                <th>Thuốc áp dụng</th>
                                <th>Trạng thái</th>
                                <th>Thao tác</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:choose>
                                <c:when test="${not empty LIST_DATA}">
                                    <c:forEach var="r" items="${LIST_DATA}">
                                        <tr>
                                            <td><strong>${r.ruleName}</strong></td>
                                            <td><span class="badge badge-info">${r.ruleType}</span></td>
                                            <td>${r.threshold}</td>
                                            <td>
                                                <c:choose>
                                                    <c:when test="${r.severity eq 'CRITICAL'}"><span
                                                            class="badge badge-critical">🔴 CRITICAL</span></c:when>
                                                    <c:when test="${r.severity eq 'HIGH'}"><span
                                                            class="badge badge-danger">HIGH</span></c:when>
                                                    <c:when test="${r.severity eq 'MEDIUM'}"><span
                                                            class="badge badge-warning">MEDIUM</span></c:when>
                                                    <c:otherwise><span class="badge badge-success">LOW</span>
                                                    </c:otherwise>
                                                </c:choose>
                                            </td>
                                            <td>${empty r.drugId ? 'Tất cả thuốc' : r.drugName}</td>
                                            <td>
                                                <c:choose>
                                                    <c:when test="${r.active}"><span
                                                            class="badge badge-success">Bật</span></c:when>
                                                    <c:otherwise><span class="badge badge-muted">Tắt</span>
                                                    </c:otherwise>
                                                </c:choose>
                                            </td>
                                            <td>
                                                <div class="d-flex">
                                                    <a href="${pageContext.request.contextPath}/AlertController?action=Update&ruleId=${r.ruleId}"
                                                        class="btn btn-secondary btn-sm">✏️</a>
                                                    <form action="${pageContext.request.contextPath}/AlertController"
                                                        method="post" style="display:inline" accept-charset="UTF-8"
                                                        onsubmit="return confirm('Xóa quy tắc?')">
                                                        <input type="hidden" name="action" value="DeleteRule"><input
                                                            type="hidden" name="ruleId" value="${r.ruleId}">
                                                        <button class="btn btn-danger btn-sm">🗑</button>
                                                    </form>
                                                </div>
                                            </td>
                                        </tr>
                                    </c:forEach>
                                </c:when>
                                <c:otherwise>
                                    <tr>
                                        <td colspan="7">
                                            <div class="empty-state">
                                                <div class="empty-icon">⚙️</div>
                                                <p>Chưa có quy tắc nào</p>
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