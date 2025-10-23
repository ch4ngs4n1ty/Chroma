package com.ufund.api.ufundapi.model;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("Model-tier")
public class NeedTest {

    @Test
    public void testCtor() {
        String name = "Router";
        double cost = 49.99;
        int currentQty = 12;
        int requiredQty = 100;
        String type = "hardware";
        Need need = new Need(name, cost, currentQty, requiredQty, type);

        assertEquals(name, need.getName());
        assertEquals(cost, need.getCost());
        assertEquals(currentQty, need.getCurrentQuantity());
        assertEquals(requiredQty, need.getRequiredQuantity());
        assertEquals(type, need.getType());
    }

    @Test
    public void testSetName() {
        Need need = new Need("Old", 1.0, 1, 2, "t");
        need.setName("New");
        assertEquals("New", need.getName());
    }

    @Test
    public void testSetCost() {
        Need need = new Need("n", 1.0, 1, 2, "t");
        need.setCost(5.25);
        assertEquals(5.25, need.getCost());
    }

    @Test
    public void testSetCurrentQuantity() {
        Need need = new Need("n", 1.0, 3, 10, "t");
        need.setCurrentQuantity(7);
        assertEquals(7, need.getCurrentQuantity());
    }

    @Test
    public void testSetRequiredQuantity() {
        Need need = new Need("n", 1.0, 3, 10, "t");
        need.setRequiredQuantity(25);
        assertEquals(25, need.getRequiredQuantity());
    }

    @Test
    public void testSetType() {
        Need need = new Need("n", 1.0, 1, 2, "old");
        need.setType("new");
        assertEquals("new", need.getType());
    }

    @Test
    public void testToString() {
        String name = "Router";
        double cost = 49.99;
        int currentQty = 12;
        int requiredQty = 100;
        String type = "hardware";
        Need need = new Need(name, cost, currentQty, requiredQty, type);
        String expected = String.format(Need.STRING_FORMAT, name, cost, currentQty, requiredQty, type);
        assertEquals(expected, need.toString());
    }
}
