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
