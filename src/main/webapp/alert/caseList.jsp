<%@page contentType="text/html" pageEncoding="UTF-8" %>
    <%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
        <jsp:include page="/common/header.jsp">
            <jsp:param name="pageTitle" value="Case xử lý" />
        </jsp:include>
        <div class="page-content">
            <div class="page-header">
                <h2><span class="icon">📁</span> Case xử lý</h2>
                <a href="${pageContext.request.contextPath}/MainController?controller=AlertController&action=AlertList" class="btn btn-primary">➕ Tạo case từ cảnh báo</a>
            </div>
            <div class="filter-tabs">
                <a href="${pageContext.request.contextPath}/MainController?controller=CaseController&action=List"
                    class="filter-tab ${empty param.status ? 'active':''}">Tất cả</a>
                <a href="${pageContext.request.contextPath}/MainController?controller=CaseController&action=List&status=OPEN"
                    class="filter-tab ${param.status eq 'OPEN' ? 'active':''}">🔴 OPEN</a>
                <a href="${pageContext.request.contextPath}/MainController?controller=CaseController&action=List&status=IN_PROGRESS"
                    class="filter-tab ${param.status eq 'IN_PROGRESS' ? 'active':''}">🟡 In Progress</a>
                <a href="${pageContext.request.contextPath}/MainController?controller=CaseController&action=List&status=CLOSED"
                    class="filter-tab ${param.status eq 'CLOSED' ? 'active':''}">🟢 Closed</a>
            </div>
            <div class="card">
                <div class="table-wrapper">
                    <table>
                        <thead>
                            <tr>
                                <th>#ID</th>
                                <th>Tiêu đề</th>
                                <th>Cảnh báo LK</th>
                                <th>Phân công</th>
                                <th>Ưu tiên</th>
                                <th>Trạng thái</th>
                                <th>Tạo lúc</th>
                                <th>Thao tác</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:choose>
                                <c:when test="${not empty LIST_DATA}">
                                    <c:forEach var="c" items="${LIST_DATA}">
                                        <tr>
                                            <td class="font-mono">${c.caseId}</td>
                                            <td><strong>${c.alertTitle}</strong></td>
                                            <td class="text-muted">${empty c.eventId ? '–' : '#'.concat(c.eventId)}</td>
                                            <td>${empty c.assigneeName ? '<span class="text-muted">Chưa phân</span>' :
                                                c.assigneeName}</td>
                                            <td>
                                                <c:choose>
                                                    <c:when test="${c.priority eq 'CRITICAL'}"><span
                                                            class="badge badge-critical">⛔ CRITICAL</span></c:when>
                                                    <c:when test="${c.priority eq 'HIGH'}"><span
                                                            class="badge badge-danger">HIGH</span></c:when>
                                                    <c:when test="${c.priority eq 'MEDIUM'}"><span
                                                            class="badge badge-warning">MEDIUM</span></c:when>
                                                    <c:otherwise><span class="badge badge-success">LOW</span>
                                                    </c:otherwise>
                                                </c:choose>
                                            </td>
                                            <td>
                                                <c:choose>
                                                    <c:when test="${c.status eq 'OPEN'}"><span
                                                            class="badge badge-open">OPEN</span></c:when>
                                                    <c:when test="${c.status eq 'IN_PROGRESS'}"><span
                                                            class="badge badge-warning">In Progress</span></c:when>
                                                    <c:when test="${c.status eq 'CLOSED'}"><span
                                                            class="badge badge-resolved">Closed</span></c:when>
                                                    <c:otherwise><span class="badge badge-muted">${c.status}</span>
                                                    </c:otherwise>
                                                </c:choose>
                                            </td>
                                            <td>${c.createdAt}</td>
                                            <td>
                                                <div class="d-flex">
                                                    <a href="${pageContext.request.contextPath}/MainController?controller=CaseController&action=Detail&caseId=${c.caseId}"
                                                        class="btn btn-secondary btn-sm">👁</a>
                                                    <a href="${pageContext.request.contextPath}/MainController?controller=CaseController&action=Assign&caseId=${c.caseId}"
                                                        class="btn btn-secondary btn-sm">👤</a>
                                                    <c:if test="${c.status ne 'CLOSED'}">
                                                        <a href="${pageContext.request.contextPath}/MainController?controller=CaseController&action=Close&caseId=${c.caseId}"
                                                            class="btn btn-success btn-sm">✅</a>
                                                    </c:if>
                                                </div>
                                            </td>
                                        </tr>
                                    </c:forEach>
                                </c:when>
                                <c:otherwise>
                                    <tr>
                                        <td colspan="8">
                                            <div class="empty-state">
                                                <div class="empty-icon">📁</div>
                                                <p>Chưa có case nào</p>
                                            </div>
                                        </td>
                                    </tr>
                                </c:otherwise>
                            </c:choose>
                        </tbody>
                    </table>
                </div>
            </div>
        </div>
        <jsp:include page="/common/footer.jsp" />