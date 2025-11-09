package com.ufund.api.ufundapi.persistence;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.ObjectWriter;
import com.ufund.api.ufundapi.model.Subscription;


@Tag("Persistence-tier")
public class SubscriptionFileDAOTest {

    @TempDir
    Path tmp;

    private Path dataFile;

    @BeforeEach
    void setupFile() throws IOException {
        dataFile = tmp.resolve("subscriptions.json");
        Files.writeString(dataFile, "[]");
    }

    /* ------------------------ helpers ------------------------ */

    private void seed(ObjectMapper mapper, Subscription[] items) throws IOException {
        mapper.writeValue(dataFile.toFile(), items);
    }

    private Subscription s(
            String id, String name, String downUp, String policy,
            Double monthly, Double subsidized, Boolean tenPct, String... targets
    ) {
        return new Subscription(
                id,
                name,
                targets == null ? null : Arrays.asList(targets),
                downUp,
                policy,
                monthly,
                subsidized,
                tenPct
        );
    }

    /* ------------------------ tests ------------------------ */

    @Test
    void load_readsFileIntoMap() throws IOException {
        ObjectMapper real = new ObjectMapper();
        Subscription[] seed = new Subscription[] {
                s("sub-100", "Chroma Basic", "50/10", "Unlimited (NM > 500GB)", 35.0, 12.0, true, "Students"),
                s("sub-200", "Chroma Plus", "100/20", "Unlimited", 55.0, 20.0, false, "Low-income", "Seniors")
        };
        seed(real, seed);

        SubscriptionFileDAO dao = new SubscriptionFileDAO(dataFile.toString(), real);

        Subscription[] all = dao.getSubscriptions();
        assertEquals(2, all.length);
        assertNotNull(dao.getSubscription("sub-100"));
        assertEquals("Chroma Plus", dao.getSubscription("sub-200").getName());
    }

    @Test
    void getSubscriptions_returnsAll() throws IOException {
        ObjectMapper real = new ObjectMapper();
        seed(real, new Subscription[] {
                s("A", "Alpha", "10/2", "U", 10.0, 5.0, false, "X"),
                s("B", "Beta", "20/5", "U", 20.0, 10.0, true, "Y"),
                s("C", "Charlie", "30/10", "U", 30.0, 15.0, null, "Z")
        });

        SubscriptionFileDAO dao = new SubscriptionFileDAO(dataFile.toString(), real);

        assertEquals(3, dao.getSubscriptions().length);
    }

    @Test
    void findSubscriptions_filtersBySubstring_orAllWhenNull() throws IOException {
        ObjectMapper real = new ObjectMapper();
        seed(real, new Subscription[] {
                s("1", "Starter Internet", "25/5", "U", 10.0, 5.0, false, "Students"),
                s("2", "Internet Patch", "50/10", "U", 20.0, 10.0, true, "General"),
                s("3", "Wi-Fi Starter", "50/10", "U", 30.0, 12.0, true, "Low-income")
        });

        SubscriptionFileDAO dao = new SubscriptionFileDAO(dataFile.toString(), real);

        assertEquals(3, dao.findSubscriptions(null).length);
        assertEquals(2, dao.findSubscriptions("starter").length); // case-insensitive on name
        assertEquals("Internet Patch", dao.findSubscriptions("patch")[0].getName());
        assertEquals(0, dao.findSubscriptions("zzz").length);
    }

    @Test
    void getSubscription_byId_andNotFound() throws IOException {
        ObjectMapper real = new ObjectMapper();
        seed(real, new Subscription[] { s("id-1", "One", "10/5", "U", 5.0, 2.0, false, "A") });

        SubscriptionFileDAO dao = new SubscriptionFileDAO(dataFile.toString(), real);

        assertNotNull(dao.getSubscription("id-1"));
        assertNull(dao.getSubscription("missing"));
    }

    @Test
    void createSubscription_withClientId_insertsAndPersists() throws IOException {
        ObjectMapper real = new ObjectMapper();
        seed(real, new Subscription[] { s("base", "Base", "10/5", "U", 5.0, 2.0, false, "A") });

        SubscriptionFileDAO dao = new SubscriptionFileDAO(dataFile.toString(), real);

        Subscription toCreate = s("new", "New Sub", "100/20", "Unlimited", 40.0, 15.0, true, "X","Y");
        Subscription created = dao.createSubscription(toCreate);

        assertNotNull(created);
        assertEquals("new", created.getId());
        assertNotNull(dao.getSubscription("new"));

        // reload to verify persistence
        SubscriptionFileDAO reloaded = new SubscriptionFileDAO(dataFile.toString(), real);
        assertNotNull(reloaded.getSubscription("new"));
        assertEquals("New Sub", reloaded.getSubscription("new").getName());
        assertEquals(2, reloaded.getSubscription("new").getTarget().size());
    }

