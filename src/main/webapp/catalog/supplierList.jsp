<%@page contentType="text/html" pageEncoding="UTF-8" %>
    <%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
        <jsp:include page="/common/header.jsp">
            <jsp:param name="pageTitle" value="Nhà cung cấp" />
        </jsp:include>
        <div class="page-content">
            <div class="page-header">
                <h2><span class="icon">🏪</span> Nhà cung cấp</h2>
                <a href="${pageContext.request.contextPath}/MainController?controller=SupplierController&action=Create" class="btn btn-primary">➕
                    Thêm NCC</a>
            </div>
            <div class="card">
                <div class="table-wrapper">
                    <table>
                        <thead>
                            <tr>
                                <th>Mã NCC</th>
                                <th>Tên công ty</th>
                                <th>Người liên hệ</th>
                                <th>Điện thoại</th>
                                <th>Email</th>
                                <th>MST</th>
                                <th>Trạng thái</th>
                                <th>Thao tác</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:choose>
                                <c:when test="${not empty LIST_DATA}">
                                    <c:forEach var="s" items="${LIST_DATA}">
                                        <tr>
                                            <td><span class="badge badge-muted font-mono">${s.supplierCode}</span></td>
                                            <td><strong>${s.supplierName}</strong></td>
                                            <td>${s.contactPerson}</td>
                                            <td>${s.phone}</td>
                                            <td>${s.email}</td>
                                            <td class="font-mono">${s.taxCode}</td>
                                            <td>
                                                <c:choose>
                                                    <c:when test="${s.active}"><span class="badge badge-success">Hoạt
                                                            động</span></c:when>
                                                    <c:otherwise><span class="badge badge-muted">Ngừng</span>
                                                    </c:otherwise>
                                                </c:choose>
                                            </td>
                                            <td>
                                                <div class="d-flex">
                                                    <a href="${pageContext.request.contextPath}/MainController?controller=SupplierController&action=Update&supplierId=${s.supplierId}"
                                                        class="btn btn-secondary btn-sm">✏️</a>
                                                    <form action="${pageContext.request.contextPath}/MainController"
                                                        method="post" style="display:inline"
                                                        onsubmit="return confirm('Ngừng hợp tác?')">
                                                        <input type="hidden" name="controller" value="SupplierController">
                                                        <input type="hidden" name="action" value="Delete"><input
                                                            type="hidden" name="supplierId" value="${s.supplierId}">
                                                        <button class="btn btn-danger btn-sm">🗑</button>
                                                    </form>
                                                </div>
                                            </td>
                                        </tr>
                                    </c:forEach>
                                </c:when>
                                <c:otherwise>
                                    <tr>
                                        <td colspan="8">
                                            <div class="empty-state">
                                                <div class="empty-icon">🏪</div>
                                                <p>Chưa có nhà cung cấp</p>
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