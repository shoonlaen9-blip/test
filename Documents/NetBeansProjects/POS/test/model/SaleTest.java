package model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SaleTest {

    @Test
    void constructorInitializesSale() {
        Sale sale = new Sale("2026-07-11", 4500);

        assertEquals("2026-07-11", sale.getSdate());
        assertEquals(4500, sale.getTotal());
    }

    @Test
    void settersReplaceSaleValues() {
        Sale sale = new Sale("2026-07-11", 4500);

        sale.setSdate("2026-07-12");
        sale.setTotal(6200);

        assertEquals("2026-07-12", sale.getSdate());
        assertEquals(6200, sale.getTotal());
    }
}
