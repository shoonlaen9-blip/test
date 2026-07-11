package model;

import javafx.scene.image.ImageView;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class ProductTest {

    @Test
    void fullConstructorInitializesProduct() {
        ImageView image = new ImageView();

        Product product = new Product(12, "Food", "Rice", "Large", 8, 2500, image);

        assertEquals(12, product.getProduct_id());
        assertEquals("Food", product.getCategory());
        assertEquals("Rice", product.getName());
        assertEquals("Large", product.getSize());
        assertEquals(8, product.getQty());
        assertEquals(2500, product.getPrice());
        assertSame(image, product.getImg());
        assertEquals(0, product.getAmount());
    }

    @Test
    void summaryConstructorInitializesProvidedFields() {
        Product product = new Product("Tea", "Small", 3, 4, 900);

        assertEquals(3, product.getProduct_id());
        assertEquals("Tea", product.getName());
        assertEquals("Small", product.getSize());
        assertEquals(4, product.getQty());
        assertEquals(900, product.getPrice());
        assertNull(product.getCategory());
        assertNull(product.getImg());
        assertEquals(0, product.getAmount());
    }

    @Test
    void settersReplaceProductValues() {
        Product product = new Product("Tea", "Small", 3, 4, 900);
        ImageView replacementImage = new ImageView();

        product.setProduct_id(15);
        product.setCategory("Drinks");
        product.setName("Coffee");
        product.setSize("Medium");
        product.setQty(6);
        product.setPrice(1200);
        product.setImg(replacementImage);
        product.setAmount(7200);

        assertEquals(15, product.getProduct_id());
        assertEquals("Drinks", product.getCategory());
        assertEquals("Coffee", product.getName());
        assertEquals("Medium", product.getSize());
        assertEquals(6, product.getQty());
        assertEquals(1200, product.getPrice());
        assertSame(replacementImage, product.getImg());
        assertEquals(7200, product.getAmount());
    }
}
