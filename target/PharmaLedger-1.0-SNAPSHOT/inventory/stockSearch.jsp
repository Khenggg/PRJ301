<%@page contentType="text/html" pageEncoding="UTF-8" %>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<jsp:include page="/common/header.jsp">
            <jsp:param name="pageTitle" value="Tra cứu tồn kho" />
        </jsp:include>
        <div class="page-content">
            <div class="page-header">
                <h2><span class="icon">🔍</span> Tra cứu tồn kho</h2>
            </div>
            <form action="${pageContext.request.contextPath}/InventoryController" method="get" class="search-bar">
                <input type="hidden" name="action" value="Search">
                <div class="search-input-wrap">
                    <span class="search-icon">🔍</span>
                    <input type="text" name="keyword" class="form-control" placeholder="Tên thuốc, mã thuốc, số lô..."
                        value="${keyword}">
                </div>
                <button type="submit" class="btn btn-primary">Tìm kiếm</button>
                <a href="${pageContext.request.contextPath}/InventoryController?action=Dashboard"
                    class="btn btn-secondary">← Dashboard</a>
            </form>
            <c:if test="${not empty keyword}">
                <p class="text-muted mt-8">Kết quả cho: <strong>"${keyword}"</strong> — ${fn:length(LIST_DATA)} lô tìm
                    thấy</p>
            </c:if>
            <div class="card">
                <div class="table-wrapper">
                    <table>
                        <thead>
                            <tr>
                                <th>Thuốc</th>
                                <th>Mã thuốc</th>
                                <th>Số lô</th>
                                <th>Vị trí</th>
                                <th>Số lượng</th>
                                <th>Ngày hết hạn</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:choose>
                                <c:when test="${not empty LIST_DATA}">
                                    <c:forEach var="ib" items="${LIST_DATA}">
                                        <tr>
                                            <td><strong>${ib.drugName}</strong></td>
                                            <td><span class="badge badge-muted font-mono">${ib.drugCode}</span></td>
                                            <td class="font-mono">${ib.batchNumber}</td>
                                            <td>${ib.locationName}</td>
                                            <td class="text-center"><strong>${ib.quantity}</strong></td>
                                            <td style="color:var(--warning);">${ib.expiryDate}</td>
                                        </tr>
                                    </c:forEach>
                                </c:when>
                                <c:otherwise>
                                    <tr>
                                        <td colspan="6">
                                            <div class="empty-state">
                                                <div class="empty-icon">🔍</div>
                                                <p>Không có kết quả${not empty keyword ? ' cho
                                                    &quot;'.concat(keyword).concat('&quot;') : ''}</p>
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