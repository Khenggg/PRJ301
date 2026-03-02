<%@page contentType="text/html" pageEncoding="UTF-8" %>
    <%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
        <c:set var="isEdit" value="${not empty ITEM_DATA}" />
        <jsp:include page="/common/header.jsp">
            <jsp:param name="pageTitle" value="${isEdit ? 'Sửa thuốc' : 'Thêm thuốc mới'}" />
        </jsp:include>
        <div class="page-content">
            <div class="page-header">
                <h2><span class="icon">${isEdit ? '✏️' : '➕'}</span> ${isEdit ? 'Chỉnh sửa thuốc' : 'Thêm thuốc mới'}
                </h2>
                <a href="${pageContext.request.contextPath}/DrugController?action=List" class="btn btn-secondary">← Danh
                    sách thuốc</a>
            </div>
            <div class="card">
                <form action="${pageContext.request.contextPath}/DrugController" method="post" accept-charset="UTF-8">
                    <input type="hidden" name="action" value="${isEdit ? 'Update' : 'Create'}">
                    <c:if test="${isEdit}"><input type="hidden" name="drugId" value="${ITEM_DATA.drugId}"></c:if>
                    <c:if test="${!isEdit && not empty param.returnUrl}"><input type="hidden" name="returnUrl" value="<c:out value='${param.returnUrl}'/>"></c:if>
                    <div class="form-grid">
                        <div class="form-group"><label class="form-label">Mã thuốc *</label><input class="form-control"
                                name="drugCode" required placeholder="vd: TH-001" value="${ITEM_DATA.drugCode}"></div>
                        <div class="form-group"><label class="form-label">Tên thuốc *</label><input class="form-control"
                                name="drugName" required placeholder="Tên thương mại" value="${ITEM_DATA.drugName}">
                        </div>
                        <div class="form-group"><label class="form-label">Hoạt chất</label><input class="form-control"
                                name="activeIngredient" placeholder="vd: Paracetamol"
                                value="${ITEM_DATA.activeIngredient}"></div>
                        <div class="form-group">
                            <label class="form-label">Dạng bào chế</label>
                            <select class="form-control" name="dosageForm">
                                <option value="">-- Chọn --</option>
                                <option value="Tablet" ${ITEM_DATA.dosageForm eq 'Tablet' ? 'selected' :''}>Viên nén
                                    (Tablet)</option>
                                <option value="Capsule" ${ITEM_DATA.dosageForm eq 'Capsule' ? 'selected' :''}>Viên nang
                                    (Capsule)</option>
                                <option value="Injection" ${ITEM_DATA.dosageForm eq 'Injection' ? 'selected' :''}>Tiêm
                                    (Injection)</option>
                                <option value="Syrup" ${ITEM_DATA.dosageForm eq 'Syrup' ? 'selected' :''}>Siro (Syrup)
                                </option>
                                <option value="Cream" ${ITEM_DATA.dosageForm eq 'Cream' ? 'selected' :''}>Kem (Cream)
                                </option>
                                <option value="Solution" ${ITEM_DATA.dosageForm eq 'Solution' ? 'selected' :''}>Dung
                                    dịch</option>
                                <option value="Powder" ${ITEM_DATA.dosageForm eq 'Powder' ? 'selected' :''}>Bột</option>
                            </select>
                        </div>
                        <div class="form-group"><label class="form-label">Hàm lượng</label><input class="form-control"
                                name="strength" placeholder="vd: 500mg" value="${ITEM_DATA.strength}"></div>
                        <div class="form-group">
                            <label class="form-label">Đơn vị tính *</label>
                            <select class="form-control" name="unit">
                                <option value="Hộp" ${ITEM_DATA.unit eq 'Hộp' ? 'selected' :''}>Hộp</option>
                                <option value="Chai" ${ITEM_DATA.unit eq 'Chai' ? 'selected' :''}>Chai</option>
                                <option value="Lọ" ${ITEM_DATA.unit eq 'Lọ' ? 'selected' :''}>Lọ</option>
                                <option value="Ống" ${ITEM_DATA.unit eq 'Ống' ? 'selected' :''}>Ống</option>
                                <option value="Viên" ${ITEM_DATA.unit eq 'Viên' ? 'selected' :''}>Viên</option>
                            </select>
                        </div>
                        <div class="form-group">
                            <label class="form-label">Tồn kho tối thiểu</label>
                            <input type="number" class="form-control" name="minStock" min="0"
                                value="${not empty ITEM_DATA.minStock ? ITEM_DATA.minStock : 0}">
                            <p class="form-hint">Cảnh báo khi tồn xuống dưới mức này</p>
                        </div>
                        <div class="form-group full"><label class="form-label">Mô tả</label><textarea
                                class="form-control" name="description" rows="3"
                                placeholder="Ghi chú thêm...">${ITEM_DATA.description}</textarea></div>
                    </div>
                    <div class="form-actions">
                        <a href="${not empty param.returnUrl ? param.returnUrl : pageContext.request.contextPath.concat('/DrugController?action=List')}"
                            class="btn btn-secondary">Hủy</a>
                        <button type="submit" class="btn btn-primary">${isEdit ? '💾 Lưu thay đổi' : '➕ Thêm
                            thuốc'}</button>
                    </div>
                </form>
            </div>
        </div>
        <jsp:include page="/common/footer.jsp" />