package com.ufund.api.ufundapi.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;


@Tag("Model-Test")
public class UFundTest {

    private UFund uFund;

    private static final String TEST_ID = "sub-120";
    private static final String TEST_NAME = "Premium Plan";
    private static final String TEST_TARGET = "Students";
    private static final String TEST_MBPS = "100/20";   
    private static final String TEST_POLICY = "unlimited";
    private static final int TEST_PRICE = 50;
    private static final int TEST_SUBSIDIZED = 30;
    private static final boolean TEST_BUNDLE = true;

    @BeforeEach
    public void testConstructor() {
        uFund = new UFund(TEST_ID, TEST_NAME);
    }

    
}
