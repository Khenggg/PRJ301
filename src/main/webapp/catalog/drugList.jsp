<%@page contentType="text/html" pageEncoding="UTF-8" %>
    <%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
        <jsp:include page="/common/header.jsp">
            <jsp:param name="pageTitle" value="Danh mục thuốc" />
        </jsp:include>
        <div class="page-content">
            <div class="page-header">
                <h2><span class="icon">💊</span> Danh mục thuốc</h2>
                <a href="${pageContext.request.contextPath}/MainController?controller=DrugController&action=Create" class="btn btn-primary">➕ Thêm
                    thuốc</a>
            </div>
            <form action="${pageContext.request.contextPath}/MainController" method="get" class="search-bar">
                <input type="hidden" name="controller" value="DrugController">
                <input type="hidden" name="action" value="Search">
                <div class="search-input-wrap">
                    <span class="search-icon">🔍</span>
                    <input type="text" name="keyword" class="form-control" placeholder="Tìm theo tên, mã, hoạt chất..."
                        value="${keyword}">
                </div>
                <button type="submit" class="btn btn-primary">Tìm</button>
                <a href="${pageContext.request.contextPath}/MainController?controller=DrugController&action=List" class="btn btn-secondary">Đặt
                    lại</a>
            </form>
            <div class="card">
                <div class="table-wrapper">
                    <table>
                        <thead>
                            <tr>
                                <th>Mã thuốc</th>
                                <th>Tên thuốc</th>
                                <th>Hoạt chất</th>
                                <th>Dạng bào chế</th>
                                <th>Hàm lượng</th>
                                <th>Đơn vị</th>
                                <th>Tồn min</th>
                                <th>Trạng thái</th>
                                <th>Thao tác</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:choose>
                                <c:when test="${not empty LIST_DATA}">
                                    <c:forEach var="d" items="${LIST_DATA}">
                                        <tr>
                                            <td><span class="badge badge-muted font-mono">${d.drugCode}</span></td>
                                            <td><strong>${d.drugName}</strong></td>
                                            <td>${d.activeIngredient}</td>
                                            <td>${d.dosageForm}</td>
                                            <td>${d.strength}</td>
                                            <td>${d.unit}</td>
                                            <td class="text-center">${d.minStock}</td>
                                            <td>
                                                <c:choose>
                                                    <c:when test="${d.active}"><span class="badge badge-success">Hoạt
                                                            động</span></c:when>
                                                    <c:otherwise><span class="badge badge-muted">Ngừng</span>
                                                    </c:otherwise>
                                                </c:choose>
                                            </td>
                                            <td>
                                                <div class="d-flex">
                                                    <a href="${pageContext.request.contextPath}/MainController?controller=DrugController&action=Detail&drugId=${d.drugId}"
                                                        class="btn btn-secondary btn-sm">👁</a>
                                                    <a href="${pageContext.request.contextPath}/MainController?controller=DrugController&action=Update&drugId=${d.drugId}"
                                                        class="btn btn-secondary btn-sm">✏️</a>
                                                    <form action="${pageContext.request.contextPath}/MainController"
                                                        method="post" style="display:inline"
                                                        onsubmit="return confirm('Ngừng kinh doanh thuốc này?')">
                                                        <input type="hidden" name="controller" value="DrugController">
                                                        <input type="hidden" name="action" value="Delete"><input
                                                            type="hidden" name="drugId" value="${d.drugId}">
                                                        <button class="btn btn-danger btn-sm">🗑</button>
                                                    </form>
                                                </div>
                                            </td>
                                        </tr>
                                    </c:forEach>
                                </c:when>
                                <c:otherwise>
                                    <tr>
                                        <td colspan="9">
                                            <div class="empty-state">
                                                <div class="empty-icon">💊</div>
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