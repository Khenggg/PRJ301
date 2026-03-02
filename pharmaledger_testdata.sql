-- =====================================================
-- PharmaLedger – Test Data Script
-- Run AFTER pharmaledger_schema.sql. Schema + this file together
-- define one "new" database; no separate migration scripts.
-- Data is for dev/test only.
-- =====================================================
USE PharmaLedger;
GO

-- =====================================================
-- PASSWORD NOTE:
-- SHA-256 của các mật khẩu mặc định (dùng với PasswordUtils.hash()):
--   admin123    → 240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9
--   pharma123   → 1c7d7f2a7668a1de0ea8f04a0ce6ff072e14781b052c51ee506a41b05d28b5cb
--   auditor123  → 5b92db4dfb561dc69c949f34d36f5db0f8b30811be3a2949d85c5001279e9b1a
-- NẾU BẠN CHƯA ENABLE PasswordUtils (chạy plain-text), đổi xuống dưới thành plain text tương ứng.
-- =====================================================

-- =====================================================
-- 1. USERS (cập nhật password đã hash)
-- =====================================================
-- Xoá seed cũ (nếu có) rồi insert lại với hash đúng
IF NOT EXISTS (SELECT 1 FROM Users WHERE username = 'admin')
    INSERT INTO Users (username, password, fullname, email, phone, roleId)
    VALUES ('admin', '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9',
            N'Quản trị hệ thống', 'admin@pharmaledger.com', '0901000001', 'AD');

IF NOT EXISTS (SELECT 1 FROM Users WHERE username = 'pharmacist')
    INSERT INTO Users (username, password, fullname, email, phone, roleId)
    VALUES ('pharmacist', '1c7d7f2a7668a1de0ea8f04a0ce6ff072e14781b052c51ee506a41b05d28b5cb',
            N'Dược sĩ Nguyễn Thị Mai', 'mai@pharmaledger.com', '0901000002', 'PH');

IF NOT EXISTS (SELECT 1 FROM Users WHERE username = 'auditor')
    INSERT INTO Users (username, password, fullname, email, phone, roleId)
    VALUES ('auditor', '5b92db4dfb561dc69c949f34d36f5db0f8b30811be3a2949d85c5001279e9b1a',
            N'Kiểm toán Trần Văn Đức', 'duc@pharmaledger.com', '0901000003', 'AU');

-- Pharmacist thứ 2
IF NOT EXISTS (SELECT 1 FROM Users WHERE username = 'pharmacist2')
    INSERT INTO Users (username, password, fullname, email, phone, roleId)
    VALUES ('pharmacist2', '1c7d7f2a7668a1de0ea8f04a0ce6ff072e14781b052c51ee506a41b05d28b5cb',
            N'Dược sĩ Lê Hoàng Nam', 'nam@pharmaledger.com', '0901000004', 'PH');

-- =====================================================
-- 2. SUPPLIERS
-- =====================================================
INSERT INTO Suppliers (supplierCode, supplierName, contactPerson, phone, email, address, taxCode, contractPrice)
VALUES
('SUP001', N'Công ty CP Dược phẩm ABC',    N'Nguyễn Văn A', '0281001001', 'abc@dược.vn',  N'123 Nguyễn Trãi, Q1, TP.HCM', '0301234001', 980000),
('SUP002', N'Công ty TNHH Dược phẩm XYZ',  N'Trần Thị B',   '0281002002', 'xyz@dược.vn',  N'456 Lý Thường Kiệt, Q10, TP.HCM', '0301234002', 975000),
('SUP003', N'Công ty Dược Việt Nam (Davi)', N'Phạm Văn C',   '0281003003', 'davi@dược.vn', N'789 CMT8, Q3, TP.HCM', '0301234003', 960000);

-- =====================================================
-- 3. INVENTORY LOCATIONS (thêm nếu chưa có)
-- =====================================================
IF NOT EXISTS (SELECT 1 FROM InventoryLocations WHERE locationCode = 'WH-MAIN')
    INSERT INTO InventoryLocations (locationCode, locationName, locationType)
    VALUES ('WH-MAIN', N'Kho chính', 'Warehouse');

IF NOT EXISTS (SELECT 1 FROM InventoryLocations WHERE locationCode = 'WH-COLD')
    INSERT INTO InventoryLocations (locationCode, locationName, locationType)
    VALUES ('WH-COLD', N'Kho lạnh', 'Warehouse');

