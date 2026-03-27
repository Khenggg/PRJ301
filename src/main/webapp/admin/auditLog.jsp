<%@page contentType="text/html" pageEncoding="UTF-8" %>
    <%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
        <jsp:include page="/common/header.jsp">
            <jsp:param name="pageTitle" value="Nhật ký thao tác" />
        </jsp:include>
        <div class="page-content">
            <div class="page-header">
                <h2><span class="icon">🗒️</span> Nhật ký thao tác (Audit Log)</h2>
                <a href="${pageContext.request.contextPath}/MainController?controller=LedgerController&action=List" class="btn btn-secondary">📋
                    Xem Sổ cái</a>
            </div>
            <div class="alert-box info">
                ℹ️ Nhật ký chi tiết được ghi vào <strong>StockLedger</strong>. Xem tại trang
                <a href="${pageContext.request.contextPath}/MainController?controller=LedgerController&action=List">Sổ cái tồn kho</a>.
            </div>
            <div class="card">
                <div class="table-wrapper">
                    <table>
                        <thead>
                            <tr>
                                <th>Ngày</th>
                                <th>Người dùng</th>
                                <th>Hành động</th>
                                <th>Đối tượng</th>
                                <th>Chi tiết</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:choose>
                                <c:when test="${not empty LIST_DATA}">
                                    <c:forEach var="e" items="${LIST_DATA}">
                                        <tr>
                                            <td>${e.transactionDate}</td>
                                            <td>${e.userName}</td>
                                            <td><span class="badge badge-info">${e.transactionType}</span></td>
                                            <td>${e.drugName} / ${e.batchNumber}</td>
                                            <td>${e.reason}</td>
                                        </tr>
                                    </c:forEach>
                                </c:when>
                                <c:otherwise>
                                    <tr>
                                        <td colspan="5">
                                            <div class="empty-state">
                                                <div class="empty-icon">🗒️</div>
                                                <p>Chưa có nhật ký</p>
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