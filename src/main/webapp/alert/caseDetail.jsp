<%@page contentType="text/html" pageEncoding="UTF-8" %>
    <%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
        <jsp:include page="/common/header.jsp">
            <jsp:param name="pageTitle" value="Chi tiết Case" />
        </jsp:include>
        <div class="page-content">
            <c:set var="ct" value="${ITEM_DATA}" />
            <div class="page-header">
                <h2><span class="icon">📁</span> Case #${ct.caseId}: ${ct.alertTitle}</h2>
                <div class="d-flex">
                    <a href="${pageContext.request.contextPath}/MainController?controller=CaseController&action=List" class="btn btn-secondary">←
                        Danh sách</a>
                    <a href="${pageContext.request.contextPath}/MainController?controller=CaseController&action=Assign&caseId=${ct.caseId}"
                        class="btn btn-secondary">👤 Phân công</a>
                    <c:if test="${ct.status ne 'CLOSED'}">
                        <a href="${pageContext.request.contextPath}/MainController?controller=CaseController&action=Close&caseId=${ct.caseId}"
                            class="btn btn-success">✅ Đóng case</a>
                    </c:if>
                </div>
            </div>
            <div class="two-col">
                <div class="card">
                    <div class="card-header"><span class="card-title">📋 Thông tin case</span></div>
                    <div class="detail-grid">
                        <div class="detail-item">
                            <div class="detail-label">ID</div>
                            <div class="detail-value font-mono">${ct.caseId}</div>
                        </div>
                        <div class="detail-item">
                            <div class="detail-label">Tiêu đề</div>
                            <div class="detail-value"><strong>${ct.alertTitle}</strong></div>
                        </div>
                        <div class="detail-item">
                            <div class="detail-label">Cảnh báo LK</div>
                            <div class="detail-value">
                                <c:choose>
                                    <c:when test="${not empty ct.eventId}"><a
                                            href="${pageContext.request.contextPath}/MainController?controller=AlertController&action=AlertDetail&eventId=${ct.eventId}">🚨
                                            Alert #${ct.eventId}</a></c:when>
                                    <c:otherwise>–</c:otherwise>
                                </c:choose>
                            </div>
                        </div>
                        <div class="detail-item">
                            <div class="detail-label">Ưu tiên</div>
                            <div class="detail-value">
                                <c:choose>
                                    <c:when test="${ct.priority eq 'CRITICAL'}"><span class="badge badge-critical">⛔
                                            CRITICAL</span></c:when>
                                    <c:when test="${ct.priority eq 'HIGH'}"><span class="badge badge-danger">HIGH</span>
                                    </c:when>
                                    <c:when test="${ct.priority eq 'MEDIUM'}"><span
                                            class="badge badge-warning">MEDIUM</span></c:when>
                                    <c:otherwise><span class="badge badge-success">LOW</span></c:otherwise>
                                </c:choose>
                            </div>
                        </div>
                        <div class="detail-item">
                            <div class="detail-label">Trạng thái</div>
                            <div class="detail-value">
                                <c:choose>
                                    <c:when test="${ct.status eq 'OPEN'}"><span class="badge badge-open">OPEN</span>
                                    </c:when>
                                    <c:when test="${ct.status eq 'IN_PROGRESS'}"><span class="badge badge-warning">In
                                            Progress</span></c:when>
                                    <c:when test="${ct.status eq 'CLOSED'}"><span
                                            class="badge badge-resolved">Closed</span></c:when>
                                </c:choose>
                            </div>
                        </div>
                        <div class="detail-item">
                            <div class="detail-label">Người phụ trách</div>
                            <div class="detail-value">${empty ct.assigneeName ? 'Chưa phân công' : ct.assigneeName}
                            </div>
                        </div>
                        <div class="detail-item">
                            <div class="detail-label">Tạo lúc</div>
                            <div class="detail-value">${ct.createdAt}</div>
                        </div>
                        <div class="detail-item">
                            <div class="detail-label">Đóng lúc</div>
                            <div class="detail-value">${ct.closedAt}</div>
                        </div>
                    </div>
                </div>
                <div class="card">
                    <div class="card-header"><span class="card-title">📝 Mô tả & Giải pháp</span></div>
                    <div class="detail-label">Mô tả</div>
                    <div style="background:var(--bg-hover);border-radius:var(--radius);padding:12px;margin-top:8px;">
                        ${empty ct.alertType ? 'Không có mô tả' : ct.alertType}</div>
                    <c:if test="${not empty ct.resolution}">
                        <div class="detail-label" style="margin-top:16px;">Giải pháp</div>
                        <div
                            style="background:rgba(63,185,80,0.08);border-radius:var(--radius);padding:12px;margin-top:8px;border-left:3px solid var(--success);">
                            ${ct.resolution}</div>
                    </c:if>
                </div>
            </div>
        </div>
        <jsp:include page="/common/footer.jsp" />