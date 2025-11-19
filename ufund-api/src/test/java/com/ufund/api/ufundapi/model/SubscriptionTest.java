package com.ufund.api.ufundapi.model;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("Model-tier")
public class SubscriptionTest {
    
    @Test
    public void testCtor() {
        String id = "sub-100";
        String name = "Chroma Basic";
        List<String> target = Arrays.asList("Students", "Low-income");
        String downUpMbps = "50/10";
        String dataPolicy = "Unlimited (network management above 500 GB)";
        Double monthlyPriceUsd = 35.0;
        Double subsidizedPriceUsd = 12.0;
        Boolean tenPercentBundleEnhancement = true;

        Subscription s = new Subscription(
            id, name, target, downUpMbps, dataPolicy,
            monthlyPriceUsd, subsidizedPriceUsd, tenPercentBundleEnhancement
        );

        assertEquals(id, s.getId());
        assertEquals(name, s.getName());
        assertEquals(target, s.getTarget());
        assertEquals(downUpMbps, s.getDownUpMbps());
        assertEquals(dataPolicy, s.getDataPolicy());
        assertEquals(monthlyPriceUsd, s.getMonthlyPriceUsd());
        assertEquals(subsidizedPriceUsd, s.getSubsidizedPriceUsd());
        assertEquals(tenPercentBundleEnhancement, s.getTenPercentBundleEnhancement());
    }

    @Test
    public void testCtorDefensiveCopyOfTarget() {
        List<String> original = new ArrayList<>(Arrays.asList("Students"));
        Subscription s = new Subscription(
            "id", "name", original, "10/5", "policy",
            10.0, 5.0, false
        );

        // mutate source after construction
        original.add("Seniors");

        // internal list should not change
        assertEquals(Arrays.asList("Students"), s.getTarget());

    }

        @Test
    public void testCtorHandlesNullTargetAndNullableScalars() {
        Subscription s = new Subscription(
            "id", "name", null, "10/5", "policy",
            null, null, null
        );

        // target should default to empty list (not null)
        assertEquals(new ArrayList<String>(), s.getTarget());

        // nullable fields should reflect nulls passed
        assertNull(s.getMonthlyPriceUsd());
        assertNull(s.getSubsidizedPriceUsd());
        assertNull(s.getTenPercentBundleEnhancement());
    }

    @Test
    public void testSettersAndGetters() {
        Subscription s = new Subscription(
            "id1", "name1", Arrays.asList("A"), "1/1", "p", 1.0, 0.5, false
        );

        s.setId("id2");
        s.setName("name2");
        s.setDownUpMbps("100/20");
        s.setDataPolicy("Unlimited");
        s.setMonthlyPriceUsd(42.5);
        s.setSubsidizedPriceUsd(11.0);
        s.setTenPercentBundleEnhancement(true);

        assertEquals("id2", s.getId());
        assertEquals("name2", s.getName());
        assertEquals("100/20", s.getDownUpMbps());
        assertEquals("Unlimited", s.getDataPolicy());
        assertEquals(42.5, s.getMonthlyPriceUsd());
        assertEquals(11.0, s.getSubsidizedPriceUsd());
        assertEquals(true, s.getTenPercentBundleEnhancement());
    }

    @Test
    public void testSetTargetCopiesAndHandlesNull() {
        Subscription s = new Subscription(
            "id", "name", Arrays.asList("X"), "10/5", "p", 10.0, 5.0, false
        );

        // set with a non-null list: should copy
        List<String> incoming = new ArrayList<>(Arrays.asList("Students", "Seniors"));
        s.setTarget(incoming);
        assertEquals(Arrays.asList("Students", "Seniors"), s.getTarget());

        // mutating caller list should not affect internal state
        incoming.add("Veterans");
        assertEquals(Arrays.asList("Students", "Seniors"), s.getTarget());

        // set with null -> becomes empty list
        s.setTarget(null);
        assertEquals(new ArrayList<String>(), s.getTarget());
    }

    @Test
    public void testToString() {
        String id = "sub-200";
        String name = "Chroma Plus";
        List<String> target = Arrays.asList("Low-income", "Seniors");
        String downUp = "100/20";
        String policy = "Unlimited";
        Double monthly = 55.0;
        Double subsidized = 20.0;
        Boolean tenPct = false;

        Subscription s = new Subscription(
            id, name, target, downUp, policy, monthly, subsidized, tenPct
        );

        String expected = String.format(
            Subscription.STRING_FORMAT,
            id,
            name,
            String.valueOf(target),
            downUp,
            policy,
            monthly,
            subsidized,
            tenPct
        );

        assertEquals(expected, s.toString());
    }

}