    @Test
    void createSubscription_autoIdAssigned_whenNullOrBlank() throws IOException {
        ObjectMapper real = new ObjectMapper();
        seed(real, new Subscription[] {}); // empty

        SubscriptionFileDAO dao = new SubscriptionFileDAO(dataFile.toString(), real);

        // null id -> should become sub-1
        Subscription created1 = dao.createSubscription(s(null, "Auto1", "1/1", "U", 1.0, 0.5, false));
        assertNotNull(created1);
        assertEquals("sub-1", created1.getId());

        // blank id -> should become sub-2
        Subscription created2 = dao.createSubscription(s("   ", "Auto2", "1/1", "U", 1.0, 0.5, false));
        assertNotNull(created2);
        assertEquals("sub-2", created2.getId());
    }

    @Test
    void createSubscription_numericId_normalizesToPrefixed() throws IOException {
        ObjectMapper real = new ObjectMapper();
        seed(real, new Subscription[] {}); // empty

        SubscriptionFileDAO dao = new SubscriptionFileDAO(dataFile.toString(), real);

        Subscription created = dao.createSubscription(s("123", "NumOnly", "1/1", "U", 1.0, 0.5, false));
        assertNotNull(created);
        assertEquals("sub-123", created.getId());
        assertNotNull(dao.getSubscription("sub-123"));
    }

    @Test
    void createSubscription_conflict_returnsNull() throws IOException {
        ObjectMapper real = new ObjectMapper();
        seed(real, new Subscription[] { s("dup", "Existing", "10/5", "U", 5.0, 2.0, false, "A") });

        SubscriptionFileDAO dao = new SubscriptionFileDAO(dataFile.toString(), real);

        Subscription conflict = s("dup", "Other Name", "20/5", "U", 10.0, 5.0, true);
        assertNull(dao.createSubscription(conflict));
    }

    @Test
    void createSubscription_saveIOException_bubbles() throws IOException {
        ObjectMapper mapper = mock(ObjectMapper.class);
        ObjectWriter writer = mock(ObjectWriter.class);
        File f = dataFile.toFile();

        // constructor path: read existing JSON -> []
        when(mapper.readValue(eq(f), eq(Subscription[].class))).thenReturn(new Subscription[0]);

        // save() path: writerWithDefaultPrettyPrinter().writeValue(...) throws
        when(mapper.writerWithDefaultPrettyPrinter()).thenReturn(writer);
        doThrow(new IOException("boom")).when(writer).writeValue(eq(f), any(Subscription[].class));

        SubscriptionFileDAO dao = new SubscriptionFileDAO(dataFile.toString(), mapper);

        assertThrows(IOException.class,
            () -> dao.createSubscription(
                new Subscription(null, "X", null, "1/1", "U", 1.0, 0.5, false)
            )
        );
    }

    @Test
    void updateSubscription_existing_updatesAndPersists() throws IOException {
        ObjectMapper real = new ObjectMapper();
        seed(real, new Subscription[] {
                s("id", "Old Name", "50/10", "U", 20.0, 10.0, false, "Students")
        });

        SubscriptionFileDAO dao = new SubscriptionFileDAO(dataFile.toString(), real);

        Subscription updated = s("id", "New Name", "100/20", "Unlimited", 35.0, 12.0, true, "Students", "Seniors");
        Subscription out = dao.updateSubscription(updated);

        assertNotNull(out);
        assertEquals("New Name", dao.getSubscription("id").getName());

        SubscriptionFileDAO reloaded = new SubscriptionFileDAO(dataFile.toString(), real);
        assertEquals("New Name", reloaded.getSubscription("id").getName());
        assertEquals("100/20", reloaded.getSubscription("id").getDownUpMbps());
        assertEquals(2, reloaded.getSubscription("id").getTarget().size());
        assertEquals(35.0, reloaded.getSubscription("id").getMonthlyPriceUsd());
        assertTrue(reloaded.getSubscription("id").getTenPercentBundleEnhancement());
    }

