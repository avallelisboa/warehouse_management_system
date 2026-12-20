INSERT INTO companies(code,name,active) VALUES
 ('ACME','Acme Distribution',TRUE),
 ('NORTH','North Retail Group',TRUE)
ON CONFLICT(code) DO NOTHING;

INSERT INTO categories(code,name,active) VALUES
 ('CONSUMABLES','Consumables',TRUE),
 ('ELECTRONICS','Electronics',TRUE),
 ('OFFICE','Office Supplies',TRUE)
ON CONFLICT(code) DO NOTHING;

INSERT INTO units_of_measurement(code,name,decimal_places,active) VALUES
 ('EA','Each',0,TRUE),
 ('BOX','Box',0,TRUE),
 ('KG','Kilogram',3,TRUE)
ON CONFLICT(code) DO NOTHING;

INSERT INTO products(category_id,unit_id,sku,name,description,active,low_stock_threshold)
SELECT c.id,u.id,p.sku,p.name,p.description,TRUE,p.threshold
FROM (VALUES
 ('SKU-LAPTOP','Laptop','Portable computer',10),( 'SKU-MOUSE','Wireless Mouse','Office wireless mouse',25),
 ('SKU-PAPER','Copy Paper','A4 copy paper',50),('SKU-CABLE','USB Cable','USB charging cable',30)
) AS p(sku,name,description,threshold)
JOIN categories c ON c.code=CASE WHEN p.sku='SKU-LAPTOP' OR p.sku='SKU-MOUSE' THEN 'ELECTRONICS' ELSE 'OFFICE' END
JOIN units_of_measurement u ON u.code='EA'
ON CONFLICT(sku) DO NOTHING;

INSERT INTO warehouses(company_id,code,name,address,active)
SELECT id,'MAIN','Main Warehouse','1 Main Street',TRUE FROM companies WHERE code='ACME'
ON CONFLICT(company_id,code) DO NOTHING;
INSERT INTO warehouses(company_id,code,name,address,active)
SELECT id,'NORTH','North Warehouse','50 North Avenue',TRUE FROM companies WHERE code='NORTH'
ON CONFLICT(company_id,code) DO NOTHING;

INSERT INTO warehouse_locations(warehouse_id,code,name,active)
SELECT w.id,'A-01','Aisle A Bin 01',TRUE FROM warehouses w WHERE w.code='MAIN'
ON CONFLICT(warehouse_id,code) DO NOTHING;
INSERT INTO warehouse_locations(warehouse_id,code,name,active)
SELECT w.id,'N-01','North Receiving',TRUE FROM warehouses w WHERE w.code='NORTH'
ON CONFLICT(warehouse_id,code) DO NOTHING;

INSERT INTO suppliers(company_id,code,name,email,phone,active)
SELECT id,'SUP-1','Reliable Supplies','orders@reliable.example','555-0100',TRUE FROM companies WHERE code='ACME'
ON CONFLICT(company_id,code) DO NOTHING;
INSERT INTO customers(company_id,code,name,email,phone,active)
SELECT id,'CUS-1','Demo Customer','buyer@customer.example','555-0200',TRUE FROM companies WHERE code='ACME'
ON CONFLICT(company_id,code) DO NOTHING;

INSERT INTO stock_balances(location_id,product_id,quantity)
SELECT l.id,p.id,v.quantity
FROM warehouse_locations l
JOIN warehouses w ON w.id=l.warehouse_id
JOIN companies c ON c.id=w.company_id
JOIN LATERAL (VALUES
 ('SKU-LAPTOP',25),('SKU-MOUSE',80),('SKU-PAPER',120),('SKU-CABLE',8)
) AS v(sku,quantity) ON TRUE
JOIN products p ON p.sku=v.sku
WHERE c.code='ACME' AND l.code='A-01'
ON CONFLICT(location_id,product_id) DO UPDATE SET quantity=EXCLUDED.quantity;

INSERT INTO stock_movements(location_id,product_id,movement_type,quantity,reference_type,note)
SELECT l.id,p.id,'RECEPTION',v.quantity,'DEMO','Demonstration opening stock'
FROM warehouse_locations l
JOIN warehouses w ON w.id=l.warehouse_id
JOIN companies c ON c.id=w.company_id
JOIN LATERAL (VALUES ('SKU-LAPTOP',25),('SKU-MOUSE',80),('SKU-PAPER',120),('SKU-CABLE',8)) AS v(sku,quantity) ON TRUE
JOIN products p ON p.sku=v.sku
WHERE c.code='ACME' AND l.code='A-01'
ON CONFLICT DO NOTHING;
