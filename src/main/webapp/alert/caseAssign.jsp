<%@page contentType="text/html" pageEncoding="UTF-8" %>
    <%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
        <jsp:include page="/common/header.jsp">
            <jsp:param name="pageTitle" value="Phân công Case" />
        </jsp:include>
        <div class="page-content">
            <div class="page-header">
                <h2><span class="icon">👤</span> Phân công Case #${ITEM_DATA.caseId}</h2>
                <a href="${pageContext.request.contextPath}/MainController?controller=CaseController&action=Detail&caseId=${ITEM_DATA.caseId}"
                    class="btn btn-secondary">← Chi tiết</a>
            </div>
            <div class="card" style="max-width:480px;">
                <form action="${pageContext.request.contextPath}/MainController" method="post">
                    <input type="hidden" name="controller" value="CaseController">
                    <input type="hidden" name="action" value="Assign">
                    <input type="hidden" name="caseId" value="${ITEM_DATA.caseId}">
                    <div class="form-group">
                        <label class="form-label">Phân công cho *</label>
                        <select class="form-control" name="assigneeId" required>
                            <option value="">-- Chọn người phụ trách --</option>
                            <c:forEach var="u" items="${userList}">
                                <option value="${u.userId}" ${ITEM_DATA.assigneeId eq u.userId ? 'selected' :''}>
                                    ${u.fullname} (${u.username})</option>
                            </c:forEach>
                        </select>
                    </div>
                    <div class="form-group" style="margin-top:12px;">
                        <label class="form-label">Ghi chú phân công</label>
                        <textarea class="form-control" name="notes" rows="3"
                            placeholder="Hướng dẫn hoặc ghi chú..."></textarea>
                    </div>
                    <div class="form-actions">
                        <a href="${pageContext.request.contextPath}/MainController?controller=CaseController&action=Detail&caseId=${ITEM_DATA.caseId}"
                            class="btn btn-secondary">Hủy</a>
                        <button type="submit" class="btn btn-primary">👤 Phân công</button>
                    </div>
                </form>
            </div>
        </div>
        <jsp:include page="/common/footer.jsp" />