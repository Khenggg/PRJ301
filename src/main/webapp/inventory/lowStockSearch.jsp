<%@page contentType="text/html" pageEncoding="UTF-8" %>
    <%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
        <jsp:include page="/common/header.jsp">
            <jsp:param name="pageTitle" value="Tồn kho thấp" />
        </jsp:include>
        <div class="page-content">
            <div class="page-header">
                <h2><span class="icon">📉</span> Mặt hàng tồn kho thấp</h2>
            </div>
            <div class="alert-box error">🚨 Các mặt hàng có tổng tồn kho thấp hơn mức tối thiểu được cấu hình. Cần đặt
                hàng bổ sung!</div>
            <div class="card">
                <div class="table-wrapper">
                    <table>
                        <thead>
                            <tr>
                                <th>Thuốc</th>
                                <th>Mã thuốc</th>
                                <th>Số lô</th>
                                <th>Vị trí</th>
                                <th>Tồn hiện tại</th>
                                <th>Min Stock</th>
                                <th>Hành động</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:choose>
                                <c:when test="${not empty LIST_DATA}">
                                    <c:forEach var="ib" items="${LIST_DATA}">
                                        <tr>
                                            <td><strong>${ib.drugName}</strong></td>
                                            <td><span class="badge badge-danger font-mono">${ib.drugCode}</span></td>
                                            <td class="font-mono">${ib.batchNumber}</td>
                                            <td>${ib.locationName}</td>
                                            <td class="text-center"><strong class="text-danger">${ib.quantity}</strong>
                                            </td>
                                            <td class="text-center"><c:choose><c:when test="${ib.minStock != null}">${ib.minStock}</c:when><c:otherwise>–</c:otherwise></c:choose></td>
                                            <td>
                                                <a href="${pageContext.request.contextPath}/InboundController?action=Create"
                                                    class="btn btn-primary btn-sm">📥 Đặt nhập</a>
                                                <a href="${pageContext.request.contextPath}/ForecastController?action=ReorderSuggest"
                                                    class="btn btn-secondary btn-sm">🔄 Gợi ý</a>
                                            </td>
                                        </tr>
                                    </c:forEach>
                                </c:when>
                                <c:otherwise>
                                    <tr>
                                        <td colspan="7">
                                            <div class="empty-state">
                                                <div class="empty-icon">✅</div>
                                                <p>Tất cả mặt hàng đều đủ tồn kho!</p>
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