<%@page contentType="text/html" pageEncoding="UTF-8" %>
    <%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
    <%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
        <jsp:include page="/common/header.jsp">
            <jsp:param name="pageTitle" value="Danh sách cảnh báo" />
        </jsp:include>
        <div class="page-content">
            <div class="page-header">
                <h2><span class="icon">🚨</span> Danh sách cảnh báo</h2>
            </div>
            <div class="filter-tabs">
                <a href="${pageContext.request.contextPath}/AlertController?action=AlertList"
                    class="filter-tab ${empty param.status ? 'active':''}">Tất cả</a>
                <a href="${pageContext.request.contextPath}/AlertController?action=AlertList&status=OPEN"
                    class="filter-tab ${param.status eq 'OPEN' ? 'active':''}">🔴 OPEN</a>
                <a href="${pageContext.request.contextPath}/AlertController?action=AlertList&status=ACKNOWLEDGED"
                    class="filter-tab ${param.status eq 'ACKNOWLEDGED' ? 'active':''}">🟡 ACK</a>
                <a href="${pageContext.request.contextPath}/AlertController?action=AlertList&status=RESOLVED"
                    class="filter-tab ${param.status eq 'RESOLVED' ? 'active':''}">🟢 Resolved</a>
            </div>
            <div class="card">
                <div class="table-wrapper">
                    <table>
                        <thead>
                            <tr>
                                <th>#ID</th>
                                <th>Quy tắc</th>
                                <th>Thuốc</th>
                                <th>Số lô</th>
                                <th>Mức độ</th>
                                <th>Trạng thái</th>
                                <th>Phát hiện</th>
                                <th>Thao tác</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:choose>
                                <c:when test="${not empty LIST_DATA}">
                                    <c:forEach var="ev" items="${LIST_DATA}">
                                        <tr>
                                            <td class="font-mono">${ev.eventId}</td>
                                            <td>${ev.ruleName}</td>
                                            <td><strong>${ev.drugName}</strong></td>
                                            <td class="font-mono">${ev.batchNumber}</td>
                                            <td>
                                                <c:choose>
                                                    <c:when test="${ev.severity eq 'CRITICAL'}"><span
                                                            class="badge badge-critical">⛔ CRITICAL</span></c:when>
                                                    <c:when test="${ev.severity eq 'HIGH'}"><span
                                                            class="badge badge-danger">HIGH</span></c:when>
                                                    <c:when test="${ev.severity eq 'MEDIUM'}"><span
                                                            class="badge badge-warning">MEDIUM</span></c:when>
                                                    <c:otherwise><span class="badge badge-success">LOW</span>
                                                    </c:otherwise>
                                                </c:choose>
                                            </td>
                                            <td>
                                                <c:choose>
                                                    <c:when test="${ev.status eq 'OPEN'}"><span
                                                            class="badge badge-open">OPEN</span></c:when>
                                                    <c:when test="${ev.status eq 'ACKNOWLEDGED'}"><span
                                                            class="badge badge-warning">ACK</span></c:when>
                                                    <c:when test="${ev.status eq 'RESOLVED'}"><span
                                                            class="badge badge-resolved">Resolved</span></c:when>
                                                    <c:otherwise><span class="badge badge-muted">${ev.status}</span>
                                                    </c:otherwise>
                                                </c:choose>
                                            </td>
                                            <td><fmt:formatDate value="${ev.triggeredAt}" pattern="dd/MM/yyyy HH:mm"/></td>
                                            <td>
                                                <div class="d-flex">
                                                    <a href="${pageContext.request.contextPath}/AlertController?action=AlertDetail&eventId=${ev.eventId}"
                                                        class="btn btn-secondary btn-sm">👁</a>
                                                    <c:if test="${ev.status eq 'OPEN'}">
                                                        <form
                                                            action="${pageContext.request.contextPath}/AlertController"
                                                            method="post" style="display:inline" accept-charset="UTF-8">
                                                            <input type="hidden" name="action" value="Acknowledge"><input
                                                                type="hidden" name="eventId" value="${ev.eventId}">
                                                            <button type="submit" class="btn btn-warning btn-sm">✔ ACK</button>
                                                        </form>
                                                    </c:if>
                                                    <c:if test="${ev.status ne 'RESOLVED'}">
                                                        <form
                                                            action="${pageContext.request.contextPath}/AlertController"
                                                            method="post" style="display:inline" accept-charset="UTF-8">
                                                            <input type="hidden" name="action"
                                                                value="ResolveAlert"><input type="hidden" name="eventId"
                                                                value="${ev.eventId}">
                                                            <button type="submit" class="btn btn-success btn-sm">✅</button>
                                                        </form>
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
                                                <div class="empty-icon">✅</div>
                                                <p>Không có cảnh báo${not empty param.status ? ' với trạng thái
                                                    '.concat(param.status) : ''}</p>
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