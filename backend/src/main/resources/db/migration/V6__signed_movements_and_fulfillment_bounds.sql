ALTER TABLE stock_movements DROP CONSTRAINT chk_movement_quantity;
UPDATE stock_movements SET quantity = -quantity
WHERE movement_type IN ('DISPATCH', 'TRANSFER_OUT') AND quantity > 0;
ALTER TABLE stock_movements ADD CONSTRAINT chk_movement_quantity CHECK (quantity <> 0);
ALTER TABLE purchase_order_lines ADD CONSTRAINT chk_purchase_received_bound
    CHECK (received_quantity <= ordered_quantity);
ALTER TABLE sales_order_lines ADD CONSTRAINT chk_sales_dispatched_bound
    CHECK (dispatched_quantity <= quantity);
