<%@page contentType="text/html" pageEncoding="UTF-8" %>
    <%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
        <jsp:include page="/common/header.jsp">
            <jsp:param name="pageTitle" value="Đóng Case" />
        </jsp:include>
        <div class="page-content">
            <div class="page-header">
                <h2><span class="icon">✅</span> Đóng Case #${ITEM_DATA.caseId}: ${ITEM_DATA.alertTitle}</h2>
                <a href="${pageContext.request.contextPath}/MainController?controller=CaseController&action=Detail&caseId=${ITEM_DATA.caseId}"
                    class="btn btn-secondary">← Chi tiết</a>
            </div>
            <div class="card" style="max-width:560px;">
                <div class="alert-box warning" style="margin-bottom:16px;">⚠️ Sau khi đóng, case sẽ không thể chỉnh sửa
                    thêm.</div>
                <form action="${pageContext.request.contextPath}/MainController" method="post">
                    <input type="hidden" name="controller" value="CaseController">
                    <input type="hidden" name="action" value="Close">
                    <input type="hidden" name="caseId" value="${ITEM_DATA.caseId}">
                    <div class="form-group">
                        <label class="form-label">Giải pháp / Kết quả xử lý *</label>
                        <textarea class="form-control" name="resolution" rows="4" required
                            placeholder="Mô tả cách đã xử lý vấn đề, kết quả đạt được..."></textarea>
                    </div>
                    <div class="form-actions" style="margin-top:16px;">
                        <a href="${pageContext.request.contextPath}/MainController?controller=CaseController&action=Detail&caseId=${ITEM_DATA.caseId}"
                            class="btn btn-secondary">Hủy</a>
                        <button type="submit" class="btn btn-success">✅ Xác nhận đóng case</button>
                    </div>
                </form>
            </div>
        </div>
        <jsp:include page="/common/footer.jsp" />