/**
 * 
 * Unit tests for the Need model class.
 * @author Ethan Chang
 * 
 */

package com.ufund.api.ufundapi.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

// Tagging this class as a Model-Test for categorization
// Testing all of the setters and getters of the Need class
@Tag("Model-Test")
public class NeedTest {

    private Need need;
    
    // Test constants - following the "testable code" principle from slides
    private static final String TEST_ID = "need-123";
    private static final String TEST_NAME = "Laptop";
    private static final String TEST_TYPE = "hardware";
    private static final double TEST_COST = 400.99;
    private static final int TEST_QUANTITY = 5;
    private static final String TEST_SUBSCRIPTION = "sub-100";

    @BeforeEach

    public void testConstructor() {
        // Arrange - create a fresh Need before each test
        need = new Need(TEST_ID, TEST_NAME);

    }

    // Verify initial state after construction
    @Test
    public void testGetters() {

        assertEquals(TEST_ID, need.getId(), "ID should match the initialized value");
        assertEquals(TEST_NAME, need.getName(), "Name should match the initialized value");

        assertEquals(null, need.getType(), "Type should be set and retrieved correctly");
        assertEquals(0.0, need.getCostUsd(), "Cost should be set and retrieved correctly");
        assertEquals(0, need.getQuantity(), "Quantity should be set and retrieved correctly");
        assertEquals(null, need.getSubscriptionId(), "Subscription ID should be set and retrieved correctly");

    }

    // Edge case tests for set type
    @Test
    public void testSetTypeNull() {
        need.setType(null);
        assertEquals(null, need.getType(), "Should handle null type");
    }

    // Edge case tests for set test cost
    @Test
    public void testSetCostZero() {
        need.setCostUsd(0.0);
        assertEquals(0.0, need.getCostUsd(), "Should handle zero cost");
    }   

    // Edge case tests for set quantity
    @Test
    public void testSetQuantityZero() {
        need.setQuantity(0);
        assertEquals(0, need.getQuantity(), "Should handle zero quantity");
    }

    // Edge case tests for set subscription
    @Test
    public void testSetSubscriptionNull() {
        need.setSubscriptionId(null);
        assertEquals(null, need.getSubscriptionId(), "Should handle null subscription");
    }

    // Verify state after using setters
    @Test
    public void testSetters() {

        String newId = "need-456";
        String newName = "Monitor";
        String newType = "accessory";
        double newCost = 199.99;
        int newQuantity = 10;
        String newSubscription = "sub-200";

        need.setId(newId);
        need.setName(newName);

        need.setType(newType);
        need.setCostUsd(newCost);
        need.setQuantity(newQuantity);
        need.setSubscriptionId(newSubscription);

        assertEquals(newId, need.getId(), "ID should be updated correctly");
        assertEquals(newName, need.getName(), "Name should be updated correctly");
        assertEquals(newType, need.getType(), "Type should be updated correctly");
        assertEquals(newCost, need.getCostUsd(), "Cost should be updated correctly");
        assertEquals(newQuantity, need.getQuantity(), "Quantity should be updated correctly");
        assertEquals(newSubscription, need.getSubscriptionId(), "Subscription ID should be updated correctly");

    }

}
