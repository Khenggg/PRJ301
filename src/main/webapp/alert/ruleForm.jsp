<%@page contentType="text/html" pageEncoding="UTF-8" %>
    <%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
        <c:set var="isEdit" value="${not empty ITEM_DATA}" />
        <jsp:include page="/common/header.jsp">
            <jsp:param name="pageTitle" value="${isEdit ? 'Sửa quy tắc' : 'Thêm quy tắc'}" />
        </jsp:include>
        <div class="page-content">
            <div class="page-header">
                <h2><span class="icon">⚙️</span> ${isEdit ? 'Sửa quy tắc cảnh báo' : 'Thêm quy tắc cảnh báo'}</h2>
                <a href="${pageContext.request.contextPath}/MainController?controller=AlertController&action=List" class="btn btn-secondary">←
                    Danh sách quy tắc</a>
            </div>
            <div class="card">
                <form action="${pageContext.request.contextPath}/MainController" method="post">
                    <input type="hidden" name="controller" value="AlertController">
                    <input type="hidden" name="action" value="${isEdit ? 'Update' : 'Create'}">
                    <c:if test="${isEdit}"><input type="hidden" name="ruleId" value="${ITEM_DATA.ruleId}"></c:if>
                    <div class="form-grid">
                        <div class="form-group"><label class="form-label">Tên quy tắc *</label><input
                                class="form-control" name="ruleName" required value="${ITEM_DATA.ruleName}"></div>
                        <div class="form-group">
                            <label class="form-label">Loại quy tắc *</label>
                            <select class="form-control" name="ruleType" required>
                                <option value="LOW_STOCK" ${ITEM_DATA.ruleType eq 'LOW_STOCK' ? 'selected' :''}>Tồn kho
                                    thấp (LOW_STOCK)</option>
                                <option value="NEAR_EXPIRY" ${ITEM_DATA.ruleType eq 'NEAR_EXPIRY' ? 'selected' :''}>Cận
                                    hết hạn (NEAR_EXPIRY)</option>
                                <option value="NO_MOVEMENT" ${ITEM_DATA.ruleType eq 'NO_MOVEMENT' ? 'selected' :''}>
                                    Không xuất nhập (NO_MOVEMENT)</option>
                                <option value="EXPIRED" ${ITEM_DATA.ruleType eq 'EXPIRED' ? 'selected' :''}>Đã hết hạn
                                    (EXPIRED)</option>
                            </select>
                        </div>
                        <div class="form-group">
                            <label class="form-label">Ngưỡng kích hoạt *</label>
                            <input type="number" class="form-control" name="threshold" required
                                value="${ITEM_DATA.threshold}" placeholder="vd: 7 (ngày) hoặc 100 (SL)">
                            <p class="form-hint">Ý nghĩa tuỳ loại: số ngày cận hạn, số lượng tồn tối thiểu...</p>
                        </div>
                        <div class="form-group">
                            <label class="form-label">Mức độ</label>
                            <select class="form-control" name="severity">
                                <option value="LOW" ${ITEM_DATA.severity eq 'LOW' ? 'selected' :''}>🟢 LOW</option>
                                <option value="MEDIUM" ${ITEM_DATA.severity eq 'MEDIUM' ? 'selected' :''}>🟡 MEDIUM
                                </option>
                                <option value="HIGH" ${ITEM_DATA.severity eq 'HIGH' ? 'selected' :''}>🔴 HIGH</option>
                                <option value="CRITICAL" ${ITEM_DATA.severity eq 'CRITICAL' ? 'selected' :''}>⛔ CRITICAL
                                </option>
                            </select>
                        </div>
                        <div class="form-group">
                            <label class="form-label">Thuốc áp dụng</label>
                            <select class="form-control" name="drugId">
                                <option value="">-- Tất cả thuốc --</option>
                                <c:forEach var="d" items="${drugList}">
                                    <option value="${d.drugId}" ${ITEM_DATA.drugId eq d.drugId ? 'selected' :''}>
                                        [${d.drugCode}] ${d.drugName}</option>
                                </c:forEach>
                            </select>
                        </div>
                        <div class="form-group full"><label class="form-label">Mô tả</label><textarea
                                class="form-control" name="description" rows="2">${ITEM_DATA.description}</textarea>
                        </div>
                    </div>
                    <div class="form-actions">
                        <a href="${pageContext.request.contextPath}/MainController?controller=AlertController&action=List"
                            class="btn btn-secondary">Hủy</a>
                        <button type="submit" class="btn btn-primary">${isEdit ? '💾 Lưu' : '➕ Tạo quy tắc'}</button>
                    </div>
                </form>
            </div>
        </div>
        <jsp:include page="/common/footer.jsp" />