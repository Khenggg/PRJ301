<%@page contentType="text/html" pageEncoding="UTF-8" %>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<jsp:include page="/common/header.jsp">
    <jsp:param name="pageTitle" value="Kênh thông báo" />
</jsp:include>
<div class="page-content">
    <div class="page-header">
        <h2><span class="icon">📬</span> Kênh thông báo (Email, Telegram, SMS)</h2>
        <a href="${pageContext.request.contextPath}/MainController?controller=NotificationChannelController&action=Create" class="btn btn-primary">➕ Thêm kênh</a>
    </div>
    <c:if test="${not empty param.SUCCESS_MESSAGE}">
        <div class="alert-box success">✅ ${param.SUCCESS_MESSAGE}</div>
    </c:if>
    <div class="card">
        <div class="table-wrapper">
            <table>
                <thead>
                    <tr>
                        <th>#</th>
                        <th>Người dùng</th>
                        <th>Loại</th>
                        <th>Địa chỉ</th>
                        <th>Trạng thái</th>
                        <th></th>
                    </tr>
                </thead>
                <tbody>
                    <c:choose>
                        <c:when test="${not empty LIST_DATA}">
                            <c:forEach var="c" items="${LIST_DATA}">
                                <tr>
                                    <td>${c.channelId}</td>
                                    <td>${c.userName}</td>
                                    <td><span class="badge badge-info">${c.channelType}</span></td>
                                    <td class="font-mono">${c.channelAddress}</td>
                                    <td>${c.active ? 'Bật' : 'Tắt'}</td>
                                    <td>
                                        <a href="${pageContext.request.contextPath}/MainController?controller=NotificationChannelController&action=Update&channelId=${c.channelId}" class="btn btn-secondary btn-sm">Sửa</a>
                                        <form action="${pageContext.request.contextPath}/MainController" method="post" style="display:inline;" onsubmit="return confirm('Xóa kênh này?');">
                                            <input type="hidden" name="controller" value="NotificationChannelController">
                                            <input type="hidden" name="action" value="Delete">
                                            <input type="hidden" name="channelId" value="${c.channelId}">
                                            <button type="submit" class="btn btn-danger btn-sm">Xóa</button>
                                        </form>
                                    </td>
                                </tr>
                            </c:forEach>
                        </c:when>
                        <c:otherwise>
                            <tr><td colspan="6"><div class="empty-state"><p>Chưa có kênh thông báo</p></div></td></tr>
                        </c:otherwise>
                    </c:choose>
                </tbody>
            </table>
        </div>
    </div>
</div>
<jsp:include page="/common/footer.jsp" />
