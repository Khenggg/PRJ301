<%@page contentType="text/html" pageEncoding="UTF-8" %>
    <%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
    <%@taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
        <c:set var="isDetail" value="${not empty ITEM_DATA}" />
        <jsp:include page="/common/header.jsp">
            <jsp:param name="pageTitle" value="${isDetail ? 'Chi tiết phiếu nhập' : 'Tạo phiếu nhập'}" />
        </jsp:include>
        <div class="page-content">
            <div class="page-header">
                <h2><span class="icon">${isDetail ? '📋' : '📥'}</span> ${isDetail ? 'Chi tiết phiếu nhập
                    #'.concat(ITEM_DATA.orderCode) : 'Tạo phiếu nhập'}</h2>
                <a href="${pageContext.request.contextPath}/InboundController?action=List" class="btn btn-secondary">←
                    Danh sách</a>
            </div>

            <c:choose>
                <c:when test="${isDetail}">
                    <c:set var="o" value="${ITEM_DATA}" />
                    <div class="two-col">
                        <div class="card">
                            <div class="card-header"><span class="card-title">📋 Thông tin phiếu</span>
                                <c:if test="${o.status eq 'PENDING'}">
                                    <form action="${pageContext.request.contextPath}/InboundController" method="post"
                                        style="display:inline" accept-charset="UTF-8">
                                        <input type="hidden" name="action" value="Approve"><input type="hidden"
                                            name="orderId" value="${o.orderId}">
                                        <button class="btn btn-success btn-sm"
                                            onclick="return confirm('Duyệt và cộng tồn kho?')">✅ Duyệt phiếu</button>
                                    </form>
                                    <form action="${pageContext.request.contextPath}/InboundController" method="post"
                                        style="display:inline" accept-charset="UTF-8"
                                        onsubmit="return confirm('Bãi bỏ phiếu nhập này?')">
                                        <input type="hidden" name="action" value="Cancel"><input type="hidden"
                                            name="orderId" value="${o.orderId}">
                                        <button type="submit" class="btn btn-secondary btn-sm">Bãi bỏ</button>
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
                                    <div class="detail-value">${o.supplierName}<c:if test="${o.supplierId == null && not empty o.draftSupplierCode}"> <span class="badge badge-warning">Draft</span></c:if></div>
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
                                            <td>${l.drugName}<c:if test="${l.batchId == null}"> <span class="badge badge-warning">Draft</span></c:if></td>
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
                    <!-- CREATE FORM: NCC có sẵn hoặc nhập mới (draft); mỗi dòng chọn lô có sẵn hoặc thêm thuốc+lô mới (draft) -->
                    <div class="card">
                        <form action="${pageContext.request.contextPath}/InboundController" method="post"
                            id="inbound-form" accept-charset="UTF-8">
                            <input type="hidden" name="action" value="Create">
                            <div class="form-grid">
                                <div class="form-group"><label class="form-label">Mã phiếu *</label><input
                                        class="form-control" name="orderCode" required placeholder="IB-2025-001"></div>
                                <div class="form-group">
                                    <label class="form-label">Nhà cung cấp *</label>
                                    <select class="form-control" name="supplierId" id="supplierSelect">
                                        <option value="">-- Chọn NCC --</option>
                                        <option value="__NEW__">➕ Thêm NCC mới</option>
                                        <c:forEach var="s" items="${supplierList}">
                                            <option value="${s.supplierId}">[${s.supplierCode}] ${s.supplierName}</option>
                                        </c:forEach>
                                    </select>
                                    <div id="draftSupplierFields" style="display:none; margin-top:8px; padding:10px; border:1px solid #ddd; border-radius:6px;">
                                        <input class="form-control" name="draftSupplierCode" placeholder="Mã NCC *" style="margin-bottom:6px;">
                                        <input class="form-control" name="draftSupplierName" placeholder="Tên NCC *" style="margin-bottom:6px;">
                                        <input class="form-control" name="draftContactPerson" placeholder="Người liên hệ" style="margin-bottom:6px;">
                                        <input class="form-control" name="draftPhone" placeholder="Điện thoại" style="margin-bottom:6px;">
                                        <input class="form-control" name="draftEmail" placeholder="Email" style="margin-bottom:6px;">
                                        <input class="form-control" name="draftAddress" placeholder="Địa chỉ" style="margin-bottom:6px;">
                                        <input class="form-control" name="draftTaxCode" placeholder="Mã số thuế" style="margin-bottom:6px;">
                                        <input type="number" step="0.01" class="form-control" name="draftContractPrice" placeholder="Giá HĐ">
                                    </div>
                                </div>
                                <div class="form-group full"><label class="form-label">Ghi chú</label><textarea
                                        class="form-control" name="notes" rows="2"></textarea></div>
                            </div>
                            <h3 style="margin:16px 0 10px;font-size:14px;color:var(--text-secondary);">📦 Danh sách dòng hàng nhập</h3>
                            <div class="table-wrapper">
                                <table class="line-table" id="lines-table">
                                    <thead>
                                        <tr>
                                            <th>Loại dòng / Lô hoặc Thuốc mới</th>
                                            <th>Số lượng</th>
                                            <th>Đơn giá (VNĐ)</th>
                                            <th></th>
                                        </tr>
                                    </thead>
                                    <tbody id="lines-body">
                                        <tr class="line-row">
                                            <td class="line-mode-cell">
                                                <select class="form-control line-type-select" style="margin-bottom:6px;">
                                                    <option value="existing">Chọn lô có sẵn</option>
                                                    <option value="existingDrugNewBatch">Thuốc có sẵn, thêm lô mới</option>
                                                    <option value="draft">Thêm thuốc + lô mới</option>
                                                </select>
                                                <div class="batch-select-wrap"><select class="form-control" name="batchId"><option value="">-- Chọn lô --</option><c:forEach var="b" items="${batchList}"><option value="${b.batchId}">[${b.batchNumber}] ${b.drugName}</option></c:forEach></select></div>
                                                <div class="existing-drug-new-batch-wrap" style="display:none;">
                                                    <select class="form-control existing-drug-select" data-field="draftDrugCode" style="margin-bottom:4px;"><option value="">-- Chọn thuốc --</option><c:forEach var="d" items="${drugList}"><option value="${d.drugCode}" data-name="${fn:escapeXml(d.drugName)}">${d.drugCode} - ${fn:escapeXml(d.drugName)}</option></c:forEach></select>
                                                    <input type="hidden" class="existing-drug-name-input" data-field="draftDrugName" value="">
                                                    <input class="form-control" data-field="draftBatchNumber" placeholder="Số lô *" style="margin-bottom:4px;">
                                                    <input type="date" class="form-control" data-field="draftManufactureDate" placeholder="Ngày SX" style="margin-bottom:4px;">
                                                    <input type="date" class="form-control" data-field="draftExpiryDate" placeholder="Ngày hết hạn *" style="margin-bottom:4px;">
                                                </div>
                                                <div class="draft-line-wrap" style="display:none;">
                                                    <input class="form-control" name="draftDrugCode" placeholder="Mã thuốc *" style="margin-bottom:4px;">
                                                    <input class="form-control" name="draftDrugName" placeholder="Tên thuốc *" style="margin-bottom:4px;">
                                                    <input class="form-control" name="draftActiveIngredient" placeholder="Hoạt chất" style="margin-bottom:4px;">
                                                    <select class="form-control" name="draftDosageForm" style="margin-bottom:4px;"><option value="">Dạng bào chế</option><option value="Tablet">Viên nén</option><option value="Capsule">Viên nang</option><option value="Injection">Tiêm</option><option value="Syrup">Siro</option></select>
                                                    <input class="form-control" name="draftStrength" placeholder="Hàm lượng" style="margin-bottom:4px;">
                                                    <select class="form-control" name="draftUnit" style="margin-bottom:4px;"><option value="Hộp">Hộp</option><option value="Chai">Chai</option><option value="Lọ">Lọ</option><option value="Viên">Viên</option></select>
                                                    <input type="number" class="form-control" name="draftMinStock" placeholder="Tồn tối thiểu" min="0" value="0" style="margin-bottom:4px;">
                                                    <input class="form-control" name="draftBatchNumber" placeholder="Số lô *" style="margin-bottom:4px;">
                                                    <input type="date" class="form-control" name="draftManufactureDate" placeholder="Ngày SX" style="margin-bottom:4px;">
                                                    <input type="date" class="form-control" name="draftExpiryDate" placeholder="Ngày hết hạn *" style="margin-bottom:4px;">
                                                    <input class="form-control" name="draftDescription" placeholder="Mô tả" style="margin-bottom:4px;">
                                                </div>
                                            </td>
                                            <td><input type="number" class="form-control" name="quantity" min="1" required placeholder="0"></td>
                                            <td><input type="number" class="form-control" name="unitPrice" step="1000" min="0" required placeholder="0"></td>
                                            <td><button type="button" class="btn btn-danger btn-sm" onclick="removeLine(this)">✕</button></td>
                                        </tr>
                                    </tbody>
                                </table>
                            </div>
                            <button type="button" class="btn btn-secondary add-line-btn" onclick="addLine()">➕ Thêm dòng</button>
                            <div class="form-actions" style="margin-top:16px;">
                                <a href="${pageContext.request.contextPath}/InboundController?action=List" class="btn btn-secondary">Hủy</a>
                                <button type="submit" class="btn btn-primary">💾 Lưu phiếu nhập</button>
                            </div>
                        </form>
                    </div>
                    <script>
                        (function() {
                            var supplierSelect = document.getElementById('supplierSelect');
                            var draftSupplierFields = document.getElementById('draftSupplierFields');
                            if (supplierSelect && draftSupplierFields) {
                                supplierSelect.addEventListener('change', function() {
                                    draftSupplierFields.style.display = (this.value === '__NEW__') ? 'block' : 'none';
                                    if (this.value !== '__NEW__') draftSupplierFields.querySelectorAll('input').forEach(function(i){ i.removeAttribute('required'); });
                                    else { draftSupplierFields.querySelector('input[name="draftSupplierCode"]').setAttribute('required','required');
                                           draftSupplierFields.querySelector('input[name="draftSupplierName"]').setAttribute('required','required'); }
                                });
                            }
                            function toggleLineMode(row) {
                                var sel = row.querySelector('.line-type-select');
                                var batchWrap = row.querySelector('.batch-select-wrap');
                                var existingDrugWrap = row.querySelector('.existing-drug-new-batch-wrap');
                                var draftWrap = row.querySelector('.draft-line-wrap');
                                var batchSelect = row.querySelector('.batch-select-wrap select');
                                var mode = sel ? sel.value : 'existing';
                                if (batchWrap) batchWrap.style.display = (mode === 'existing') ? 'block' : 'none';
                                if (existingDrugWrap) existingDrugWrap.style.display = (mode === 'existingDrugNewBatch') ? 'block' : 'none';
                                if (draftWrap) draftWrap.style.display = (mode === 'draft') ? 'block' : 'none';
                                var cell = row.querySelector('.line-mode-cell');
                                var hid = row.querySelector('input[name="batchId"][type="hidden"]');
                                if (mode === 'existing') {
                                    if (batchSelect) { batchSelect.setAttribute('name','batchId'); }
                                    if (hid) hid.remove();
                                    stripDraftNames(row, true);
                                    stripDraftNames(row, false);
                                    addDraftPlaceholders(cell);
                                } else {
                                    removeDraftPlaceholders(cell);
                                    if (batchSelect) { batchSelect.removeAttribute('name'); }
                                    if (!hid) { var h = document.createElement('input'); h.type='hidden'; h.name='batchId'; h.value='__DRAFT__'; cell.appendChild(h); }
                                    removeDraftPlaceholders(cell);
                                    if (mode === 'existingDrugNewBatch') {
                                        setDraftNamesForExistingDrugBlock(row, true);
                                        stripDraftNames(row, false);
                                        existingDrugWrap.querySelectorAll('[data-field="draftDrugCode"], [data-field="draftBatchNumber"], [data-field="draftExpiryDate"]').forEach(function(e){ e.setAttribute('required','required'); });
                                    } else {
                                        setDraftNamesForExistingDrugBlock(row, false);
                                        draftWrap.querySelectorAll('[name="draftExpiryDate"]').forEach(function(e){ e.setAttribute('required','required'); });
                                    }
                                }
                                if (mode !== 'existingDrugNewBatch' && existingDrugWrap) existingDrugWrap.querySelectorAll('[required]').forEach(function(e){ e.removeAttribute('required'); });
                                if (mode !== 'draft' && draftWrap) draftWrap.querySelectorAll('[name="draftExpiryDate"]').forEach(function(e){ e.removeAttribute('required'); });
                            }
                            function setDraftNamesForExistingDrugBlock(row, on) {
                                var wrap = row.querySelector('.existing-drug-new-batch-wrap');
                                if (!wrap) return;
                                wrap.querySelectorAll('[data-field]').forEach(function(e){
                                    if (on) e.setAttribute('name', e.getAttribute('data-field'));
                                    else e.removeAttribute('name');
                                });
                            }
                            function stripDraftNames(row, stripDraftWrap) {
                                var draftWrap = row.querySelector('.draft-line-wrap');
                                var existingWrap = row.querySelector('.existing-drug-new-batch-wrap');
                                if (stripDraftWrap && draftWrap) draftWrap.querySelectorAll('input, select').forEach(function(e){ if (e.name) e.removeAttribute('name'); });
                                if (!stripDraftWrap && existingWrap) existingWrap.querySelectorAll('[data-field]').forEach(function(e){ e.removeAttribute('name'); });
                            }
                            function addDraftPlaceholders(cell) {
                                if (!cell) return;
                                removeDraftPlaceholders(cell);
                                var names = ['draftDrugCode','draftDrugName','draftBatchNumber','draftExpiryDate','draftManufactureDate'];
                                names.forEach(function(n){ var h = document.createElement('input'); h.type='hidden'; h.name=n; h.value=''; h.className='line-draft-placeholder'; cell.appendChild(h); });
                            }
                            function removeDraftPlaceholders(cell) {
                                if (!cell) return;
                                cell.querySelectorAll('.line-draft-placeholder').forEach(function(e){ e.remove(); });
                            }
                            function bindDrugSelectSync(row) {
                                var wrap = row.querySelector('.existing-drug-new-batch-wrap');
                                if (!wrap) return;
                                var drugSel = wrap.querySelector('.existing-drug-select');
                                var nameInp = wrap.querySelector('.existing-drug-name-input');
                                if (drugSel && nameInp) {
                                    drugSel.addEventListener('change', function() {
                                        var opt = this.options[this.selectedIndex];
                                        nameInp.value = opt && opt.getAttribute('data-name') ? opt.getAttribute('data-name') : '';
                                    });
                                }
                            }
                            document.querySelectorAll('#lines-body .line-row').forEach(function(row) {
                                var sel = row.querySelector('.line-type-select');
                                if (sel) sel.addEventListener('change', function() { toggleLineMode(row); });
                                bindDrugSelectSync(row);
                                if (sel && sel.value === 'existing') addDraftPlaceholders(row.querySelector('.line-mode-cell'));
                            });
                            function addLine() {
                                var tbody = document.getElementById('lines-body');
                                var firstRow = tbody.querySelector('.line-row');
                                if (!firstRow) return;
                                var batchSel = firstRow.querySelector('.batch-select-wrap select');
                                var batchOpts = (batchSel && batchSel.innerHTML) ? batchSel.innerHTML : '<option value="">-- Chọn lô --</option>';
                                var drugSel = firstRow.querySelector('.existing-drug-new-batch-wrap .existing-drug-select');
                                var drugOpts = (drugSel && drugSel.innerHTML) ? drugSel.innerHTML : '<option value="">-- Chọn thuốc --</option>';
                                var newRow = document.createElement('tr');
                                newRow.className = 'line-row';
                                newRow.innerHTML = '<td class="line-mode-cell">' +
                                    '<select class="form-control line-type-select" style="margin-bottom:6px;"><option value="existing">Chọn lô có sẵn</option><option value="existingDrugNewBatch">Thuốc có sẵn, thêm lô mới</option><option value="draft">Thêm thuốc + lô mới</option></select>' +
                                    '<div class="batch-select-wrap"><select class="form-control" name="batchId">' + batchOpts + '</select></div>' +
                                    '<div class="existing-drug-new-batch-wrap" style="display:none;">' +
                                    '<select class="form-control existing-drug-select" data-field="draftDrugCode" style="margin-bottom:4px;">' + drugOpts + '</select>' +
                                    '<input type="hidden" class="existing-drug-name-input" data-field="draftDrugName" value="">' +
                                    '<input class="form-control" data-field="draftBatchNumber" placeholder="Số lô *" style="margin-bottom:4px;">' +
                                    '<input type="date" class="form-control" data-field="draftManufactureDate" placeholder="Ngày SX" style="margin-bottom:4px;">' +
                                    '<input type="date" class="form-control" data-field="draftExpiryDate" placeholder="Ngày hết hạn *" style="margin-bottom:4px;">' +
                                    '</div>' +
                                    '<div class="draft-line-wrap" style="display:none;">' +
                                    '<input class="form-control" name="draftDrugCode" placeholder="Mã thuốc *" style="margin-bottom:4px;">' +
                                    '<input class="form-control" name="draftDrugName" placeholder="Tên thuốc *" style="margin-bottom:4px;">' +
                                    '<input class="form-control" name="draftActiveIngredient" placeholder="Hoạt chất" style="margin-bottom:4px;">' +
                                    '<select class="form-control" name="draftDosageForm" style="margin-bottom:4px;"><option value="">Dạng bào chế</option><option value="Tablet">Viên nén</option><option value="Capsule">Viên nang</option><option value="Injection">Tiêm</option><option value="Syrup">Siro</option></select>' +
                                    '<input class="form-control" name="draftStrength" placeholder="Hàm lượng" style="margin-bottom:4px;">' +
                                    '<select class="form-control" name="draftUnit" style="margin-bottom:4px;"><option value="Hộp">Hộp</option><option value="Chai">Chai</option><option value="Lọ">Lọ</option><option value="Viên">Viên</option></select>' +
                                    '<input type="number" class="form-control" name="draftMinStock" placeholder="Tồn tối thiểu" min="0" value="0" style="margin-bottom:4px;">' +
                                    '<input class="form-control" name="draftBatchNumber" placeholder="Số lô *" style="margin-bottom:4px;">' +
                                    '<input type="date" class="form-control" name="draftManufactureDate" placeholder="Ngày SX" style="margin-bottom:4px;">' +
                                    '<input type="date" class="form-control" name="draftExpiryDate" placeholder="Ngày hết hạn *" style="margin-bottom:4px;">' +
                                    '<input class="form-control" name="draftDescription" placeholder="Mô tả" style="margin-bottom:4px;">' +
                                    '</div></td>' +
                                    '<td><input type="number" class="form-control" name="quantity" min="1" required placeholder="0"></td>' +
                                    '<td><input type="number" class="form-control" name="unitPrice" step="1000" min="0" required placeholder="0"></td>' +
                                    '<td><button type="button" class="btn btn-danger btn-sm" onclick="removeLine(this)">✕</button></td>';
                                tbody.appendChild(newRow);
                                var sel = newRow.querySelector('.line-type-select');
                                if (sel) sel.addEventListener('change', function() { toggleLineMode(newRow); });
                                bindDrugSelectSync(newRow);
                                addDraftPlaceholders(newRow.querySelector('.line-mode-cell'));
                            }
                            window.addLine = addLine;
                            window.removeLine = function(btn) { var rows = document.querySelectorAll('.line-row'); if (rows.length > 1) btn.closest('tr').remove(); };
                        })();
                    </script>
                </c:otherwise>
            </c:choose>
        </div>
        <jsp:include page="/common/footer.jsp" />