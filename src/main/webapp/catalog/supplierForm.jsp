<%@page contentType="text/html" pageEncoding="UTF-8" %>
    <%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
        <c:set var="isEdit" value="${not empty ITEM_DATA}" />
        <jsp:include page="/common/header.jsp">
            <jsp:param name="pageTitle" value="${isEdit ? 'Sửa NCC' : 'Thêm NCC'}" />
        </jsp:include>
        <div class="page-content">
            <div class="page-header">
                <h2><span class="icon">${isEdit ? '✏️' : '➕'}</span> ${isEdit ? 'Sửa nhà cung cấp' : 'Thêm nhà cung
                    cấp'}</h2>
                <a href="${pageContext.request.contextPath}/SupplierController?action=List" class="btn btn-secondary">←
                    Danh sách</a>
            </div>
            <div class="card">
                <form action="${pageContext.request.contextPath}/SupplierController" method="post" accept-charset="UTF-8">
                    <input type="hidden" name="action" value="${isEdit ? 'Update' : 'Create'}">
                    <c:if test="${isEdit}"><input type="hidden" name="supplierId" value="${ITEM_DATA.supplierId}">
                    </c:if>
                    <c:if test="${!isEdit && not empty param.returnUrl}"><input type="hidden" name="returnUrl" value="<c:out value='${param.returnUrl}'/>"></c:if>
                    <div class="form-grid">
                        <div class="form-group"><label class="form-label">Mã NCC *</label><input class="form-control"
                                name="supplierCode" required placeholder="NCC-001" value="${ITEM_DATA.supplierCode}">
                        </div>
                        <div class="form-group"><label class="form-label">Tên công ty *</label><input
                                class="form-control" name="supplierName" required value="${ITEM_DATA.supplierName}">
                        </div>
                        <div class="form-group"><label class="form-label">Người liên hệ</label><input
                                class="form-control" name="contactPerson" value="${ITEM_DATA.contactPerson}"></div>
                        <div class="form-group"><label class="form-label">Điện thoại</label><input class="form-control"
                                name="phone" value="${ITEM_DATA.phone}"></div>
                        <div class="form-group"><label class="form-label">Email</label><input type="email"
                                class="form-control" name="email" value="${ITEM_DATA.email}"></div>
                        <div class="form-group"><label class="form-label">Mã số thuế</label><input class="form-control"
                                name="taxCode" value="${ITEM_DATA.taxCode}"></div>
                        <div class="form-group"><label class="form-label">Giá hợp đồng (VNĐ)</label><input type="number"
                                class="form-control" name="contractPrice" step="1000"
                                value="${ITEM_DATA.contractPrice}"></div>
                        <div class="form-group full"><label class="form-label">Địa chỉ</label><textarea
                                class="form-control" name="address" rows="2">${ITEM_DATA.address}</textarea></div>
                    </div>
                    <div class="form-actions">
                        <a href="${not empty param.returnUrl ? param.returnUrl : pageContext.request.contextPath.concat('/SupplierController?action=List')}"
                            class="btn btn-secondary">Hủy</a>
                        <button type="submit" class="btn btn-primary">${isEdit ? '💾 Lưu' : '➕ Tạo'}</button>
                    </div>
                </form>
            </div>
        </div>
        <jsp:include page="/common/footer.jsp" />