IF NOT EXISTS (SELECT 1 FROM InventoryLocations WHERE locationCode = 'CAB-01')
    INSERT INTO InventoryLocations (locationCode, locationName, locationType)
    VALUES ('CAB-01', N'Tủ thuốc 01', 'Cabinet');

IF NOT EXISTS (SELECT 1 FROM InventoryLocations WHERE locationCode = 'CAB-02')
    INSERT INTO InventoryLocations (locationCode, locationName, locationType)
    VALUES ('CAB-02', N'Tủ thuốc 02', 'Cabinet');

-- =====================================================
-- 4. DRUGS (10 loại thuốc phổ biến)
-- =====================================================
INSERT INTO Drugs (drugCode, drugName, activeIngredient, dosageForm, strength, unit, minStock, description)
VALUES
('D001', N'Paracetamol 500mg',        N'Paracetamol',     'Tablet',    '500mg',     N'Hộp', 50,  N'Hạ sốt, giảm đau'),
('D002', N'Amoxicillin 500mg',        N'Amoxicillin',     'Capsule',   '500mg',     N'Hộp', 30,  N'Kháng sinh phổ rộng'),
('D003', N'Vitamin C 1000mg',         N'Ascorbic Acid',   'Tablet',    '1000mg',    N'Hộp', 40,  N'Bổ sung vitamin C'),
('D004', N'Ibuprofen 400mg',          N'Ibuprofen',       'Tablet',    '400mg',     N'Hộp', 30,  N'Chống viêm, giảm đau'),
('D005', N'Metformin 500mg',          N'Metformin HCl',   'Tablet',    '500mg',     N'Hộp', 60,  N'Điều trị tiểu đường type 2'),
('D006', N'Atorvastatin 20mg',        N'Atorvastatin',    'Tablet',    '20mg',      N'Hộp', 20,  N'Hạ mỡ máu'),
('D007', N'Omeprazole 20mg',          N'Omeprazole',      'Capsule',   '20mg',      N'Hộp', 25,  N'Điều trị viêm loét dạ dày'),
('D008', N'Cetirizine 10mg',          N'Cetirizine HCl',  'Tablet',    '10mg',      N'Hộp', 20,  N'Chống dị ứng'),
('D009', N'Azithromycin 250mg',       N'Azithromycin',    'Tablet',    '250mg',     N'Hộp', 15,  N'Kháng sinh, viêm phổi, viêm họng'),
('D010', N'Dextrose 5% 500ml',        N'Glucose',         'Injection', '5% 500ml',  N'Chai', 20, N'Dịch truyền glucose');

-- =====================================================
-- 5. BATCHES
-- =====================================================
-- Lấy drugId động
DECLARE @D001 INT = (SELECT drugId FROM Drugs WHERE drugCode='D001');
DECLARE @D002 INT = (SELECT drugId FROM Drugs WHERE drugCode='D002');
DECLARE @D003 INT = (SELECT drugId FROM Drugs WHERE drugCode='D003');
DECLARE @D004 INT = (SELECT drugId FROM Drugs WHERE drugCode='D004');
DECLARE @D005 INT = (SELECT drugId FROM Drugs WHERE drugCode='D005');
DECLARE @D006 INT = (SELECT drugId FROM Drugs WHERE drugCode='D006');
DECLARE @D007 INT = (SELECT drugId FROM Drugs WHERE drugCode='D007');
DECLARE @D008 INT = (SELECT drugId FROM Drugs WHERE drugCode='D008');
DECLARE @D009 INT = (SELECT drugId FROM Drugs WHERE drugCode='D009');
DECLARE @D010 INT = (SELECT drugId FROM Drugs WHERE drugCode='D010');

