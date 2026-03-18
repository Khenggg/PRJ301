<%@page contentType="text/html" pageEncoding="UTF-8" %>
    <%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
        <c:set var="isDetail" value="${not empty ITEM_DATA}" />
        <jsp:include page="/common/header.jsp">
            <jsp:param name="pageTitle" value="${isDetail ? 'Chi tiết phiếu nhập' : 'Tạo phiếu nhập'}" />
        </jsp:include>
        <div class="page-content">
            <div class="page-header">
                <h2><span class="icon">${isDetail ? '📋' : '📥'}</span> ${isDetail ? 'Chi tiết phiếu nhập
                    #'.concat(ITEM_DATA.orderCode) : 'Tạo phiếu nhập'}</h2>
                <a href="${pageContext.request.contextPath}/MainController?controller=InboundController&action=List" class="btn btn-secondary">←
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
                                        <input type="hidden" name="controller" value="InboundController">
                                        <input type="hidden" name="action" value="Approve"><input type="hidden"
                                            name="orderId" value="${o.orderId}">
                                        <select name="locationId" class="form-control" style="display:inline-block;width:220px;margin-right:8px;">
                                            <c:forEach var="loc" items="${locationList}">
                                                <option value="${loc.locationId}">${loc.locationName}</option>
                                            </c:forEach>
                                        </select>
                                        <button class="btn btn-success btn-sm"
                                            onclick="return confirm('Duyệt và cộng tồn kho?')">✅ Duyệt phiếu</button>
                                    </form>
                                </c:if>
                            </div>
                            <div class="detail-grid">
                                <div class="detail-item">
                                    <div class="detail-label">Mã phiếu</div>
                                    <div class="detail-value font-mono">${o.orderCode}</div>
                                </div>
                                <div class="detail-item">
                                    <div class="detail-label">Nhà cung cấp</div>
                                    <div class="detail-value">${o.supplierName}</div>
                                </div>
                                <div class="detail-item">
                                    <div class="detail-label">Tổng tiền</div>
                                    <div class="detail-value"><strong>${o.totalAmount}</strong></div>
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
                                <div class="detail-item">
                                    <div class="detail-label">Người tạo</div>
                                    <div class="detail-value">${o.createdByName}</div>
                                </div>
                                <div class="detail-item">
                                    <div class="detail-label">Ngày tạo</div>
                                    <div class="detail-value">${o.orderDate}</div>
                                </div>
                            </div>
                            <c:if test="${not empty o.notes}">
                                <div class="mt-16">
                                    <div class="detail-label">Ghi chú</div>
                                    <div class="detail-value mt-4">${o.notes}</div>
                                </div>
                            </c:if>
                        </div>
                        <div class="card">
                            <div class="card-header"><span class="card-title">📦 Chi tiết dòng hàng</span></div>
                            <table class="line-table">
                                <thead>
                                    <tr>
                                        <th>Số lô</th>
                                        <th>Thuốc</th>
                                        <th>Số lượng</th>
                                        <th>Đơn giá</th>
                                        <th>Thành tiền</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    <c:forEach var="l" items="${o.lines}">
                                        <tr>
                                            <td class="font-mono">${l.batchNumber}</td>
                                            <td>${l.drugName}</td>
                                            <td class="text-center">${l.quantity}</td>
                                            <td class="text-right">${l.unitPrice}</td>
                                            <td class="text-right"><strong>${l.totalPrice}</strong></td>
                                        </tr>
                                    </c:forEach>
                                </tbody>
                            </table>
                        </div>
                    </div>
                </c:when>
                <c:otherwise>
                    <!-- CREATE FORM -->
                    <div class="card">
                        <form action="${pageContext.request.contextPath}/MainController" method="post"
                            id="inbound-form">
                            <input type="hidden" name="controller" value="InboundController">
                            <input type="hidden" name="action" value="Create">
                            <div class="form-grid">
                                <div class="form-group"><label class="form-label">Mã phiếu *</label><input
                                        class="form-control" name="orderCode" required placeholder="IB-2025-001"></div>
                                <div class="form-group">
                                    <label class="form-label">Nhà cung cấp *</label>
                                    <select class="form-control" name="supplierId" required>
                                        <option value="">-- Chọn NCC --</option>
                                        <c:forEach var="s" items="${supplierList}">
                                            <option value="${s.supplierId}">[${s.supplierCode}] ${s.supplierName}
                                            </option>
                                        </c:forEach>
                                    </select>
                                </div>
                                <div class="form-group full"><label class="form-label">Ghi chú</label><textarea
                                        class="form-control" name="notes" rows="2"></textarea></div>
                            </div>
                            <h3 style="margin:16px 0 10px;font-size:14px;color:var(--text-secondary);">📦 Danh sách lô
                                hàng nhập</h3>
                            <div class="table-wrapper">
                                <table class="line-table" id="lines-table">
                                    <thead>
                                        <tr>
                                            <th>Lô thuốc</th>
                                            <th>Số lượng</th>
                                            <th>Đơn giá (VNĐ)</th>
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
                                            <td><input type="number" class="form-control" name="quantity" min="1"
                                                    required placeholder="0"></td>
                                            <td><input type="number" class="form-control" name="unitPrice" step="1000"
                                                    min="0" required placeholder="0"></td>
                                            <td><button type="button" class="btn btn-danger btn-sm"
                                                    onclick="removeLine(this)">✕</button></td>
                                        </tr>
                                    </tbody>
                                </table>
                            </div>
                            <button type="button" class="btn btn-secondary add-line-btn" onclick="addLine()">➕ Thêm
                                dòng</button>
                            <div class="form-actions" style="margin-top:16px;">
                                <a href="${pageContext.request.contextPath}/MainController?controller=InboundController&action=List"
                                    class="btn btn-secondary">Hủy</a>
                                <button type="submit" class="btn btn-primary">💾 Lưu phiếu nhập</button>
                            </div>
                        </form>
                    </div>
                    <script>
                        var batchOptions = `<option value="">-- Chọn lô --</option>${document.querySelector('#lines-body select').innerHTML}`;
                        function addLine() {
                            var row = `<tr class="line-row">
            <td><select class="form-control" name="batchId" required>${batchOptions}</select></td>
            <td><input type="number" class="form-control" name="quantity" min="1" required placeholder="0"></td>
            <td><input type="number" class="form-control" name="unitPrice" step="1000" min="0" required placeholder="0"></td>
            <td><button type="button" class="btn btn-danger btn-sm" onclick="removeLine(this)">✕</button></td>
          </tr>`;
                            document.getElementById('lines-body').insertAdjacentHTML('beforeend', row);
                        }
                        function removeLine(btn) { var rows = document.querySelectorAll('.line-row'); if (rows.length > 1) btn.closest('tr').remove(); }
                    </script>
                </c:otherwise>
            </c:choose>
        </div>
        <jsp:include page="/common/footer.jsp" />