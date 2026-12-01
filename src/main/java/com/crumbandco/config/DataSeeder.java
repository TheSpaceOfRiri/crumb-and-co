package com.crumbandco.config;

import com.crumbandco.model.Availability;
import com.crumbandco.model.Product;
import com.crumbandco.model.ProductCategory;
import com.crumbandco.repository.ProductRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

/** Seeds the demo menu the first time the application starts. */
@Component
public class DataSeeder implements CommandLineRunner {

    private final ProductRepository productRepository;

    public DataSeeder(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Override
    public void run(String... args) {
        if (productRepository.count() > 0) {
            return;
        }
        productRepository.saveAll(List.of(
                // Breads
                new Product("Sourdough Bread", ProductCategory.BREADS,
                        "Slow-fermented artisan loaf with a crisp crust and soft, tangy crumb. Baked fresh every morning.",
                        320, "/images/sourdough-bread.jpg", Availability.AVAILABLE, true, 1),
                new Product("Multigrain Loaf", ProductCategory.BREADS,
                        "Hearty loaf with oats, sunflower and flax seeds. Great for toast and sandwiches.",
                        260, "/images/multigrain-bread.webp", Availability.AVAILABLE, false, 2),
                new Product("Golden Brioche Loaf", ProductCategory.BREADS,
                        "Soft, buttery French-style loaf with a golden crust. Lovely for breakfast or French toast.",
                        280, "/images/brioche-bread.webp", Availability.LIMITED, false, 3),
                // Cakes
                new Product("Red Velvet Cake", ProductCategory.CAKES,
                        "Moist red velvet sponge with smooth cream-cheese frosting. Price is per slice; whole cakes on request.",
                        250, "/images/red-velvet-cake.webp", Availability.AVAILABLE, true, 4),
                new Product("Black Forest Cake", ProductCategory.CAKES,
                        "Chocolate sponge layered with whipped cream and cherries. Price is per slice.",
                        240, "/images/black-forest-cake.jpg", Availability.AVAILABLE, false, 5),
                new Product("Lemon Drizzle Cake", ProductCategory.CAKES,
                        "Bright lemon sponge finished with a sweet citrus glaze. Price is per slice.",
                        200, "/images/lemon-drizzle-cake.webp", Availability.AVAILABLE, false, 6),
                // Pastries
                new Product("Chocolate Croissant", ProductCategory.PASTRIES,
                        "Flaky, buttery croissant filled with rich dark chocolate. Best served warm.",
                        180, "/images/chocolate-croissant.webp", Availability.AVAILABLE, true, 7),
                new Product("Cinnamon Roll", ProductCategory.PASTRIES,
                        "Soft swirled roll with cinnamon sugar and a light vanilla glaze.",
                        150, "/images/cinnamon-roll.jpg", Availability.AVAILABLE, true, 8),
                new Product("Almond Danish", ProductCategory.PASTRIES,
                        "Golden pastry with almond filling, flaked almonds and a dusting of icing sugar.",
                        210, "/images/almond-danish.webp", Availability.LIMITED, false, 9),
                // Cookies
                new Product("Chocolate Chip Cookies", ProductCategory.COOKIES,
                        "Chewy-centred cookies loaded with dark chocolate chips. Pack of 4.",
                        120, "/images/chocolate-chip-cookies.png", Availability.AVAILABLE, false, 10),
                new Product("Oatmeal Raisin Cookies", ProductCategory.COOKIES,
                        "Wholesome oat cookies with plump raisins and a hint of cinnamon. Pack of 4.",
                        110, "/images/oatmeal-raisin-cookies.webp", Availability.AVAILABLE, false, 11),
                new Product("Butter Shortbread", ProductCategory.COOKIES,
                        "Melt-in-the-mouth shortbread made with real butter. Pack of 6.",
                        130, "/images/butter-shortbread.jpg", Availability.SOLD_OUT, false, 12),
                // Beverages
                new Product("Cappuccino", ProductCategory.BEVERAGES,
                        "Espresso with steamed milk and a thick layer of foam, dusted with cocoa.",
                        160, "/images/cappuccino.jpg", Availability.AVAILABLE, false, 13),
                new Product("Iced Latte", ProductCategory.BEVERAGES,
                        "Chilled milk and espresso over ice. Smooth, refreshing and lightly sweet.",
                        190, "/images/iced-latte.webp", Availability.AVAILABLE, false, 14),
                new Product("Hot Chocolate", ProductCategory.BEVERAGES,
                        "Rich hot chocolate topped with whipped cream and marshmallows.",
                        200, "/images/hot-chocolate.webp", Availability.LIMITED, false, 15)
        ));
    }
}