INSERT INTO Batches (drugId, batchNumber, manufactureDate, expiryDate, initialQuantity, currentQuantity, unitPrice)
VALUES
-- Paracetamol: 2 lô – 1 sắp hết hạn (7 ngày), 1 còn hạn
(@D001, 'PCM-2024-01', '2024-01-01', DATEADD(DAY,  7, GETDATE()), 200, 12, 15000),
(@D001, 'PCM-2025-01', '2025-01-01', DATEADD(DAY,365, GETDATE()), 300, 280, 16000),
-- Amoxicillin: 1 lô còn hạn, 1 lô đã HẾT hạn
(@D002, 'AMX-2023-01', '2023-06-01', DATEADD(DAY, -5, GETDATE()), 100,  8, 35000),  -- đã hết hạn
(@D002, 'AMX-2025-01', '2025-03-01', DATEADD(DAY,400, GETDATE()), 150, 95, 38000),
-- Vitamin C: tồn kho thấp hơn minStock (40)
(@D003, 'VTC-2025-01', '2025-01-15', DATEADD(DAY,500, GETDATE()), 200, 22, 25000),
-- Ibuprofen: bình thường
(@D004, 'IBU-2025-01', '2025-02-01', DATEADD(DAY,600, GETDATE()), 200, 85, 20000),
-- Metformin: tồn thấp (dưới minStock=60)
(@D005, 'MET-2025-01', '2025-01-01', DATEADD(DAY,700, GETDATE()), 300, 45, 12000),
-- Atorvastatin: bình thường
(@D006, 'ATO-2025-01', '2025-02-15', DATEADD(DAY,550, GETDATE()), 100, 65, 45000),
-- Omeprazole: sắp hết hạn 30 ngày
(@D007, 'OMP-2024-02', '2024-08-01', DATEADD(DAY, 25, GETDATE()), 150, 40, 28000),
-- Cetirizine: bình thường
(@D008, 'CET-2025-01', '2025-01-20', DATEADD(DAY,480, GETDATE()), 120, 75, 18000),
-- Azithromycin: tồn thấp (dưới minStock=15)
(@D009, 'AZI-2025-01', '2025-03-01', DATEADD(DAY,350, GETDATE()), 80,  9, 75000),
-- Dextrose: bình thường
(@D010, 'DEX-2025-01', '2025-02-01', DATEADD(DAY,280, GETDATE()), 60,  35, 22000);

-- =====================================================
-- 6. INVENTORY BALANCES
-- =====================================================
DECLARE @WH_MAIN INT = (SELECT locationId FROM InventoryLocations WHERE locationCode='WH-MAIN');
DECLARE @WH_COLD INT = (SELECT locationId FROM InventoryLocations WHERE locationCode='WH-COLD');
DECLARE @CAB01   INT = (SELECT locationId FROM InventoryLocations WHERE locationCode='CAB-01');

INSERT INTO InventoryBalances (batchId, locationId, quantity)
SELECT b.batchId, @WH_MAIN, b.currentQuantity
FROM Batches b
WHERE b.currentQuantity > 0;

-- Dextrose để kho lạnh
UPDATE ib SET ib.locationId = @WH_COLD
FROM InventoryBalances ib
JOIN Batches b ON ib.batchId = b.batchId
JOIN Drugs d ON b.drugId = d.drugId
WHERE d.drugCode = 'D010';

-- =====================================================
-- 7. INBOUND ORDERS + LINES
-- =====================================================
DECLARE @AdminId      INT = (SELECT userId FROM Users WHERE username='admin');
DECLARE @PharmId      INT = (SELECT userId FROM Users WHERE username='pharmacist');

-- Phiếu nhập 1: APPROVED
INSERT INTO InboundOrders (orderCode, supplierId, status, totalAmount, notes, createdBy, approvedBy, receivedDate)
SELECT 'INB-2025-001',
       (SELECT supplierId FROM Suppliers WHERE supplierCode='SUP001'),
       'APPROVED', 5850000, N'Nhập bổ sung định kỳ tháng 1/2025',
       @PharmId, @AdminId, DATEADD(DAY, -20, GETDATE());

DECLARE @Ord1 INT = SCOPE_IDENTITY();

-- Dòng phiếu nhập 1
INSERT INTO InboundLines (orderId, batchId, quantity, unitPrice, totalPrice)
SELECT @Ord1, b.batchId, 100, 16000, 1600000
FROM Batches b WHERE b.batchNumber='PCM-2025-01';
INSERT INTO InboundLines (orderId, batchId, quantity, unitPrice, totalPrice)
SELECT @Ord1, b.batchId, 50, 38000, 1900000
FROM Batches b WHERE b.batchNumber='AMX-2025-01';
INSERT INTO InboundLines (orderId, batchId, quantity, unitPrice, totalPrice)
SELECT @Ord1, b.batchId, 50, 45000, 2250000
FROM Batches b WHERE b.batchNumber='ATO-2025-01';

-- Phiếu nhập 2: PENDING
INSERT INTO InboundOrders (orderCode, supplierId, status, totalAmount, notes, createdBy)
SELECT 'INB-2025-002',
       (SELECT supplierId FROM Suppliers WHERE supplierCode='SUP002'),
       'PENDING', 3600000, N'Nhập bổ sung Vitamin C và Metformin',
       @PharmId;

