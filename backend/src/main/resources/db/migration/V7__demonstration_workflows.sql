-- Non-secret portfolio examples; all operational ownership follows normal relationships.
INSERT INTO warehouses(company_id,code,name,address,active)
SELECT id,'OVERFLOW','Overflow Warehouse','2 Main Street',TRUE
FROM companies WHERE code='ACME'
ON CONFLICT(company_id,code) DO NOTHING;

INSERT INTO warehouse_locations(warehouse_id,code,name,active)
SELECT w.id,'O-01','Overflow receiving',TRUE
FROM warehouses w JOIN companies c ON c.id=w.company_id
WHERE c.code='ACME' AND w.code='OVERFLOW'
ON CONFLICT(warehouse_id,code) DO NOTHING;

INSERT INTO purchase_orders(company_id,supplier_id,order_number,status)
SELECT c.id,s.id,'PO-DEMO-001','CONFIRMED'
FROM companies c JOIN suppliers s ON s.company_id=c.id
WHERE c.code='ACME' AND s.code='SUP-1'
ON CONFLICT(company_id,order_number) DO NOTHING;

INSERT INTO purchase_order_lines(purchase_order_id,product_id,ordered_quantity,received_quantity)
SELECT o.id,p.id,5,0 FROM purchase_orders o
JOIN companies c ON c.id=o.company_id
JOIN products p ON p.sku='SKU-LAPTOP'
WHERE c.code='ACME' AND o.order_number='PO-DEMO-001'
AND NOT EXISTS(SELECT 1 FROM purchase_order_lines l WHERE l.purchase_order_id=o.id);

INSERT INTO sales_orders(company_id,customer_id,order_number,status)
SELECT c.id,customer.id,'SO-DEMO-001','CONFIRMED'
FROM companies c JOIN customers customer ON customer.company_id=c.id
WHERE c.code='ACME' AND customer.code='CUS-1'
ON CONFLICT(company_id,order_number) DO NOTHING;

INSERT INTO sales_order_lines(sales_order_id,product_id,quantity,dispatched_quantity)
SELECT o.id,p.id,2,0 FROM sales_orders o
JOIN companies c ON c.id=o.company_id
JOIN products p ON p.sku='SKU-MOUSE'
WHERE c.code='ACME' AND o.order_number='SO-DEMO-001'
AND NOT EXISTS(SELECT 1 FROM sales_order_lines l WHERE l.sales_order_id=o.id);
