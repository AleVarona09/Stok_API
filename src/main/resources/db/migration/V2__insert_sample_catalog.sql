INSERT INTO categories (name, description) VALUES
('Grocery',                'Food and pantry staples'),
('Decoration',             'Home decoration items'),
('Technology',             'Gadgets and computer accessories'),
('Toys',                   'Toys and games for kids'),
('Electrodomesticos Hogar','Home appliances'),
('Kitchen',                'Kitchen tools and utensils');

WITH defs (category, bases, variants, qty) AS (
    VALUES
        ('Grocery',
         ARRAY['Rice','Black Beans','Spaghetti','Olive Oil','Sugar','Salt','Coffee','Flour'],
         ARRAY['Pack 500g','Pack 1kg','Family Size','Organic'], 24),
        ('Decoration',
         ARRAY['Wall Clock','Photo Frame','Decorative Vase','Scented Candle','Table Lamp','Wall Mirror'],
         ARRAY['Small','Medium','Large','Premium'], 20),
        ('Technology',
         ARRAY['USB-C Cable','Wireless Mouse','Mechanical Keyboard','Bluetooth Speaker','Webcam',
         'Power Bank','Headphones','External SSD','Monitor Stand','Smart Plug'],
         ARRAY['Basic','Plus','Pro','Max'], 40),
        ('Toys',
         ARRAY['Building Blocks','Puzzle','Action Figure','Plush Bear','Toy Car','Board Game','Doll'],
         ARRAY['Mini','Classic','Deluxe','Collector'], 28),
        ('Electrodomesticos Hogar',
         ARRAY['Blender','Microwave','Toaster','Air Fryer','Electric Kettle','Vacuum Cleaner','Iron','Fan'],
         ARRAY['Compact','Standard','Plus','Premium'], 32),
        ('Kitchen',
         ARRAY['Chef Knife','Cutting Board','Frying Pan','Saucepan','Mixing Bowl Set',
         'Colander','Spatula','Food Container','Peeler'],
         ARRAY['Basic','Steel','Pro','Set of 3'], 36)
),
     expanded AS (
         SELECT d.category, d.qty, b.base, v.variant,
                row_number() OVER (PARTITION BY d.category ORDER BY b.ord, v.ord) AS n
         FROM defs d
                  CROSS JOIN LATERAL unnest(d.bases)    WITH ORDINALITY AS b(base, ord)
    CROSS JOIN LATERAL unnest(d.variants) WITH ORDINALITY AS v(variant, ord)
    ),
    numbered AS (
SELECT category, base, variant,
    row_number() OVER (ORDER BY category, n) AS g
FROM expanded
WHERE n <= qty
    )
INSERT INTO products (sku, name, description, price, stock, min_stock, category_id)
SELECT
    (111110 + g)::text,
    base || ' ' || variant,
    'Seed data - ' || category,
    round((5 + ((g * 37) % 4900) / 10.0)::numeric, 2),
    CASE WHEN g % 17 = 0 THEN 0 ELSE (g * 13) % 120 END,
    10 + (g % 3) * 5,
    c.id
FROM numbered n
         JOIN categories c ON c.name = n.category;