DECLARE @Ord2 INT = SCOPE_IDENTITY();
INSERT INTO InboundLines (orderId, batchId, quantity, unitPrice, totalPrice)
SELECT @Ord2, b.batchId, 100, 25000, 2500000
FROM Batches b WHERE b.batchNumber='VTC-2025-01';
INSERT INTO InboundLines (orderId, batchId, quantity, unitPrice, totalPrice)
SELECT @Ord2, b.batchId, 100, 12000, 1200000
FROM Batches b WHERE b.batchNumber='MET-2025-01';

-- Phiếu nhập 3: CANCELLED
INSERT INTO InboundOrders (orderCode, supplierId, status, totalAmount, notes, createdBy)
SELECT 'INB-2025-003',
       (SELECT supplierId FROM Suppliers WHERE supplierCode='SUP003'),
       'CANCELLED', 0, N'Huỷ do nhà cung cấp hết hàng', @PharmId;

-- Phiếu nhập 4: APPROVED + receivedDate
DECLARE @Ord4 INT;
INSERT INTO InboundOrders (orderCode, supplierId, status, totalAmount, notes, createdBy, approvedBy, receivedDate)
SELECT 'INB-2025-004', (SELECT supplierId FROM Suppliers WHERE supplierCode='SUP001'), 'APPROVED', 1200000,
       N'Nhập khẩn Vitamin C', @PharmId, @AdminId, DATEADD(DAY,-5,GETDATE());
SET @Ord4 = SCOPE_IDENTITY();
INSERT INTO InboundLines (orderId, batchId, quantity, unitPrice, totalPrice)
SELECT @Ord4, b.batchId, 48, 25000, 1200000 FROM Batches b WHERE b.batchNumber='VTC-2025-01';

-- Phiếu nhập 5: APPROVED + receivedDate
DECLARE @Ord5 INT;
INSERT INTO InboundOrders (orderCode, supplierId, status, totalAmount, notes, createdBy, approvedBy, receivedDate)
SELECT 'INB-2025-005', (SELECT supplierId FROM Suppliers WHERE supplierCode='SUP002'), 'APPROVED', 800000,
       N'Nhập bổ sung Cetirizine', @PharmId, @AdminId, DATEADD(DAY,-3,GETDATE());
SET @Ord5 = SCOPE_IDENTITY();
INSERT INTO InboundLines (orderId, batchId, quantity, unitPrice, totalPrice)
SELECT @Ord5, b.batchId, 32, 25000, 800000 FROM Batches b WHERE b.batchNumber='CET-2025-01';

-- Phiếu nhập 6: PENDING với NCC draft và dòng draft (test duyệt phiếu tạo Supplier/Drug/Batch từ draft)
INSERT INTO InboundOrders (orderCode, supplierId, status, totalAmount, notes, createdBy, draftSupplierCode, draftSupplierName, draftContactPerson, draftPhone)
VALUES ('INB-2025-006', NULL, 'PENDING', 500000, N'Phiếu mẫu draft – duyệt để tạo NCC + Thuốc + Lô', @PharmId,
        'SUP-DRAFT', N'NCC draft (chưa duyệt)', N'Liên hệ draft', '0280000000');
DECLARE @Ord6 INT = SCOPE_IDENTITY();
INSERT INTO InboundLines (orderId, batchId, quantity, unitPrice, totalPrice, draftDrugCode, draftDrugName, draftBatchNumber, draftExpiryDate, draftUnit)
VALUES (@Ord6, NULL, 100, 5000, 500000, 'D-DRAFT', N'Thuốc draft test', 'LOT-DRAFT-001', DATEADD(DAY, 365, CAST(GETDATE() AS DATE)), N'Hộp');

-- =====================================================
-- 8. OUTBOUND ORDERS + LINES
-- =====================================================
-- Phiếu xuất 1: APPROVED – xuất Paracetamol cho khoa nội
INSERT INTO OutboundOrders (orderCode, purpose, destinationDept, status, notes, createdBy, approvedBy)
VALUES ('OUT-2025-001', 'Dispensing', N'Khoa Nội', 'APPROVED',
        N'Xuất thuốc cho bệnh nhân nội trú tuần 3/2025', @PharmId, @AdminId);
DECLARE @Out1 INT = SCOPE_IDENTITY();
INSERT INTO OutboundLines (orderId, batchId, locationId, quantity)
SELECT @Out1, b.batchId, @WH_MAIN, 50
FROM Batches b WHERE b.batchNumber='PCM-2025-01';

