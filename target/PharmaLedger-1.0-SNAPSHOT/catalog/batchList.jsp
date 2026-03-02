<%@page contentType="text/html" pageEncoding="UTF-8" %>
    <%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
        <jsp:include page="/common/header.jsp">
            <jsp:param name="pageTitle" value="Quản lý lô thuốc" />
        </jsp:include>
        <div class="page-content">
            <div class="page-header">
                <h2><span class="icon">📦</span> Quản lý lô thuốc</h2>
                <div class="d-flex">
                    <c:choose>
                        <c:when test="${expiredOnly}">
                            <a href="${pageContext.request.contextPath}/BatchController?action=List" class="btn btn-secondary">Chỉ lô còn hạn</a>
                        </c:when>
                        <c:otherwise>
                            <a href="${pageContext.request.contextPath}/BatchController?action=List&expiredOnly=1" class="btn btn-secondary">Chỉ lô đã hết hạn</a>
                        </c:otherwise>
                    </c:choose>
                    <a href="${pageContext.request.contextPath}/InboundController?action=Create" class="btn btn-primary">📥 Tạo phiếu nhập (thêm thuốc/lô/NCC)</a>
                </div>
            </div>
            <div class="card">
                <div class="table-wrapper">
                    <table>
                        <thead>
                            <tr>
                                <th>#ID</th>
                                <th>Thuốc</th>
                                <th>Số lô</th>
                                <th>Ngày SX</th>
                                <th>Ngày HH</th>
                                <th>SL ban đầu</th>
                                <th>SL hiện tại</th>
                                <th>Đơn giá</th>
                                <th>Thao tác</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:choose>
                                <c:when test="${not empty LIST_DATA}">
                                    <c:forEach var="b" items="${LIST_DATA}">
                                        <tr>
                                            <td class="font-mono">${b.batchId}</td>
                                            <td><span class="badge badge-info font-mono">${b.drugCode}</span>
                                                ${b.drugName}</td>
                                            <td class="font-mono">${b.batchNumber}</td>
                                            <td>${b.manufactureDate}</td>
                                            <td style="color:var(--warning);">${b.expiryDate}</td>
                                            <td class="text-center">${b.initialQuantity}</td>
                                            <td class="text-center"><strong>${b.currentQuantity}</strong></td>
                                            <td class="text-right">${b.unitPrice}</td>
                                            <td><a href="${pageContext.request.contextPath}/BatchController?action=Update&batchId=${b.batchId}"
                                                    class="btn btn-secondary btn-sm">✏️</a></td>
                                        </tr>
                                    </c:forEach>
                                </c:when>
                                <c:otherwise>
                                    <tr>
                                        <td colspan="9">
                                            <div class="empty-state">
                                                <div class="empty-icon">📦</div>
                                                <p>Chưa có lô thuốc nào</p>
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