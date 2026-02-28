<%@page contentType="text/html" pageEncoding="UTF-8" %>
    <%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
        <jsp:include page="/common/header.jsp">
            <jsp:param name="pageTitle" value="Sổ cái tồn kho" />
        </jsp:include>
        <div class="page-content">
            <div class="page-header">
                <h2><span class="icon">📋</span> Sổ cái tồn kho (Stock Ledger)</h2>
            </div>

            <!-- Filter -->
            <form action="${pageContext.request.contextPath}/LedgerController" method="get" class="search-bar">
                <input type="hidden" name="action" value="Search">
                <select name="drugId" class="form-control" style="width:220px;">
                    <option value="">-- Lọc theo thuốc --</option>
                    <c:forEach var="d" items="${drugList}">
                        <option value="${d.drugId}">[${d.drugCode}] ${d.drugName}</option>
                    </c:forEach>
                </select>
                <input type="date" name="fromDate" class="form-control" style="width:160px;">
                <input type="date" name="toDate" class="form-control" style="width:160px;">
                <button type="submit" class="btn btn-primary">Lọc</button>
                <a href="${pageContext.request.contextPath}/LedgerController?action=List" class="btn btn-secondary">Đặt
                    lại</a>
            </form>

            <div class="card">
                <div class="table-wrapper">
                    <table>
                        <thead>
                            <tr>
                                <th>#ID</th>
                                <th>Ngày GD</th>
                                <th>Thuốc</th>
                                <th>Số lô</th>
                                <th>Vị trí</th>
                                <th>Loại GD</th>
                                <th>Số lượng</th>
                                <th>Người thực hiện</th>
                                <th>Ghi chú</th>
                                <th></th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:choose>
                                <c:when test="${not empty LIST_DATA}">
                                    <c:forEach var="sl" items="${LIST_DATA}">
                                        <tr>
                                            <td class="font-mono">${sl.ledgerId}</td>
                                            <td>${sl.transactionDate}</td>
                                            <td><strong>${sl.drugName}</strong></td>
                                            <td class="font-mono">${sl.batchNumber}</td>
                                            <td>${sl.locationName}</td>
                                            <td>
                                                <c:choose>
                                                    <c:when test="${sl.transactionType eq 'INBOUND'}"><span
                                                            class="badge badge-success">📥 NHẬP</span></c:when>
                                                    <c:when test="${sl.transactionType eq 'OUTBOUND'}"><span
                                                            class="badge badge-warning">📤 XUẤT</span></c:when>
                                                    <c:when test="${sl.transactionType eq 'EXPIRED'}"><span
                                                            class="badge badge-danger">🗑 HỦY</span></c:when>
                                                    <c:otherwise><span
                                                            class="badge badge-muted">${sl.transactionType}</span>
                                                    </c:otherwise>
                                                </c:choose>
                                            </td>
                                            <td class="text-center ${sl.quantity < 0 ? 'text-danger' : 'text-success'}">
                                                <strong>${sl.quantity > 0 ? '+' : ''}${sl.quantity}</strong></td>
                                            <td>${sl.userName}</td>
                                            <td>${sl.reason}</td>
                                            <td><a href="${pageContext.request.contextPath}/LedgerController?action=Detail&ledgerId=${sl.ledgerId}"
                                                    class="btn btn-secondary btn-sm">👁</a></td>
                                        </tr>
                                    </c:forEach>
                                </c:when>
                                <c:otherwise>
                                    <tr>
                                        <td colspan="10">
                                            <div class="empty-state">
                                                <div class="empty-icon">📋</div>
                                                <p>Chưa có giao dịch</p>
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