-- Phiếu xuất 2: PENDING – xuất Ibuprofen
INSERT INTO OutboundOrders (orderCode, purpose, destinationDept, status, notes, createdBy)
VALUES ('OUT-2025-002', 'Dispensing', N'Khoa Ngoại', 'PENDING',
        N'Yêu cầu xuất thuốc khoa Ngoại', @PharmId);
DECLARE @Out2 INT = SCOPE_IDENTITY();
INSERT INTO OutboundLines (orderId, batchId, locationId, quantity)
SELECT @Out2, b.batchId, @WH_MAIN, 30
FROM Batches b WHERE b.batchNumber='IBU-2025-01';

-- =====================================================
-- 9. STOCK LEDGER
-- =====================================================
DECLARE @PharmId2 INT = (SELECT userId FROM Users WHERE username='pharmacist');

-- Ghi lại lịch sử nhập hàng (phiếu 1)
INSERT INTO StockLedger (drugId, batchId, locationId, transactionType, quantity, balanceBefore, balanceAfter, referenceType, referenceId, reason, userId)
SELECT @D001, b.batchId, @WH_MAIN, 'INBOUND', 100, 180, 280, 'InboundOrder', @Ord1, N'Nhập định kỳ', @AdminId
FROM Batches b WHERE b.batchNumber='PCM-2025-01';
INSERT INTO StockLedger (drugId, batchId, locationId, transactionType, quantity, balanceBefore, balanceAfter, referenceType, referenceId, reason, userId)
SELECT @D002, b.batchId, @WH_MAIN, 'INBOUND', 50, 45, 95, 'InboundOrder', @Ord1, N'Nhập định kỳ', @AdminId
FROM Batches b WHERE b.batchNumber='AMX-2025-01';

-- Ghi lại lịch sử xuất hàng (phiếu 1)
INSERT INTO StockLedger (drugId, batchId, locationId, transactionType, quantity, balanceBefore, balanceAfter, referenceType, referenceId, reason, userId)
SELECT @D001, b.batchId, @WH_MAIN, 'OUTBOUND', -50, 280, 230, 'OutboundOrder', @Out1, N'Xuất khoa Nội', @AdminId
FROM Batches b WHERE b.batchNumber='PCM-2025-01';

-- Ghi nhận hủy thuốc hết hạn (AMX batch cũ) – transactionDate trong quá khứ để báo cáo Expiry Waste
INSERT INTO StockLedger (drugId, batchId, locationId, transactionType, quantity, balanceBefore, balanceAfter, referenceType, reason, userId, transactionDate)
SELECT @D002, b.batchId, @WH_MAIN, 'EXPIRED', -8, 8, 0, NULL, N'Hủy lô hết hạn 2023', @AdminId, DATEADD(DAY,-3,GETDATE())
FROM Batches b WHERE b.batchNumber='AMX-2023-01';

-- Ghi xuất ngẫu nhiên 30 ngày gần đây (để báo cáo stockout có dữ liệu)
INSERT INTO StockLedger (drugId, batchId, locationId, transactionType, quantity, balanceBefore, balanceAfter, referenceType, reason, userId, transactionDate)
SELECT @D003, b.batchId, @WH_MAIN, 'OUTBOUND', -15, 37, 22, NULL, N'Xuất lẻ', @PharmId2, DATEADD(DAY,-10,GETDATE())
FROM Batches b WHERE b.batchNumber='VTC-2025-01';
INSERT INTO StockLedger (drugId, batchId, locationId, transactionType, quantity, balanceBefore, balanceAfter, referenceType, reason, userId, transactionDate)
SELECT @D005, b.batchId, @WH_MAIN, 'OUTBOUND', -20, 65, 45, NULL, N'Xuất bệnh nhân tiểu đường', @PharmId2, DATEADD(DAY,-5,GETDATE())
FROM Batches b WHERE b.batchNumber='MET-2025-01';
INSERT INTO StockLedger (drugId, batchId, locationId, transactionType, quantity, balanceBefore, balanceAfter, referenceType, reason, userId, transactionDate)
SELECT @D009, b.batchId, @WH_MAIN, 'OUTBOUND', -12, 21, 9, NULL, N'Xuất khoa Hô hấp', @PharmId2, DATEADD(DAY,-3,GETDATE())
FROM Batches b WHERE b.batchNumber='AZI-2025-01';