    @Test
    void updateSubscription_nonexistent_returnsNull() throws IOException {
        ObjectMapper real = new ObjectMapper();
        seed(real, new Subscription[]{}); // empty

        SubscriptionFileDAO dao = new SubscriptionFileDAO(dataFile.toString(), real);

        assertNull(dao.updateSubscription(s("nope", "Nope", "1/1", "U", 1.0, 0.5, false)));
    }

    @Test
    void updateSubscription_saveIOException_bubbles() throws IOException {
        ObjectMapper mapper = mock(ObjectMapper.class);
        ObjectWriter writer = mock(ObjectWriter.class);
        File f = dataFile.toFile();

        Subscription existing = new Subscription("id", "N", null, "10/2", "U", 10.0, 5.0, false);
        when(mapper.readValue(eq(f), eq(Subscription[].class))).thenReturn(new Subscription[]{ existing });

        when(mapper.writerWithDefaultPrettyPrinter()).thenReturn(writer);
        doThrow(new IOException("fail-save")).when(writer).writeValue(eq(f), any(Subscription[].class));

        SubscriptionFileDAO dao = new SubscriptionFileDAO(dataFile.toString(), mapper);

        assertThrows(IOException.class,
            () -> dao.updateSubscription(
                new Subscription("id", "Updated", null, "20/5", "Unlimited", 15.0, 6.0, true)
            )
        );
    }

    @Test
    void deleteSubscription_existing_true_andPersists() throws IOException {
        ObjectMapper real = new ObjectMapper();
        seed(real, new Subscription[] {
                s("A", "Alpha", "10/2", "U", 10.0, 5.0, false),
                s("B", "Beta", "20/5", "U", 20.0, 10.0, true)
        });

        SubscriptionFileDAO dao = new SubscriptionFileDAO(dataFile.toString(), real);

        assertTrue(dao.deleteSubscription("A"));
        assertNull(dao.getSubscription("A"));
        assertNotNull(dao.getSubscription("B"));

        SubscriptionFileDAO reloaded = new SubscriptionFileDAO(dataFile.toString(), real);
        assertNull(reloaded.getSubscription("A"));
        assertNotNull(reloaded.getSubscription("B"));
    }

    @Test
    void deleteSubscription_nonexistent_false() throws IOException {
        ObjectMapper real = new ObjectMapper();
        seed(real, new Subscription[] { s("Only", "Only One", "10/2", "U", 10.0, 5.0, false) });

        SubscriptionFileDAO dao = new SubscriptionFileDAO(dataFile.toString(), real);

        assertFalse(dao.deleteSubscription("Nope"));
    }

    @Test
    void deleteSubscription_saveIOException_bubbles() throws IOException {
        ObjectMapper mapper = mock(ObjectMapper.class);
        ObjectWriter writer = mock(ObjectWriter.class);
        File f = dataFile.toFile();

        Subscription existing = new Subscription("A", "Alpha", null, "10/2", "U", 10.0, 5.0, false);
        when(mapper.readValue(eq(f), eq(Subscription[].class))).thenReturn(new Subscription[]{ existing });

        when(mapper.writerWithDefaultPrettyPrinter()).thenReturn(writer);
        doThrow(new IOException("boom")).when(writer).writeValue(eq(f), any(Subscription[].class));

        SubscriptionFileDAO dao = new SubscriptionFileDAO(dataFile.toString(), mapper);

        assertThrows(IOException.class, () -> dao.deleteSubscription("A"));
    }

    @Test
    void load_setsNextNumericId_fromExisting_subIds_thenAutoIncrements() throws IOException {
        ObjectMapper real = new ObjectMapper();
        // Existing IDs include sub-5 and sub-9; next should be sub-10
        seed(real, new Subscription[] {
                s("sub-5", "S5", "1/1", "U", 1.0, 0.5, false),
                s("custom", "Custom", "1/1", "U", 1.0, 0.5, false),
                s("sub-9", "S9", "1/1", "U", 1.0, 0.5, false)
        });

        SubscriptionFileDAO dao = new SubscriptionFileDAO(dataFile.toString(), real);

        Subscription created = dao.createSubscription(s(null, "AutoAfter9", "1/1", "U", 1.0, 0.5, false));
        assertEquals("sub-10", created.getId());
    }
}