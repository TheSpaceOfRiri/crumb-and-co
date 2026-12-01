-- Crumb & Co. — demo menu seed data
-- The application seeds these products automatically on first start
-- (DataSeeder). This file mirrors that data for manual database setup.

USE crumb_and_co;

INSERT INTO products (name, category, description, price_taka, image_url, availability, featured, sort_order) VALUES
('Sourdough Bread', 'BREADS', 'Slow-fermented artisan loaf with a crisp crust and soft, tangy crumb. Baked fresh every morning.', 320, '/images/sourdough-bread.jpg', 'AVAILABLE', 1, 1),
('Multigrain Loaf', 'BREADS', 'Hearty loaf with oats, sunflower and flax seeds. Great for toast and sandwiches.', 260, '/images/multigrain-bread.webp', 'AVAILABLE', 0, 2),
('Golden Brioche Loaf', 'BREADS', 'Soft, buttery French-style loaf with a golden crust. Lovely for breakfast or French toast.', 280, '/images/brioche-bread.webp', 'LIMITED', 0, 3),
('Red Velvet Cake', 'CAKES', 'Moist red velvet sponge with smooth cream-cheese frosting. Price is per slice; whole cakes on request.', 250, '/images/red-velvet-cake.webp', 'AVAILABLE', 1, 4),
('Black Forest Cake', 'CAKES', 'Chocolate sponge layered with whipped cream and cherries. Price is per slice.', 240, '/images/black-forest-cake.jpg', 'AVAILABLE', 0, 5),
('Lemon Drizzle Cake', 'CAKES', 'Bright lemon sponge finished with a sweet citrus glaze. Price is per slice.', 200, '/images/lemon-drizzle-cake.webp', 'AVAILABLE', 0, 6),
('Chocolate Croissant', 'PASTRIES', 'Flaky, buttery croissant filled with rich dark chocolate. Best served warm.', 180, '/images/chocolate-croissant.webp', 'AVAILABLE', 1, 7),
('Cinnamon Roll', 'PASTRIES', 'Soft swirled roll with cinnamon sugar and a light vanilla glaze.', 150, '/images/cinnamon-roll.jpg', 'AVAILABLE', 1, 8),
('Almond Danish', 'PASTRIES', 'Golden pastry with almond filling, flaked almonds and a dusting of icing sugar.', 210, '/images/almond-danish.webp', 'LIMITED', 0, 9),
('Chocolate Chip Cookies', 'COOKIES', 'Chewy-centred cookies loaded with dark chocolate chips. Pack of 4.', 120, '/images/chocolate-chip-cookies.png', 'AVAILABLE', 0, 10),
('Oatmeal Raisin Cookies', 'COOKIES', 'Wholesome oat cookies with plump raisins and a hint of cinnamon. Pack of 4.', 110, '/images/oatmeal-raisin-cookies.webp', 'AVAILABLE', 0, 11),
('Butter Shortbread', 'COOKIES', 'Melt-in-the-mouth shortbread made with real butter. Pack of 6.', 130, '/images/butter-shortbread.jpg', 'SOLD_OUT', 0, 12),
('Cappuccino', 'BEVERAGES', 'Espresso with steamed milk and a thick layer of foam, dusted with cocoa.', 160, '/images/cappuccino.jpg', 'AVAILABLE', 0, 13),
('Iced Latte', 'BEVERAGES', 'Chilled milk and espresso over ice. Smooth, refreshing and lightly sweet.', 190, '/images/iced-latte.webp', 'AVAILABLE', 0, 14),
('Hot Chocolate', 'BEVERAGES', 'Rich hot chocolate topped with whipped cream and marshmallows.', 200, '/images/hot-chocolate.webp', 'LIMITED', 0, 15);