-- =====================================================
-- 10. ALERT RULES (thêm nếu chưa có)
-- =====================================================
IF NOT EXISTS (SELECT 1 FROM AlertRules WHERE ruleType='LOW_STOCK')
    INSERT INTO AlertRules (ruleName, ruleType, threshold, thresholdUnit, severity)
    VALUES (N'Cảnh báo hết hàng', 'LOW_STOCK', 10, 'QUANTITY', 'HIGH');

IF NOT EXISTS (SELECT 1 FROM AlertRules WHERE ruleType='NEAR_EXPIRY' AND threshold=30)
    INSERT INTO AlertRules (ruleName, ruleType, threshold, thresholdUnit, severity)
    VALUES (N'Cảnh báo cận hạn 30 ngày', 'NEAR_EXPIRY', 30, 'DAYS', 'MEDIUM');

IF NOT EXISTS (SELECT 1 FROM AlertRules WHERE ruleType='NEAR_EXPIRY' AND threshold=7)
    INSERT INTO AlertRules (ruleName, ruleType, threshold, thresholdUnit, severity)
    VALUES (N'Cảnh báo cận hạn 7 ngày', 'NEAR_EXPIRY', 7, 'DAYS', 'CRITICAL');

-- =====================================================
-- 11. ALERT EVENTS
-- =====================================================
DECLARE @RuleLowStock    INT = (SELECT TOP 1 ruleId FROM AlertRules WHERE ruleType='LOW_STOCK');
DECLARE @RuleNearExpiry7 INT = (SELECT TOP 1 ruleId FROM AlertRules WHERE ruleType='NEAR_EXPIRY' AND threshold=7);
DECLARE @RuleNearExpiry30 INT = (SELECT TOP 1 ruleId FROM AlertRules WHERE ruleType='NEAR_EXPIRY' AND threshold=30);

-- LOW_STOCK: Vitamin C (tồn 22 < minStock 40) – OPEN (gắn batch để không null)
INSERT INTO AlertEvents (ruleId, drugId, batchId, alertType, severity, title, description, status, triggeredAt)
SELECT @RuleLowStock, @D003, b.batchId, 'LOW_STOCK', 'HIGH',
       N'[CẢNH BÁO] Vitamin C 1000mg sắp hết hàng',
       N'Tồn kho hiện tại = 22 hộp, thấp hơn mức tối thiểu (40 hộp). Cần nhập bổ sung.',
       'OPEN', DATEADD(DAY,-2,GETDATE())
FROM Batches b WHERE b.batchNumber='VTC-2025-01';

-- LOW_STOCK: Metformin (tồn 45 < minStock 60) – ACKNOWLEDGED
INSERT INTO AlertEvents (ruleId, drugId, batchId, alertType, severity, title, description, status, triggeredAt, acknowledgedAt, acknowledgedBy)
SELECT @RuleLowStock, @D005, b.batchId, 'LOW_STOCK', 'HIGH',
       N'[CẢNH BÁO] Metformin 500mg sắp hết hàng',
       N'Tồn kho hiện tại = 45 hộp, thấp hơn mức tối thiểu (60 hộp).',
       'ACKNOWLEDGED', DATEADD(DAY,-5,GETDATE()), DATEADD(DAY,-4,GETDATE()),
       (SELECT userId FROM Users WHERE username='pharmacist')
FROM Batches b WHERE b.batchNumber='MET-2025-01';

-- LOW_STOCK: Azithromycin (tồn 9 < minStock 15) – OPEN (nghiêm trọng)
INSERT INTO AlertEvents (ruleId, drugId, batchId, alertType, severity, title, description, status, triggeredAt)
SELECT @RuleLowStock, @D009, b.batchId, 'LOW_STOCK', 'HIGH',
       N'[CẢNH BÁO] Azithromycin 250mg gần hết hàng',
       N'Tồn kho hiện tại = 9 hộp, thấp hơn mức tối thiểu (15 hộp).',
       'OPEN', DATEADD(DAY,-1,GETDATE())
FROM Batches b WHERE b.batchNumber='AZI-2025-01';

-- NEAR_EXPIRY 7 ngày: Paracetamol lô cũ – OPEN
INSERT INTO AlertEvents (ruleId, drugId, batchId, alertType, severity, title, description, status, triggeredAt)
SELECT @RuleNearExpiry7, @D001, b.batchId, 'NEAR_EXPIRY', 'CRITICAL',
       N'[KHẨN] Paracetamol lô PCM-2024-01 sắp hết hạn trong 7 ngày',
       N'Lô PCM-2024-01 số lượng còn 12 hộp, hết hạn trong 7 ngày. Cần xử lý ngay.',
       'OPEN', GETDATE()
