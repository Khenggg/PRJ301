<%@page contentType="text/html" pageEncoding="UTF-8" %>
    <%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
    <%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
        <c:set var="isDetail" value="${not empty ITEM_DATA}" />
        <jsp:include page="/common/header.jsp">
            <jsp:param name="pageTitle" value="${isDetail ? 'Chi tiết phiếu xuất' : 'Tạo phiếu xuất'}" />
        </jsp:include>
        <div class="page-content">
            <div class="page-header">
                <h2><span class="icon">📤</span> ${isDetail ? 'Chi tiết phiếu xuất #'.concat(ITEM_DATA.orderCode) : 'Tạo
                    phiếu xuất'}</h2>
                <a href="${pageContext.request.contextPath}/OutboundController?action=List" class="btn btn-secondary">←
                    Danh sách</a>
            </div>
            <c:choose>
                <c:when test="${isDetail}">
                    <c:set var="o" value="${ITEM_DATA}" />
                    <c:if test="${not empty ERROR_MESSAGE}"><div class="alert alert-danger">${ERROR_MESSAGE}</div></c:if>
                    <div class="two-col">
                        <div class="card">
                            <div class="card-header"><span class="card-title">📋 Thông tin phiếu</span>
                                <c:if test="${o.status eq 'PENDING'}">
                                    <form action="${pageContext.request.contextPath}/OutboundController" method="post"
                                        style="display:inline" accept-charset="UTF-8">
                                        <input type="hidden" name="action" value="Approve"><input type="hidden"
                                            name="orderId" value="${o.orderId}">
                                        <button class="btn btn-success btn-sm"
                                            onclick="return confirm('Duyệt và trừ tồn kho?')">✅ Duyệt phiếu</button>
                                    </form>
                                    <form action="${pageContext.request.contextPath}/OutboundController" method="post"
                                        style="display:inline;margin-left:8px;" accept-charset="UTF-8"
                                        onsubmit="return confirm('Hủy phiếu xuất này?')">
                                        <input type="hidden" name="action" value="Cancel">
                                        <input type="hidden" name="orderId" value="${o.orderId}">
                                        <button type="submit" class="btn btn-danger btn-sm">❌ Hủy phiếu</button>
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
                                            <c:when test="${o.status eq 'CANCELLED'}"><span
                                                    class="badge badge-danger">Đã hủy</span></c:when>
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
                        <form action="${pageContext.request.contextPath}/OutboundController" method="post" accept-charset="UTF-8">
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
                            <h3 style="margin:16px 0 10px;font-size:14px;color:var(--text-secondary);">📦 Danh sách lô hàng xuất</h3>
                            <c:if test="${empty balancesWithStock}">
                                <p class="text-muted">Không có tồn kho để xuất. Cần nhập kho trước.</p>
                            </c:if>
                            <c:if test="${not empty balancesWithStock}">
                            <div class="table-wrapper">
                                <table class="line-table">
                                    <thead>
                                        <tr>
                                            <th>Lô thuốc</th>
                                            <th>Vị trí lấy</th>
                                            <th>Còn lại</th>
                                            <th>Số lượng</th>
                                            <th></th>
                                        </tr>
                                    </thead>
                                    <tbody id="lines-body">
                                        <tr class="line-row">
                                            <td><select class="form-control batch-select" name="batchId" required>
                                                    <option value="">-- Chọn lô --</option>
                                                    <c:set var="prevBatchId" value="0"/>
                                                    <c:forEach var="bal" items="${balancesWithStock}">
                                                        <c:if test="${bal.batchId != prevBatchId}">
                                                            <option value="${bal.batchId}">[${bal.batchNumber}] ${bal.drugName} (HH: <fmt:formatDate value="${bal.expiryDate}" pattern="dd/MM/yyyy"/>)</option>
                                                            <c:set var="prevBatchId" value="${bal.batchId}"/>
                                                        </c:if>
                                                    </c:forEach>
                                                </select></td>
                                            <td><select class="form-control location-select" name="locationId" required>
                                                    <option value="">-- Chọn vị trí --</option>
                                                </select></td>
                                            <td><span class="avail-qty">0</span></td>
                                            <td><input type="number" class="form-control qty-input" name="quantity" min="0" required placeholder="0" max="0"></td>
                                            <td><button type="button" class="btn btn-danger btn-sm" onclick="removeLine(this)">✕</button></td>
                                        </tr>
                                    </tbody>
                                </table>
                            </div>
                            <button type="button" class="btn btn-secondary add-line-btn" onclick="addLine()">➕ Thêm dòng</button>
                            </c:if>
                            <div class="form-actions" style="margin-top:16px;">
                                <a href="${pageContext.request.contextPath}/OutboundController?action=List" class="btn btn-secondary">Hủy</a>
                                <button type="submit" class="btn btn-primary">💾 Lưu phiếu xuất</button>
                            </div>
                        </form>
                    </div>
                    <script>
                    (function() {
                        var balancesData = [ <c:forEach var="b" items="${balancesWithStock}" varStatus="st">{
                            batchId: ${b.batchId}, locationId: ${b.locationId}, locationName: "<c:out value="${b.locationName}" escapeXml="true"/>", quantity: ${b.quantity},
                            batchNumber: "<c:out value="${b.batchNumber}" escapeXml="true"/>", drugName: "<c:out value="${b.drugName}" escapeXml="true"/>"
                        }<c:if test="${!st.last}">,</c:if></c:forEach> ];
                        function fillLocationSelect(row, batchId) {
                            var sel = row.querySelector('.location-select');
                            if (!sel) return;
                            sel.innerHTML = '<option value="">-- Chọn vị trí --</option>';
                            var opts = balancesData.filter(function(d) { return d.batchId == batchId; });
                            opts.forEach(function(d) {
                                var opt = document.createElement('option');
                                opt.value = d.locationId;
                                opt.setAttribute('data-quantity', d.quantity);
                                opt.textContent = d.locationName + ' (Còn: ' + d.quantity + ')';
                                sel.appendChild(opt);
                            });
                            if (opts.length === 1) {
                                sel.value = opts[0].locationId;
                                updateAvailAndMax(row);
                            } else {
                                row.querySelector('.avail-qty').textContent = '0';
                                var inp = row.querySelector('.qty-input');
                                inp.setAttribute('max', '0');
                                inp.value = '';
                            }
                        }
                        function updateAvailAndMax(row) {
                            var loc = row.querySelector('.location-select');
                            var opt = loc && loc.options[loc.selectedIndex];
                            var qty = opt && opt.getAttribute('data-quantity');
                            var n = qty ? parseInt(qty, 10) : 0;
                            row.querySelector('.avail-qty').textContent = n;
                            var inp = row.querySelector('.qty-input');
                            inp.setAttribute('max', String(n));
                            var val = parseInt(inp.value, 10) || 0;
                            if (val > n) inp.value = n;
                        }
                        function clampQtyInput(row) {
                            var inp = row.querySelector('.qty-input');
                            var max = parseInt(inp.getAttribute('max'), 10) || 0;
                            var val = parseInt(inp.value, 10) || 0;
                            if (val > max) inp.value = max;
                            if (val < 0) inp.value = 0;
                        }
                        function getSelectedBatchIds() {
                            var ids = {};
                            document.querySelectorAll('#lines-body .line-row').forEach(function(row) {
                                var sel = row.querySelector('.batch-select');
                                var v = sel && sel.value && sel.value.trim();
                                if (v) ids[v] = true;
                            });
                            return ids;
                        }
                        function syncDisabledBatchOptions() {
                            var selected = getSelectedBatchIds();
                            document.querySelectorAll('#lines-body .line-row').forEach(function(row) {
                                var batchSel = row.querySelector('.batch-select');
                                if (!batchSel) return;
                                var myVal = (batchSel.value || '').trim();
                                for (var i = 0; i < batchSel.options.length; i++) {
                                    var opt = batchSel.options[i];
                                    var v = (opt.value || '').trim();
                                    if (!v) { opt.disabled = false; continue; }
                                    opt.disabled = selected[v] && v !== myVal;
                                }
                            });
                        }
                        function bindRow(row) {
                            row.querySelector('.batch-select').addEventListener('change', function() {
                                var bid = this.value ? parseInt(this.value, 10) : 0;
                                fillLocationSelect(row, bid);
                                syncDisabledBatchOptions();
                            });
                            row.querySelector('.location-select').addEventListener('change', function() { updateAvailAndMax(row); });
                            row.querySelector('.qty-input').addEventListener('input', function() { clampQtyInput(row); });
                            row.querySelector('.qty-input').addEventListener('change', function() { clampQtyInput(row); });
                        }
                        document.querySelectorAll('#lines-body .line-row').forEach(bindRow);
                        syncDisabledBatchOptions();
                        function addLine() {
                            var tbody = document.getElementById('lines-body');
                            var first = tbody.querySelector('.line-row');
                            if (!first) return;
                            var batchOpts = first.querySelector('.batch-select').innerHTML;
                            var tr = document.createElement('tr');
                            tr.className = 'line-row';
                            tr.innerHTML = '<td><select class="form-control batch-select" name="batchId" required>' + batchOpts + '</select></td>' +
                                '<td><select class="form-control location-select" name="locationId" required"><option value="">-- Chọn vị trí --</option></select></td>' +
                                '<td><span class="avail-qty">0</span></td>' +
                                '<td><input type="number" class="form-control qty-input" name="quantity" min="0" required placeholder="0" max="0"></td>' +
                                '<td><button type="button" class="btn btn-danger btn-sm" onclick="removeLine(this)">✕</button></td>';
                            tbody.appendChild(tr);
                            bindRow(tr);
                            syncDisabledBatchOptions();
                        }
                        window.addLine = addLine;
                        window.removeLine = function(btn) {
                            var rows = document.querySelectorAll('#lines-body .line-row');
                            if (rows.length > 1) {
                                btn.closest('tr').remove();
                                syncDisabledBatchOptions();
                            }
                        };
                        document.querySelector('form').addEventListener('submit', function(e) {
                            var ok = true;
                            document.querySelectorAll('#lines-body .line-row').forEach(function(row) {
                                var inp = row.querySelector('.qty-input');
                                var max = parseInt(inp.getAttribute('max'), 10) || 0;
                                var val = parseInt(inp.value, 10) || 0;
                                if (val > max) { ok = false; inp.focus(); }
                            });
                            if (!ok) { e.preventDefault(); alert('Số lượng xuất vượt tồn tại một số dòng.'); }
                        });
                    })();
                    </script>
                </c:otherwise>
            </c:choose>
        </div>
        <jsp:include page="/common/footer.jsp" />