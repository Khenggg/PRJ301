<%@page contentType="text/html" pageEncoding="UTF-8" %>
    <%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
        <c:set var="isDetail" value="${not empty ITEM_DATA}" />
        <jsp:include page="/common/header.jsp">
            <jsp:param name="pageTitle" value="${isDetail ? 'Chi tiết phiếu xuất' : 'Tạo phiếu xuất'}" />
        </jsp:include>
        <div class="page-content">
            <div class="page-header">
                <h2><span class="icon">📤</span> ${isDetail ? 'Chi tiết phiếu xuất #'.concat(ITEM_DATA.orderCode) : 'Tạo
                    phiếu xuất'}</h2>
                <a href="${pageContext.request.contextPath}/MainController?controller=OutboundController&action=List" class="btn btn-secondary">←
                    Danh sách</a>
            </div>
            <c:choose>
                <c:when test="${isDetail}">
                    <c:set var="o" value="${ITEM_DATA}" />
                    <div class="two-col">
                        <div class="card">
                            <div class="card-header"><span class="card-title">📋 Thông tin phiếu</span>
                                <c:if test="${o.status eq 'PENDING'}">
                                    <form action="${pageContext.request.contextPath}/MainController" method="post"
                                        style="display:inline">
                                        <input type="hidden" name="controller" value="OutboundController">
                                        <input type="hidden" name="action" value="Approve"><input type="hidden"
                                            name="orderId" value="${o.orderId}">
                                        <button class="btn btn-success btn-sm"
                                            onclick="return confirm('Duyệt và trừ tồn kho?')">✅ Duyệt phiếu</button>
                                    </form>
                                </c:if>
                            </div>
                            <div class="detail-grid">
                                <div class="detail-item">
                                    <div class="detail-label">Mã phiếu</div>
                                    <div class="detail-value font-mono">${o.orderCode}</div>
                                </div>
                                <div class="detail-item">
                                    <div class="detail-label">Mục đích</div>
                                    <div class="detail-value">${o.purpose}</div>
                                </div>
                                <div class="detail-item">
                                    <div class="detail-label">Bộ phận nhận</div>
                                    <div class="detail-value">${o.destinationDept}</div>
                                </div>
                                <div class="detail-item">
                                    <div class="detail-label">Trạng thái</div>
                                    <div class="detail-value">
                                        <c:choose>
                                            <c:when test="${o.status eq 'PENDING'}"><span
                                                    class="badge badge-warning">Chờ duyệt</span></c:when>
                                            <c:when test="${o.status eq 'APPROVED'}"><span
                                                    class="badge badge-success">Đã duyệt</span></c:when>
                                            <c:otherwise><span class="badge badge-muted">${o.status}</span>
                                            </c:otherwise>
                                        </c:choose>
                                    </div>
                                </div>
                            </div>
                        </div>
                        <div class="card">
                            <div class="card-header"><span class="card-title">📦 Chi tiết dòng hàng</span></div>
                            <table class="line-table">
                                <thead>
                                    <tr>
                                        <th>Số lô</th>
                                        <th>Thuốc</th>
                                        <th>Vị trí</th>
                                        <th>Số lượng</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    <c:forEach var="l" items="${o.lines}">
                                        <tr>
                                            <td class="font-mono">${l.batchNumber}</td>
                                            <td>${l.drugName}</td>
                                            <td>${l.locationName}</td>
                                            <td class="text-center">${l.quantity}</td>
                                        </tr>
                                    </c:forEach>
                                </tbody>
                            </table>
                        </div>
                    </div>
                </c:when>
                <c:otherwise>
                    <div class="card">
                        <form action="${pageContext.request.contextPath}/MainController" method="post">
                            <input type="hidden" name="controller" value="OutboundController">
                            <input type="hidden" name="action" value="Create">
                            <div class="form-grid">
                                <div class="form-group"><label class="form-label">Mã phiếu *</label><input
                                        class="form-control" name="orderCode" required placeholder="OB-2025-001"></div>
                                <div class="form-group"><label class="form-label">Mục đích xuất *</label><input
                                        class="form-control" name="purpose" required
                                        placeholder="Sử dụng nội bộ / Bán ra..."></div>
                                <div class="form-group"><label class="form-label">Bộ phận nhận</label><input
                                        class="form-control" name="destinationDept"
                                        placeholder="Khoa Nội, Khoa Ngoại..."></div>
                                <div class="form-group full"><label class="form-label">Ghi chú</label><textarea
                                        class="form-control" name="notes" rows="2"></textarea></div>
                            </div>
                            <h3 style="margin:16px 0 10px;font-size:14px;color:var(--text-secondary);">📦 Danh sách lô
                                hàng xuất</h3>
                            <div class="table-wrapper">
                                <table class="line-table">
                                    <thead>
                                        <tr>
                                            <th>Lô thuốc</th>
                                            <th>Vị trí lấy</th>
                                            <th>Số lượng</th>
                                            <th></th>
                                        </tr>
                                    </thead>
                                    <tbody id="lines-body">
                                        <tr class="line-row">
                                            <td><select class="form-control" name="batchId" required>
                                                    <option value="">-- Chọn lô --</option>
                                                    <c:forEach var="b" items="${batchList}">
                                                        <option value="${b.batchId}">[${b.batchNumber}] ${b.drugName}
                                                        </option>
                                                    </c:forEach>
                                                </select></td>
                                            <td><select class="form-control" name="locationId" required>
                                                    <option value="">-- Chọn vị trí --</option>
                                                    <c:forEach var="l" items="${locationList}">
                                                        <option value="${l.locationId}">${l.locationName}</option>
                                                    </c:forEach>
                                                </select></td>
                                            <td><input type="number" class="form-control" name="quantity" min="1"
                                                    required placeholder="0"></td>
                                            <td><button type="button" class="btn btn-danger btn-sm"
                                                    onclick="this.closest('tr').remove();">✕</button></td>
                                        </tr>
                                    </tbody>
                                </table>
                            </div>
                            <button type="button" class="btn btn-secondary add-line-btn" onclick="addLine()">➕ Thêm
                                dòng</button>
                            <div class="form-actions" style="margin-top:16px;">
                                <a href="${pageContext.request.contextPath}/MainController?controller=OutboundController&action=List"
                                    class="btn btn-secondary">Hủy</a>
                                <button type="submit" class="btn btn-primary">💾 Lưu phiếu xuất</button>
                            </div>
                        </form>
                    </div>
                    <script>
                        var firstRow = document.querySelector('#lines-body .line-row');
                        function addLine() { var clone = firstRow.cloneNode(true); clone.querySelectorAll('select,input').forEach(function (el) { el.value = '' }); document.getElementById('lines-body').appendChild(clone); }
                    </script>
                </c:otherwise>
            </c:choose>
        </div>
        <jsp:include page="/common/footer.jsp" />