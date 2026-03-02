<%@page contentType="text/html" pageEncoding="UTF-8" %>
    <%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
        <jsp:include page="/common/header.jsp">
            <jsp:param name="pageTitle" value="Chi tiết cảnh báo" />
        </jsp:include>
        <div class="page-content">
            <c:set var="ev" value="${ITEM_DATA}" />
            <div class="page-header">
                <h2><span class="icon">🚨</span> Cảnh báo #${ev.eventId}</h2>
                <div class="d-flex">
                    <a href="${pageContext.request.contextPath}/AlertController?action=AlertList"
                        class="btn btn-secondary">← Danh sách</a>
                    <a href="${pageContext.request.contextPath}/AlertController?action=AlertExplain&eventId=${ev.eventId}"
                        class="btn btn-secondary">🤖 AI Giải thích</a>
                    <c:if test="${ev.status eq 'OPEN'}">
                        <form action="${pageContext.request.contextPath}/AlertController" method="post"
                            style="display:inline" accept-charset="UTF-8">
                            <input type="hidden" name="action" value="AckAlert"><input type="hidden" name="eventId"
                                value="${ev.eventId}">
                            <button class="btn btn-warning">✔ Xác nhận</button>
                        </form>
                    </c:if>
                    <c:if test="${ev.status ne 'RESOLVED'}">
                        <form action="${pageContext.request.contextPath}/AlertController" method="post"
                            style="display:inline" accept-charset="UTF-8">
                            <input type="hidden" name="action" value="ResolveAlert"><input type="hidden" name="eventId"
                                value="${ev.eventId}">
                            <button class="btn btn-success">✅ Giải quyết</button>
                        </form>
                    </c:if>
                </div>
            </div>
            <div class="two-col">
                <div class="card">
                    <div class="card-header"><span class="card-title">📋 Thông tin cảnh báo</span></div>
                    <div class="detail-grid">
                        <div class="detail-item">
                            <div class="detail-label">Quy tắc</div>
                            <div class="detail-value">${ev.ruleName}</div>
                        </div>
                        <div class="detail-item">
                            <div class="detail-label">Loại</div>
                            <div class="detail-value">${ev.ruleType}</div>
                        </div>
                        <div class="detail-item">
                            <div class="detail-label">Thuốc</div>
                            <div class="detail-value"><strong>${ev.drugName}</strong></div>
                        </div>
                        <div class="detail-item">
                            <div class="detail-label">Số lô</div>
                            <div class="detail-value font-mono">${ev.batchNumber}</div>
                        </div>
                        <div class="detail-item">
                            <div class="detail-label">Giá trị hiện tại</div>
                            <div class="detail-value text-danger font-bold">${ev.actualValue}</div>
                        </div>
                        <div class="detail-item">
                            <div class="detail-label">Ngưỡng</div>
                            <div class="detail-value">${ev.thresholdValue}</div>
                        </div>
                        <div class="detail-item">
                            <div class="detail-label">Mức độ</div>
                            <div class="detail-value">
                                <c:choose>
                                    <c:when test="${ev.severity eq 'CRITICAL'}"><span class="badge badge-critical">⛔
                                            CRITICAL</span></c:when>
                                    <c:when test="${ev.severity eq 'HIGH'}"><span class="badge badge-danger">HIGH</span>
                                    </c:when>
                                    <c:when test="${ev.severity eq 'MEDIUM'}"><span
                                            class="badge badge-warning">MEDIUM</span></c:when>
                                    <c:otherwise><span class="badge badge-success">LOW</span></c:otherwise>
                                </c:choose>
                            </div>
                        </div>
                        <div class="detail-item">
                            <div class="detail-label">Trạng thái</div>
                            <div class="detail-value">
                                <c:choose>
                                    <c:when test="${ev.status eq 'OPEN'}"><span class="badge badge-open">OPEN</span>
                                    </c:when>
                                    <c:when test="${ev.status eq 'ACKNOWLEDGED'}"><span
                                            class="badge badge-warning">ACKNOWLEDGED</span></c:when>
                                    <c:when test="${ev.status eq 'RESOLVED'}"><span
                                            class="badge badge-resolved">RESOLVED</span></c:when>
                                </c:choose>
                            </div>
                        </div>
                        <div class="detail-item">
                            <div class="detail-label">Phát hiện lúc</div>
                            <div class="detail-value">${ev.detectedAt}</div>
                        </div>
                        <div class="detail-item">
                            <div class="detail-label">Xử lý lúc</div>
                            <div class="detail-value">${ev.resolvedAt}</div>
                        </div>
                    </div>
                </div>
                <div class="card">
                    <div class="card-header"><span class="card-title">🔗 Liên kết nhanh</span></div>
                    <div class="d-flex flex-wrap" style="gap:8px;flex-wrap:wrap;">
                        <a href="${pageContext.request.contextPath}/CaseController?action=Create&eventId=${ev.eventId}"
                            class="btn btn-primary">📁 Tạo Case</a>
                        <a href="${pageContext.request.contextPath}/DrugController?action=Detail&drugId=${ev.drugId}"
                            class="btn btn-secondary">💊 Xem thuốc</a>
                        <a href="${pageContext.request.contextPath}/InboundController?action=Create"
                            class="btn btn-secondary">📥 Tạo phiếu nhập</a>
                    </div>
                </div>
            </div>
        </div>
        <jsp:include page="/common/footer.jsp" />