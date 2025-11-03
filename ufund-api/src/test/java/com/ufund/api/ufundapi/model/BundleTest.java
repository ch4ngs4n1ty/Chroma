package com.ufund.api.ufundapi.model;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("Model-tier")
public class BundleTest {

    @Test
    public void testCtor() {
        String id = "starter-kit";
        String name = "Starter Kit";
        String description = "A few basics to get started";
        List<String> needNames = Arrays.asList("Router", "Cable");
        Double totalCostUsd = 99.99;

        Bundle bundle = new Bundle(id, name, description, needNames, totalCostUsd);

        assertEquals(id, bundle.getId());
        assertEquals(name, bundle.getName());
        assertEquals(description, bundle.getDescription());
        assertEquals(needNames, bundle.getNeedNames());
        assertEquals(totalCostUsd, bundle.getTotalCostUsd());
    }

    @Test
    public void testCtorDefensiveCopyOfNeedNames() {
        List<String> original = new ArrayList<>(Arrays.asList("Router"));
        Bundle bundle = new Bundle("id", "n", "d", original, 10.0);

        // mutate the source list after construction
        original.add("Switch");

        // bundle's internal list should not change
        assertEquals(Arrays.asList("Router"), bundle.getNeedNames());
    }

    @Test
    public void testCtorHandlesNullNeedNames() {
        Bundle bundle = new Bundle("id", "n", "d", null, null);
        // should default to empty list, not null
        assertEquals(new ArrayList<String>(), bundle.getNeedNames());
        // totalCostUsd should be whatever was passed (null here)
        assertEquals(null, bundle.getTotalCostUsd());
    }

    @Test
    public void testSettersAndGetters() {
        Bundle bundle = new Bundle("id1", "name1", "desc1", Arrays.asList("A"), 1.0);

        bundle.setId("id2");
        bundle.setName("name2");
        bundle.setDescription("desc2");
        bundle.setTotalCostUsd(42.5);

        assertEquals("id2", bundle.getId());
        assertEquals("name2", bundle.getName());
        assertEquals("desc2", bundle.getDescription());
        assertEquals(42.5, bundle.getTotalCostUsd());
    }

    @Test
    public void testSetNeedNamesCopiesAndHandlesNull() {
        Bundle bundle = new Bundle("id", "n", "d", Arrays.asList("X"), 0.0);

        // set with a non-null list
        List<String> incoming = new ArrayList<>(Arrays.asList("Router", "Cable"));
        bundle.setNeedNames(incoming);
        assertEquals(Arrays.asList("Router", "Cable"), bundle.getNeedNames());

        // mutate the incoming list after setting; bundle should not change
        incoming.add("Switch");
        assertEquals(Arrays.asList("Router", "Cable"), bundle.getNeedNames());

        // set with null -> should become empty list
        bundle.setNeedNames(null);
        assertEquals(new ArrayList<String>(), bundle.getNeedNames());
    }

    @Test
    public void testToString() {
        String id = "bundle-1";
        String name = "Connectivity Pack";
        String description = "Networking essentials";
        List<String> needNames = Arrays.asList("Router", "Switch");
        Double total = 129.0;

        Bundle bundle = new Bundle(id, name, description, needNames, total);

        String expected = String.format(Bundle.STRING_FORMAT, id, name, String.valueOf(needNames));
        assertEquals(expected, bundle.toString());
    }
}
