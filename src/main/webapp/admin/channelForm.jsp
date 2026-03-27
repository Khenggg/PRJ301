<%@page contentType="text/html" pageEncoding="UTF-8" %>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<jsp:include page="/common/header.jsp">
    <jsp:param name="pageTitle" value="${ITEM_DATA != null ? 'Sửa kênh thông báo' : 'Thêm kênh thông báo'}" />
</jsp:include>
<div class="page-content">
    <div class="page-header">
        <h2>${ITEM_DATA != null ? 'Sửa' : 'Thêm'} kênh thông báo</h2>
        <a href="${pageContext.request.contextPath}/MainController?controller=NotificationChannelController&action=List" class="btn btn-secondary">← Danh sách</a>
    </div>
    <div class="card">
        <form action="${pageContext.request.contextPath}/MainController" method="post">
            <input type="hidden" name="controller" value="NotificationChannelController">
            <input type="hidden" name="action" value="${ITEM_DATA != null ? 'Update' : 'Create'}">
            <c:if test="${ITEM_DATA != null}"><input type="hidden" name="channelId" value="${ITEM_DATA.channelId}"></c:if>
            <div class="form-group">
                <label class="form-label">Người dùng</label>
                <select name="userId" class="form-control" required>
                    <option value="">-- Chọn --</option>
                    <c:forEach var="u" items="${userList}">
                        <option value="${u.userId}" ${ITEM_DATA != null && ITEM_DATA.userId == u.userId ? 'selected' : ''}>${u.fullname} (${u.username})</option>
                    </c:forEach>
                </select>
            </div>
            <div class="form-group">
                <label class="form-label">Loại kênh</label>
                <select name="channelType" class="form-control" required>
                    <option value="EMAIL" ${ITEM_DATA != null && ITEM_DATA.channelType eq 'EMAIL' ? 'selected' : ''}>Email</option>
                    <option value="TELEGRAM" ${ITEM_DATA != null && ITEM_DATA.channelType eq 'TELEGRAM' ? 'selected' : ''}>Telegram</option>
                    <option value="SMS" ${ITEM_DATA != null && ITEM_DATA.channelType eq 'SMS' ? 'selected' : ''}>SMS</option>
                </select>
            </div>
            <div class="form-group">
                <label class="form-label">Địa chỉ (email / chat ID / số điện thoại)</label>
                <input type="text" name="channelAddress" class="form-control" value="${ITEM_DATA.channelAddress}" required placeholder="VD: user@example.com hoặc telegram chat ID">
            </div>
            <c:if test="${ITEM_DATA != null}">
            <div class="form-group">
                <label><input type="checkbox" name="isActive" value="1" ${ITEM_DATA.active ? 'checked' : ''}> Bật kênh</label>
            </div>
            </c:if>
            <div class="form-actions">
                <button type="submit" class="btn btn-primary">Lưu</button>
                <a href="${pageContext.request.contextPath}/MainController?controller=NotificationChannelController&action=List" class="btn btn-secondary">Hủy</a>
            </div>
        </form>
    </div>
</div>
<jsp:include page="/common/footer.jsp" />
