<%@page contentType="text/html" pageEncoding="UTF-8" %>
    <%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
        <jsp:include page="/common/header.jsp">
            <jsp:param name="pageTitle" value="Thuốc cận hạn dùng" />
        </jsp:include>
        <div class="page-content">
            <div class="page-header">
                <h2><span class="icon">⏰</span> Thuốc cận hạn dùng</h2>
            </div>
            <form action="${pageContext.request.contextPath}/MainController" method="get" class="search-bar">
                <input type="hidden" name="controller" value="InventoryController">
                <input type="hidden" name="action" value="NearExpiry">
                <label class="form-label" style="white-space:nowrap;margin:0;">Trong vòng:</label>
                <select name="days" class="form-control" style="width:140px;">
                    <option value="7" ${days==7 ? 'selected' :''}>7 ngày</option>
                    <option value="14" ${days==14 ? 'selected' :''}>14 ngày</option>
                    <option value="30" ${days==30 ? 'selected' :''}>30 ngày</option>
                    <option value="60" ${days==60 ? 'selected' :''}>60 ngày</option>
                    <option value="90" ${days==90 ? 'selected' :''}>90 ngày</option>
                </select>
                <button type="submit" class="btn btn-warning">⏰ Lọc</button>
            </form>
            <div class="alert-box warning">⚠️ Hiển thị các lô có ngày hết hạn trong <strong>${days} ngày tới</strong> và còn tồn kho.</div>
            <div class="alert-box info" style="margin-top:8px;">
                <strong>Gợi ý luân chuyển:</strong> Ưu tiên xuất trước (FIFO); có thể điều chuyển sang kho/khoa có tiêu thụ cao để giảm lãng phí.
            </div>
            <div class="card">
                <div class="table-wrapper">
                    <table>
                        <thead>
                            <tr>
                                <th>Thuốc</th>
                                <th>Số lô</th>
                                <th>Vị trí</th>
                                <th>Số lượng</th>
                                <th>Ngày hết hạn</th>
                                <th>Còn lại (ngày)</th>
                                <th>Thao tác</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:choose>
                                <c:when test="${not empty LIST_DATA}">
                                    <c:forEach var="ib" items="${LIST_DATA}">
                                        <tr>
                                            <td><strong>${ib.drugName}</strong></td>
                                            <td class="font-mono">${ib.batchNumber}</td>
                                            <td>${ib.locationName}</td>
                                            <td class="text-center">${ib.quantity}</td>
                                            <td><span class="badge badge-warning">${ib.expiryDate}</span></td>
                                            <td class="text-center">
                                                <c:choose>
                                                    <c:when test="${ib.daysToExpiry != null && ib.daysToExpiry < 0}"><span class="badge badge-danger">Đã hết hạn</span></c:when>
                                                    <c:when test="${ib.daysToExpiry != null && ib.daysToExpiry < 7}"><span class="badge badge-danger">${ib.daysToExpiry}</span></c:when>
                                                    <c:when test="${ib.daysToExpiry != null}"><span class="text-warning">${ib.daysToExpiry}</span></c:when>
                                                    <c:otherwise>–</c:otherwise>
                                                </c:choose>
                                            </td>
                                            <td>
                                                <a href="${pageContext.request.contextPath}/MainController?controller=OutboundController&action=Create" class="btn-link">📤 Xuất</a>
                                                <c:if test="${ib.drugId != null}">
                                                    | <a href="${pageContext.request.contextPath}/MainController?controller=LedgerController&action=Search&drugId=${ib.drugId}" class="btn-link">Sổ cái</a>
                                                </c:if>
                                            </td>
                                        </tr>
                                    </c:forEach>
                                </c:when>
                                <c:otherwise>
                                    <tr>
                                        <td colspan="7">
                                            <div class="empty-state">
                                                <div class="empty-icon">✅</div>
                                                <p>Không có lô nào cận hạn trong ${days} ngày tới</p>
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