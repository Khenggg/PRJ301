<%@page contentType="text/html" pageEncoding="UTF-8" %>
    <%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
        <c:set var="isEdit" value="${not empty ITEM_DATA}" />
        <jsp:include page="/common/header.jsp">
            <jsp:param name="pageTitle" value="${isEdit ? 'Sửa lô thuốc' : 'Thêm lô thuốc'}" />
        </jsp:include>
        <div class="page-content">
            <div class="page-header">
                <h2><span class="icon">${isEdit ? '✏️' : '➕'}</span> ${isEdit ? 'Sửa lô thuốc' : 'Thêm lô mới'}</h2>
                <a href="${pageContext.request.contextPath}/BatchController?action=List" class="btn btn-secondary">←
                    Danh sách lô</a>
            </div>
            <div class="card">
                <form action="${pageContext.request.contextPath}/BatchController" method="post" accept-charset="UTF-8">
                    <input type="hidden" name="action" value="${isEdit ? 'Update' : 'Create'}">
                    <c:if test="${isEdit}"><input type="hidden" name="batchId" value="${ITEM_DATA.batchId}"></c:if>
                    <c:if test="${!isEdit && not empty param.returnUrl}"><input type="hidden" name="returnUrl" value="<c:out value='${param.returnUrl}'/>"></c:if>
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
                    <c:if test="${isEdit && not empty batchBalances}">
                        <h3 class="form-section-title" style="margin:16px 0 8px;font-size:14px;color:var(--text-secondary);">Vị trí nhập kho (InventoryBalances)</h3>
                        <p style="margin-bottom:10px;font-size:13px;">Chỉnh sửa vị trí và số lượng tồn theo từng dòng. Lưu form để cập nhật.</p>
                        <div class="table-wrapper" style="margin-bottom:16px;">
                            <table class="line-table">
                                <thead>
                                    <tr>
                                        <th>Vị trí kho</th>
                                        <th>Số lượng</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    <c:forEach var="bal" items="${batchBalances}">
                                        <tr>
                                            <td>
                                                <input type="hidden" name="balanceId" value="${bal.balanceId}">
                                                <select class="form-control" name="balanceLocationId" required>
                                                    <option value="">-- Chọn vị trí --</option>
                                                    <c:forEach var="loc" items="${locationList}">
                                                        <option value="${loc.locationId}" ${bal.locationId eq loc.locationId ? 'selected' : ''}>${loc.locationName}</option>
                                                    </c:forEach>
                                                </select>
                                            </td>
                                            <td><input type="number" class="form-control" name="balanceQuantity" min="0" value="${bal.quantity}" required style="max-width:120px;"></td>
                                        </tr>
                                    </c:forEach>
                                </tbody>
                            </table>
                        </div>
                    </c:if>
                    <c:if test="${isEdit && empty batchBalances}">
                        <p style="margin:10px 0;font-size:13px;color:var(--text-secondary);">Lô này chưa có dòng tồn kho. Sau khi duyệt phiếu nhập sẽ có dữ liệu tại đây.</p>
                    </c:if>
                    <div class="form-actions">
                        <a href="${not empty param.returnUrl ? param.returnUrl : pageContext.request.contextPath.concat('/BatchController?action=List')}"
                            class="btn btn-secondary">Hủy</a>
                        <button type="submit" class="btn btn-primary">${isEdit ? '💾 Lưu' : '➕ Tạo lô'}</button>
                    </div>
                </form>
            </div>
        </div>
        <jsp:include page="/common/footer.jsp" />