FROM Batches b WHERE b.batchNumber='PCM-2024-01';

-- NEAR_EXPIRY 30 ngày: Omeprazole – RESOLVED
INSERT INTO AlertEvents (ruleId, drugId, batchId, alertType, severity, title, description, status, triggeredAt, resolvedAt)
SELECT @RuleNearExpiry30, @D007, b.batchId, 'NEAR_EXPIRY', 'MEDIUM',
       N'[CẢNH BÁO] Omeprazole lô OMP-2024-02 sắp hết hạn trong 30 ngày',
       N'Lô OMP-2024-02 sắp hết hạn. Đã chuyển cấp phát ưu tiên.',
       'RESOLVED', DATEADD(DAY,-10,GETDATE()), DATEADD(DAY,-8,GETDATE())
FROM Batches b WHERE b.batchNumber='OMP-2024-02';

-- NEAR_EXPIRY 30 ngày: Ibuprofen – OPEN (chưa có case, để test tạo case từ dropdown)
INSERT INTO AlertEvents (ruleId, drugId, batchId, alertType, severity, title, description, status, triggeredAt)
SELECT @RuleNearExpiry30, @D004, b.batchId, 'NEAR_EXPIRY', 'MEDIUM',
       N'[CẢNH BÁO] Ibuprofen lô IBU-2025-01 cận hạn trong 30 ngày',
       N'Lô IBU-2025-01 sắp hết hạn. Cần kiểm tra và ưu tiên cấp phát.',
       'OPEN', DATEADD(DAY,-1,GETDATE())
FROM Batches b WHERE b.batchNumber='IBU-2025-01';

-- =====================================================
-- 12. CASE TICKETS
-- =====================================================
DECLARE @Ev1  INT = (SELECT TOP 1 eventId FROM AlertEvents WHERE title LIKE N'%Vitamin C%');
DECLARE @Ev2  INT = (SELECT TOP 1 eventId FROM AlertEvents WHERE title LIKE N'%Metformin%');
DECLARE @Ev3  INT = (SELECT TOP 1 eventId FROM AlertEvents WHERE title LIKE N'%Omeprazole%');

-- Case 1: OPEN – Vitamin C
INSERT INTO CaseTickets (eventId, caseCode, assigneeId, status, priority)
VALUES (@Ev1, 'CASE-2025-001',
        (SELECT userId FROM Users WHERE username='pharmacist'),
        'OPEN', 'HIGH');

-- Case 2: IN_PROGRESS – Metformin
INSERT INTO CaseTickets (eventId, caseCode, assigneeId, status, priority)
VALUES (@Ev2, 'CASE-2025-002',
        (SELECT userId FROM Users WHERE username='pharmacist'),
        'IN_PROGRESS', 'HIGH');

-- Case 3: CLOSED – Omeprazole (createdAt/updatedAt trước closedAt để timeline hợp lý)
INSERT INTO CaseTickets (eventId, caseCode, assigneeId, status, priority, resolution, evidence, closedAt, closedBy)
VALUES (@Ev3, 'CASE-2025-003',
        (SELECT userId FROM Users WHERE username='pharmacist'),
        'CLOSED', 'MEDIUM',
        N'Đã điều phối cấp phát ưu tiên lô OMP-2024-02 trước khi hết hạn.',
        N'Biên bản cấp phát ưu tiên lô OMP-2024-02; đã bàn giao khoa Dược.',
        DATEADD(DAY,-2,GETDATE()),
        (SELECT userId FROM Users WHERE username='admin'));

-- Sửa timeline Case 3: createdAt/updatedAt phải trước closedAt
UPDATE CaseTickets SET createdAt = DATEADD(DAY,-10,GETDATE()), updatedAt = DATEADD(DAY,-3,GETDATE())
WHERE caseCode = 'CASE-2025-003';

-- Case 1, 2: thêm evidence (ghi chú) khi tạo case để test hiển thị
UPDATE CaseTickets SET evidence = N'Ghi chú ban đầu: theo dõi tồn Vitamin C, ưu tiên nhập hàng.'
WHERE caseCode = 'CASE-2025-001';
UPDATE CaseTickets SET evidence = N'Đã phân công Dược sĩ Mai xử lý đơn bổ sung Metformin.'
WHERE caseCode = 'CASE-2025-002';

