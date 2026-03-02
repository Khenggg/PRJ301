<%@page contentType="text/html" pageEncoding="UTF-8" %>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<jsp:include page="/common/header.jsp">
    <jsp:param name="pageTitle" value="Tạo Case" />
</jsp:include>
<div class="page-content">
    <div class="page-header">
        <h2><span class="icon">📁</span> Tạo case mới</h2>
        <a href="${pageContext.request.contextPath}/CaseController?action=List" class="btn btn-secondary">← Danh sách</a>
    </div>
    <c:if test="${not empty ERROR_MESSAGE}">
        <div class="alert alert-danger">${ERROR_MESSAGE}</div>
    </c:if>
    <c:choose>
        <c:when test="${not empty eventId}">
            <div class="card" style="max-width:520px;">
                <form action="${pageContext.request.contextPath}/CaseController" method="post" accept-charset="UTF-8">
                    <input type="hidden" name="action" value="Create">
                    <input type="hidden" name="eventId" value="${eventId}">
                    <div class="form-group">
                        <label class="form-label">Cảnh báo</label>
                        <div class="form-control" style="background:#f5f5f5;">
                            #${ITEM_DATA.eventId} – ${ITEM_DATA.title}
                        </div>
                    </div>
                    <div class="form-group">
                        <label class="form-label">Mã case (tùy chọn)</label>
                        <input type="text" class="form-control" name="caseCode" placeholder="Để trống sẽ dùng CASE-${eventId}">
                    </div>
                    <div class="form-group">
                        <label class="form-label">Ưu tiên *</label>
                        <select class="form-control" name="priority" required>
                            <option value="LOW">LOW</option>
                            <option value="MEDIUM" selected>MEDIUM</option>
                            <option value="HIGH">HIGH</option>
                            <option value="CRITICAL">CRITICAL</option>
                        </select>
                    </div>
                    <div class="form-actions" style="margin-top:16px;">
                        <a href="${pageContext.request.contextPath}/CaseController?action=List" class="btn btn-secondary">Hủy</a>
                        <button type="submit" class="btn btn-primary">Tạo case</button>
                    </div>
                </form>
            </div>
        </c:when>
        <c:otherwise>
            <div class="card" style="max-width:520px;">
                <form action="${pageContext.request.contextPath}/CaseController" method="post" accept-charset="UTF-8">
                    <input type="hidden" name="action" value="Create">
                    <div class="form-group">
                        <label class="form-label">Chọn cảnh báo *</label>
                        <select class="form-control" name="eventId" required>
                            <option value="">-- Chọn cảnh báo để tạo case --</option>
                            <c:forEach var="ev" items="${eventsWithoutCase}">
                                <option value="${ev.eventId}">#${ev.eventId} – ${ev.title} (${ev.status})</option>
                            </c:forEach>
                        </select>
                        <c:if test="${empty eventsWithoutCase}">
                            <p class="text-muted mt-4">Không có cảnh báo nào chưa có case. <a href="${pageContext.request.contextPath}/AlertController?action=AlertList">Xem danh sách cảnh báo</a></p>
                        </c:if>
                    </div>
                    <div class="form-group">
                        <label class="form-label">Mã case (tùy chọn)</label>
                        <input type="text" class="form-control" name="caseCode" placeholder="Để trống sẽ tự tạo">
                    </div>
                    <div class="form-group">
                        <label class="form-label">Ưu tiên *</label>
                        <select class="form-control" name="priority" required>
                            <option value="LOW">LOW</option>
                            <option value="MEDIUM" selected>MEDIUM</option>
                            <option value="HIGH">HIGH</option>
                            <option value="CRITICAL">CRITICAL</option>
                        </select>
                    </div>
                    <div class="form-actions" style="margin-top:16px;">
                        <a href="${pageContext.request.contextPath}/CaseController?action=List" class="btn btn-secondary">Hủy</a>
                        <button type="submit" class="btn btn-primary" ${empty eventsWithoutCase ? 'disabled' : ''}>Tạo case</button>
                    </div>
                </form>
            </div>
        </c:otherwise>
    </c:choose>
</div>
<jsp:include page="/common/footer.jsp" />
