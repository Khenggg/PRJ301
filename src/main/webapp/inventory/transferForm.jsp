<%@page contentType="text/html" pageEncoding="UTF-8" %>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<jsp:include page="/common/header.jsp">
    <jsp:param name="pageTitle" value="Điều chuyển kho" />
</jsp:include>

<div class="page-content">
    <div class="page-header">
        <h2><span class="icon">🔁</span> Điều chuyển tồn kho</h2>
        <a href="${pageContext.request.contextPath}/MainController?controller=InventoryController&action=Dashboard"
           class="btn btn-secondary">← Dashboard</a>
    </div>

    <div class="card" style="max-width:720px;">
        <form action="${pageContext.request.contextPath}/MainController" method="post">
            <input type="hidden" name="controller" value="InventoryController">
            <input type="hidden" name="action" value="Transfer">

            <div class="form-group">
                <label class="form-label">Nguồn (lô @ vị trí) *</label>
                <select class="form-control" name="sourceBalanceId" required>
                    <option value="">-- Chọn nguồn --</option>
                    <c:forEach var="b" items="${LIST_DATA}">
                        <option value="${b.balanceId}">
                            ${b.drugName} | Lô ${b.batchNumber} | ${b.locationName} | SL ${b.quantity}
                        </option>
                    </c:forEach>
                </select>
            </div>

            <div class="form-group" style="margin-top:12px;">
                <label class="form-label">Đích (vị trí) *</label>
                <select class="form-control" name="targetLocationId" required>
                    <option value="">-- Chọn vị trí đích --</option>
                    <c:forEach var="loc" items="${locationList}">
                        <option value="${loc.locationId}">${loc.locationName}</option>
                    </c:forEach>
                </select>
            </div>

            <div class="form-group" style="margin-top:12px;">
                <label class="form-label">Số lượng điều chuyển *</label>
                <input class="form-control" type="number" name="quantity" min="1" required />
            </div>

            <div class="form-group" style="margin-top:12px;">
                <label class="form-label">Lý do</label>
                <input class="form-control" type="text" name="reason" placeholder="Ví dụ: luân chuyển để tránh hết hạn..." />
            </div>

            <div class="form-actions" style="margin-top:16px;">
                <button type="submit" class="btn btn-primary">🔁 Thực hiện điều chuyển</button>
            </div>
        </form>
    </div>
</div>

<jsp:include page="/common/footer.jsp" />
