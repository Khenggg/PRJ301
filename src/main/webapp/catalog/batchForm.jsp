<%@page contentType="text/html" pageEncoding="UTF-8" %>
    <%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
        <c:set var="isEdit" value="${not empty ITEM_DATA}" />
        <jsp:include page="/common/header.jsp">
            <jsp:param name="pageTitle" value="${isEdit ? 'Sửa lô thuốc' : 'Thêm lô thuốc'}" />
        </jsp:include>
        <div class="page-content">
            <div class="page-header">
                <h2><span class="icon">${isEdit ? '✏️' : '➕'}</span> ${isEdit ? 'Sửa lô thuốc' : 'Thêm lô mới'}</h2>
                <a href="${pageContext.request.contextPath}/MainController?controller=BatchController&action=List" class="btn btn-secondary">←
                    Danh sách lô</a>
            </div>
            <div class="card">
                <form action="${pageContext.request.contextPath}/MainController" method="post">
                    <input type="hidden" name="controller" value="BatchController">
                    <input type="hidden" name="action" value="${isEdit ? 'Update' : 'Create'}">
                    <c:if test="${isEdit}"><input type="hidden" name="batchId" value="${ITEM_DATA.batchId}"></c:if>
                    <div class="form-grid">
                        <div class="form-group">
                            <label class="form-label">Thuốc *</label>
                            <select class="form-control" name="drugId" required>
                                <option value="">-- Chọn thuốc --</option>
                                <c:forEach var="d" items="${drugList}">
                                    <option value="${d.drugId}" ${ITEM_DATA.drugId eq d.drugId ? 'selected' :''}>
                                        [${d.drugCode}] ${d.drugName}
                                    </option>
                                </c:forEach>
                            </select>
                        </div>
                        <div class="form-group"><label class="form-label">Số lô *</label><input class="form-control"
                                name="batchNumber" required placeholder="LOT-2025-001" value="${ITEM_DATA.batchNumber}">
                        </div>
                        <div class="form-group"><label class="form-label">Ngày sản xuất</label><input type="date"
                                class="form-control" name="manufactureDate"></div>
                        <div class="form-group"><label class="form-label">Ngày hết hạn *</label><input type="date"
                                class="form-control" name="expiryDate" required></div>
                        <div class="form-group"><label class="form-label">Số lượng ban đầu *</label><input type="number"
                                class="form-control" name="initialQuantity" min="1" required
                                value="${ITEM_DATA.initialQuantity}"></div>
                        <div class="form-group"><label class="form-label">Đơn giá (VNĐ)</label><input type="number"
                                class="form-control" name="unitPrice" step="1000" value="${ITEM_DATA.unitPrice}"></div>
                    </div>
                    <div class="form-actions">
                        <a href="${pageContext.request.contextPath}/MainController?controller=BatchController&action=List"
                            class="btn btn-secondary">Hủy</a>
                        <button type="submit" class="btn btn-primary">${isEdit ? '💾 Lưu' : '➕ Tạo lô'}</button>
                    </div>
                </form>
            </div>
        </div>
        <jsp:include page="/common/footer.jsp" />