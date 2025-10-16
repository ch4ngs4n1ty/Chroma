/**
 * 
 * Model tests for UFund class.
 * @author Ethan Chang
 */
package com.ufund.api.ufundapi.model;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;


//Model Test Initialization
@Tag("Model-Test")
public class UFundTest {

    private UFund uFund;

    // Test data constants
    private static final String TEST_ID = "sub-120";
    private static final String TEST_NAME = "Premium Plan";
    private static final List<String> TEST_TARGET = Arrays.asList("Students");
    private static final String TEST_MBPS = "100/20";   
    private static final String TEST_POLICY = "unlimited";
    private static final int TEST_PRICE = 50;
    private static final int TEST_SUBSIDIZED = 30;
    private static final boolean TEST_BUNDLE = true;

    // Full convenience constructor test
    @BeforeEach
    public void fullconvenienceConstructor() {
        uFund = new UFund(TEST_ID, TEST_NAME, TEST_TARGET, TEST_MBPS, TEST_POLICY,
                         TEST_PRICE, TEST_SUBSIDIZED, TEST_BUNDLE);
    }

    @Test
    public void testSetTargetNull() {
        uFund.setTarget(null);
        assertEquals(null, uFund.getTarget(), "Should handle null target");
    
    }

    @Test
    public void testSetTargetEmpty() {
        uFund.setTarget(Arrays.asList());
        assertEquals(Arrays.asList(), uFund.getTarget(), "Should handle empty target list");
    }

    @Test
    public void testSetMbpsEmpty() {
        uFund.setDownUpMbps("");
        assertEquals("", uFund.getDownUpMbps(), "Should handle empty Mbps string");
    }

    @Test
    public void testSetPolicyEmpty() {
        uFund.setDataPolicy("");
        assertEquals("", uFund.getDataPolicy(), "Should handle empty policy string");
    }

    @Test
    public void testSetPolicyNull() {
        uFund.setDataPolicy(null);
        assertEquals(null, uFund.getDataPolicy(), "Should handle null policy");
    }

    @Test
    public void testSetBundleFalse() {
        uFund.setTenPercentBundleEnhancement(false);
        assertEquals(false, uFund.isTenPercentBundleEnhancement(), "Should handle false bundle");
    }

    @Test
    public void testSetBundleTrue() {
        uFund.setTenPercentBundleEnhancement(true);
        assertEquals(true, uFund.isTenPercentBundleEnhancement(), "Should handle true bundle");
    }

    @Test
    public void testSetIdNull() {
        uFund.setId(null);
        assertEquals(null, uFund.getId(), "Should handle null ID");
    }

    @Test
    public void testSetIdEmpty() {
        uFund.setId("");
        assertEquals("", uFund.getId(), "Should handle empty ID");
    }

    @Test
    public void testSetNameNull() {
        uFund.setName(null);
        assertEquals(null, uFund.getName(), "Should handle null name");
    }

    @Test
    public void testSetNameEmpty() {
        uFund.setName("");
        assertEquals("", uFund.getName(), "Should handle empty name");
    }



    @Test 
    public void testGetters() {

        assertEquals(TEST_ID, uFund.getId(), "ID should match the initialized value");
        assertEquals(TEST_NAME, uFund.getName(), "Name should match the initialized value");
        assertEquals(TEST_TARGET, uFund.getTarget(), "Target should be set and retrieved correctly");
        assertEquals(TEST_MBPS, uFund.getDownUpMbps(), "Mbps should be set and retrieved correctly");
        assertEquals(TEST_POLICY, uFund.getDataPolicy(), "Policy should be set and retrieved correctly");
        assertEquals(TEST_PRICE, uFund.getMonthlyPriceUsd(), "Price should be set and retrieved correctly");
        assertEquals(TEST_SUBSIDIZED, uFund.getSubsidizedPriceUsd(), "Subsidized price should be set and retrieved correctly");
        assertEquals(TEST_BUNDLE, uFund.isTenPercentBundleEnhancement(), "Bundle enhancement should be set and retrieved correctly");

    }

    // Verify state after using setters
    @Test
    public void testSetters() {

        String newId = "sub-130";
        String newName = "Standard Plan";
        List<String> newTarget = Arrays.asList("Students", "Low Income");
        String newMbps = "50/10";   
        String newPolicy = "capped";
        int newPrice = 40;
        int newSubsidized = 20;
        boolean newBundle = false;

        uFund.setId(newId);
        uFund.setName(newName);
        uFund.setTarget(newTarget);
        uFund.setDownUpMbps(newMbps);
        uFund.setDataPolicy(newPolicy);
        uFund.setMonthlyPriceUsd(newPrice);
        uFund.setSubsidizedPriceUsd(newSubsidized);
        uFund.setTenPercentBundleEnhancement(newBundle);

        assertEquals(newId, uFund.getId(), "ID should be updated correctly");
        assertEquals(newName, uFund.getName(), "Name should be updated correctly");
        assertEquals(newTarget, uFund.getTarget(), "Target should be updated correctly");
        assertEquals(newMbps, uFund.getDownUpMbps(), "Mbps should be updated correctly");
        assertEquals(newPolicy, uFund.getDataPolicy(), "Policy should be updated correctly");
        assertEquals(newPrice, uFund.getMonthlyPriceUsd(), "Price should be updated correctly");
        assertEquals(newSubsidized, uFund.getSubsidizedPriceUsd(), "Subsidized price should be updated correctly");
        assertEquals(newBundle, uFund.isTenPercentBundleEnhancement(), "Bundle enhancement should be updated correctly");

    }



}
