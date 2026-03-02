-- Rollback: Gỡ cột receivingLocationId khỏi InboundOrders (thiết kế: chỉ form nhập, gán/lấy dữ liệu từ InventoryBalances)
-- Chạy file này nếu DB của bạn đã có cột receivingLocationId (từ migration cũ) và cần gỡ để trùng với code mới.

USE PharmaLedger;
GO

IF EXISTS (
    SELECT 1 FROM sys.columns
    WHERE object_id = OBJECT_ID('InboundOrders') AND name = 'receivingLocationId'
)
BEGIN
    IF EXISTS (SELECT 1 FROM sys.foreign_keys WHERE name = 'FK_InboundOrders_ReceivingLocation')
        ALTER TABLE InboundOrders DROP CONSTRAINT FK_InboundOrders_ReceivingLocation;
    ALTER TABLE InboundOrders DROP COLUMN receivingLocationId;
    PRINT 'Dropped receivingLocationId from InboundOrders.';
END
ELSE
    PRINT 'Column receivingLocationId does not exist.';
GO