-- =====================================================
-- 13. FORECAST SERIES + FORECAST POINTS
-- =====================================================
-- ForecastSeries cho Paracetamol
INSERT INTO ForecastSeries (drugId, forecastType, modelName, horizonDays)
VALUES (@D001, 'WEEKLY', 'TFT', 14);
DECLARE @Series1 INT = SCOPE_IDENTITY();

-- ForecastPoints: dự báo 14 ngày tới
DECLARE @i INT = 0;
WHILE @i < 14
BEGIN
    INSERT INTO ForecastPoints (seriesId, forecastDate, predictedQuantity, lowerBound, upperBound, confidence)
    VALUES (@Series1,
            DATEADD(DAY, @i+1, CAST(GETDATE() AS DATE)),
            -- Lượng dao động 8-15/ngày
            8 + (@i % 7),
            6 + (@i % 5),
            12 + (@i % 5),
            0.85);
    SET @i = @i + 1;
END;

-- ForecastSeries cho Metformin
INSERT INTO ForecastSeries (drugId, forecastType, modelName, horizonDays)
VALUES (@D005, 'WEEKLY', 'Prophet', 14);
DECLARE @Series2 INT = SCOPE_IDENTITY();

SET @i = 0;
WHILE @i < 14
BEGIN
    INSERT INTO ForecastPoints (seriesId, forecastDate, predictedQuantity, lowerBound, upperBound, confidence)
    VALUES (@Series2,
            DATEADD(DAY, @i+1, CAST(GETDATE() AS DATE)),
            5 + (@i % 4),
            3 + (@i % 3),
            8 + (@i % 4),
            0.82);
    SET @i = @i + 1;
END;

-- Lịch sử dự báo trong quá khứ (để báo cáo forecast quality có dữ liệu)
INSERT INTO ForecastSeries (drugId, forecastType, modelName, horizonDays)
VALUES (@D001, 'WEEKLY', 'TFT', 7);
DECLARE @Series3 INT = SCOPE_IDENTITY();

SET @i = 1;
WHILE @i <= 7
BEGIN
    INSERT INTO ForecastPoints (seriesId, forecastDate, predictedQuantity, lowerBound, upperBound, confidence)
    VALUES (@Series3,
            DATEADD(DAY, -@i, CAST(GETDATE() AS DATE)),
            9 + (@i % 6),
            6,
            14,
            0.87);
    SET @i = @i + 1;
END;

-- =====================================================
-- 14. NOTIFICATION CHANNELS + NOTIFICATIONS (test tính năng thông báo)
-- =====================================================
IF NOT EXISTS (SELECT 1 FROM NotificationChannels WHERE userId = @AdminId AND channelType = 'EMAIL')
    INSERT INTO NotificationChannels (userId, channelType, channelAddress)
    VALUES (@AdminId, 'EMAIL', 'admin@pharmaledger.com');
IF NOT EXISTS (SELECT 1 FROM NotificationChannels WHERE userId = @PharmId AND channelType = 'EMAIL')
    INSERT INTO NotificationChannels (userId, channelType, channelAddress)
    VALUES (@PharmId, 'EMAIL', 'mai@pharmaledger.com');

DECLARE @ChAdmin INT = (SELECT TOP 1 channelId FROM NotificationChannels WHERE userId = @AdminId AND channelType = 'EMAIL');
DECLARE @EvOpen INT = (SELECT TOP 1 eventId FROM AlertEvents WHERE status = 'OPEN' ORDER BY eventId);
IF @ChAdmin IS NOT NULL AND @EvOpen IS NOT NULL AND NOT EXISTS (SELECT 1 FROM Notifications WHERE eventId = @EvOpen AND channelId = @ChAdmin)
    INSERT INTO Notifications (eventId, channelId, message, status, sentAt)
    SELECT @EvOpen, @ChAdmin, N'Cảnh báo cần xử lý (kiểm tra chi tiết trong danh sách cảnh báo)', 'SENT', DATEADD(MINUTE,-5,GETDATE());

-- =====================================================
PRINT N'✅ Test data inserted successfully!';
PRINT N'';
PRINT N'Tài khoản test:';
PRINT N'  admin       / admin123   (Admin)';
PRINT N'  pharmacist  / pharma123  (Pharmacist)';
PRINT N'  auditor     / auditor123 (Auditor)';
PRINT N'  pharmacist2 / pharma123  (Pharmacist 2)';
GO
