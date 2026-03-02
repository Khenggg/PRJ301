<%@page contentType="text/html" pageEncoding="UTF-8" %>
    <%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
        <jsp:include page="/common/header.jsp">
            <jsp:param name="pageTitle" value="Phiếu nhập kho" />
        </jsp:include>
        <div class="page-content">
            <div class="page-header">
                <h2><span class="icon">📥</span> Phiếu nhập kho</h2>
                <a href="${pageContext.request.contextPath}/InboundController?action=Create" class="btn btn-primary">➕
                    Tạo phiếu nhập</a>
            </div>
            <div class="filter-tabs">
                <a href="${pageContext.request.contextPath}/InboundController?action=List"
                    class="filter-tab ${empty param.status ? 'active':''}">Tất cả</a>
                <a href="${pageContext.request.contextPath}/InboundController?action=List&status=PENDING"
                    class="filter-tab ${param.status eq 'PENDING' ? 'active':''}">🟡 Chờ duyệt</a>
                <a href="${pageContext.request.contextPath}/InboundController?action=List&status=APPROVED"
                    class="filter-tab ${param.status eq 'APPROVED' ? 'active':''}">✅ Đã duyệt</a>
            </div>
            <div class="card">
                <div class="table-wrapper">
                    <table>
                        <thead>
                            <tr>
                                <th>Mã phiếu</th>
                                <th>Nhà cung cấp</th>
                                <th>Ngày tạo</th>
                                <th>Ngày nhận</th>
                                <th>Tổng tiền</th>
                                <th>Trạng thái</th>
                                <th>Người tạo</th>
                                <th>Thao tác</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:choose>
                                <c:when test="${not empty LIST_DATA}">
                                    <c:forEach var="o" items="${LIST_DATA}">
                                        <tr>
                                            <td class="font-mono"><strong>${o.orderCode}</strong></td>
                                            <td>${o.supplierName}</td>
                                            <td>${o.orderDate}</td>
                                            <td>${o.receivedDate}</td>
                                            <td class="text-right">${o.totalAmount}</td>
                                            <td>
                                                <c:choose>
                                                    <c:when test="${o.status eq 'PENDING'}"><span
                                                            class="badge badge-warning">Chờ duyệt</span></c:when>
                                                    <c:when test="${o.status eq 'APPROVED'}"><span
                                                            class="badge badge-success">Đã duyệt</span></c:when>
                                                    <c:when test="${o.status eq 'CANCELLED'}"><span
                                                            class="badge badge-muted">Đã bãi bỏ</span></c:when>
                                                    <c:otherwise><span class="badge badge-muted">${o.status}</span>
                                                    </c:otherwise>
                                                </c:choose>
                                            </td>
                                            <td>${o.createdByName}</td>
                                            <td>
                                                <div class="d-flex">
                                                    <a href="${pageContext.request.contextPath}/InboundController?action=Detail&orderId=${o.orderId}"
                                                        class="btn btn-secondary btn-sm">👁</a>
                                                    <c:if test="${o.status eq 'PENDING'}">
                                                        <form
                                                            action="${pageContext.request.contextPath}/InboundController"
                                                            method="post" style="display:inline" accept-charset="UTF-8"
                                                            onsubmit="return confirm('Duyệt phiếu này và cộng tồn kho?')">
                                                            <input type="hidden" name="action" value="Approve"><input
                                                                type="hidden" name="orderId" value="${o.orderId}">
                                                            <button class="btn btn-success btn-sm">✅ Duyệt</button>
                                                        </form>
                                                        <form
                                                            action="${pageContext.request.contextPath}/InboundController"
                                                            method="post" style="display:inline" accept-charset="UTF-8"
                                                            onsubmit="return confirm('Bãi bỏ phiếu nhập này?')">
                                                            <input type="hidden" name="action" value="Cancel"><input
                                                                type="hidden" name="orderId" value="${o.orderId}">
                                                            <button type="submit" class="btn btn-secondary btn-sm">Bãi bỏ</button>
                                                        </form>
                                                    </c:if>
                                                </div>
                                            </td>
                                        </tr>
                                    </c:forEach>
                                </c:when>
                                <c:otherwise>
                                    <tr>
                                        <td colspan="8">
                                            <div class="empty-state">
                                                <div class="empty-icon">📥</div>
                                                <p>Chưa có phiếu nhập</p>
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