package com.ufund.api.ufundapi.persistence;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.ObjectWriter;
import com.ufund.api.ufundapi.model.UFund;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.*;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;


/**
 * Unit tests for the UFundApiFileDAO class.
 *
 * These tests cover loading, searching, creating, updating, and deleting
 * UFund subscription objects from disk. They validate both normal persistence
 * behavior and error-handling scenarios such as failed writes or read errors.
 */
@Tag("Persistence-tier")
public class UFundApiFileDAOTest {
    private static final Path DATA_FILE = Paths.get("test-subscriptions.json");

    private ObjectMapper mockMapper;
    private UFund[] seed;
    private UFundApiFileDAO dao;
    @TempDir
    Path tmpDir;

     /**
     * Sets up a temporary file and seeds test subscriptions.
     * Stubs ObjectMapper to return a predefined array of UFunds.
     */
    @BeforeEach
    void setup() throws Exception {
        // Ensure file exists & is non-empty so DAO chooses filesystem branch.
        Files.writeString(DATA_FILE, "[]");

        mockMapper = mock(ObjectMapper.class);

        seed = new UFund[] {
                make("sub-100", "Chroma Basic"),
                make("sub-200", "Student Plus"),
                make("sub-300", "Community Family")
        };

        // DAO.load() reads via InputStream, so stub that overload:
        when(mockMapper.readValue(any(InputStream.class), eq(UFund[].class))).thenReturn(seed);
        
        ObjectWriter writer = mock(ObjectWriter.class);
        when(mockMapper.writerWithDefaultPrettyPrinter()).thenReturn(writer);

        dao = new UFundApiFileDAO(DATA_FILE.toString(), mockMapper);
    }


    /**
     * Cleans up the temporary file after each test.
     */
    @AfterEach
    void cleanup() throws Exception {
        try { Files.deleteIfExists(DATA_FILE); } catch (Exception ignored) {}
    }

    /**
     * Utility method to create a UFund object with id and name.
     */
    private static UFund make(String id, String name) {
        UFund s = new UFund();
        s.setId(id);
        s.setName(name);
        return s;
    }

    // Happy path 


    /**
     * Tests that getSubscriptions returns all subscriptions loaded from seed data.
     */
    @Test
    void getSubscriptions_returnsAll() {
        UFund[] all = dao.getSubscriptions();
        assertEquals(3, all.length);
        assertEquals("sub-100", all[0].getId());
        assertEquals("Chroma Basic", all[0].getName());
    }

    /**
     * Tests that searchSubscriptions is case-insensitive and that blank or null queries return all subscriptions.
     */
    @Test
    void searchSubscriptions_caseInsensitive_and_blankReturnsAll() {
        UFund[] r1 = dao.searchSubscriptions("student");
        assertEquals(1, r1.length);
        assertEquals("sub-200", r1[0].getId());

        assertEquals(3, dao.searchSubscriptions("").length);
        assertEquals(3, dao.searchSubscriptions(null).length);
    }


    /**
     * Tests retrieving a subscription by id, ensuring found ids return objects and unknown ids return null.
     */
    @Test
    void getSubscription_foundAndNotFound() {
        assertNotNull(dao.getSubscription("sub-300"));
        assertNull(dao.getSubscription("sub-999"));
    }


    /**
     * Tests deleting a subscription, ensuring it is removed and repeated deletes are idempotent.
     */
    @Test
    void deleteSubscription_happyAndIdempotent() throws Exception {
        assertTrue(dao.deleteSubscription("sub-200"));
        assertNull(dao.getSubscription("sub-200"));
        assertEquals(2, dao.getSubscriptions().length);

        assertFalse(dao.deleteSubscription("sub-200")); // already gone
    }


    /**
     * Tests that creating a subscription assigns an id if missing and persists it using ObjectMapper.
     */
    @Test
    void createSubscription_assignsIdWhenMissing_andWrites() throws Exception {
        // Arrange writer to be returned so we can verify writeValue called
        ObjectWriter writer = mock(ObjectWriter.class);
        when(mockMapper.writerWithDefaultPrettyPrinter()).thenReturn(writer);

        UFund created = dao.createSubscription(new UFund()); // no id/name
        assertNotNull(created.getId());
        assertTrue(created.getId().startsWith("sub-"));
        assertEquals(4, dao.getSubscriptions().length);

        // Verify save() wrote to disk
        verify(writer, atLeastOnce()).writeValue(any(OutputStream.class), any(UFund[].class));
    }

    /**
     * If createSubscription is called with an id that already exists,
     * the DAO should generate a new unique id and must not overwrite
     * the existing subscription.
     */
    @Test
    void createSubscription_conflictingId_generatesNew_andPreservesExisting() throws Exception {
        // Arrange: make sure we can verify that save() wrote to disk
        ObjectWriter writer = mock(ObjectWriter.class);
        when(mockMapper.writerWithDefaultPrettyPrinter()).thenReturn(writer);

        // Precondition: "sub-100" exists from seed ("Chroma Basic")
        UFund existing = dao.getSubscription("sub-100");
        assertNotNull(existing);
        assertEquals("Chroma Basic", existing.getName());

        // Act: attempt to create a *new* subscription that reuses "sub-100"
        UFund dup = new UFund();
        dup.setId("sub-100"); // conflicts with existing id
        dup.setName("Should get a new id");
        UFund created = dao.createSubscription(dup);

        // Assert: a new id was generated (not the conflicting one)
        assertNotNull(created.getId());
        assertNotEquals("sub-100", created.getId(), "Conflicting id must be replaced with a new one");
        assertTrue(created.getId().matches("sub-\\d+"));

        // Assert: the newly created sub is persisted and retrievable by its *new* id
        UFund fromDao = dao.getSubscription(created.getId());
        assertNotNull(fromDao);
        assertEquals("Should get a new id", fromDao.getName());

        // Assert: the original "sub-100" entry remains untouched
        UFund stillThere = dao.getSubscription("sub-100");
        assertNotNull(stillThere);
        assertEquals("Chroma Basic", stillThere.getName());

        // Assert: total count increased by one and save() was invoked
        assertEquals(4, dao.getSubscriptions().length);
        verify(writer, atLeastOnce()).writeValue(any(OutputStream.class), any(UFund[].class));
    }



    /**
     * Tests that updating an existing subscription persists the updated data to disk.
     */
    @Test
    void updateSubscription_happyPath_persists() throws Exception {
        ObjectWriter writer = mock(ObjectWriter.class);
        when(mockMapper.writerWithDefaultPrettyPrinter()).thenReturn(writer);

        UFund s = dao.getSubscription("sub-100");
        s.setName("Chroma Basic (Updated)");
        UFund updated = dao.updateSubscription(s);

        assertNotNull(updated);
        assertEquals("Chroma Basic (Updated)", dao.getSubscription("sub-100").getName());
        verify(writer, atLeastOnce()).writeValue(any(OutputStream.class), any(UFund[].class));
    }

    // Error handling / edge cases 


    /**
     * Tests that createSubscription throws when the ObjectMapper fails to write to disk.
     */
    @Test
    void saveException_onCreate_bubblesUp() throws Exception {
        // Fresh DAO with empty list
        when(mockMapper.readValue(any(InputStream.class), eq(UFund[].class)))
                .thenReturn(new UFund[0]);

        ObjectWriter writer = mock(ObjectWriter.class);
        when(mockMapper.writerWithDefaultPrettyPrinter()).thenReturn(writer);
        doThrow(new IOException("boom")).when(writer).writeValue(any(OutputStream.class), any());

        UFundApiFileDAO failingDao = new UFundApiFileDAO(DATA_FILE.toString(), mockMapper);

        IOException ex = assertThrows(IOException.class,
                () -> failingDao.createSubscription(new UFund()));
        assertTrue(ex.getMessage().toLowerCase().contains("boom"));
    }


    /**
     * Tests that updateSubscription returns null when the subscription does not exist,
     * and that no write occurs.
     */
    @Test
    void updateSubscription_notFound_returnsNull_andNoWrite() throws Exception {
        ObjectWriter writer = mock(ObjectWriter.class);
        when(mockMapper.writerWithDefaultPrettyPrinter()).thenReturn(writer);

        UFund ghost = make("sub-999", "Ghost");
        assertNull(dao.updateSubscription(ghost));
        verify(writer, never()).writeValue(any(OutputStream.class), any());
    }


    /**
     * Tests that deleteSubscription returns false for unknown ids
     * and does not attempt to write to disk.
     */
    @Test
    void deleteSubscription_notFound_returnsFalse_andNoWrite() throws Exception {
        ObjectWriter writer = mock(ObjectWriter.class);
        when(mockMapper.writerWithDefaultPrettyPrinter()).thenReturn(writer);

        assertFalse(dao.deleteSubscription("sub-999"));
        verify(writer, never()).writeValue(any(OutputStream.class), any());
    }


    /**
     * Tests that the DAO constructor throws when initial read from the file fails.
     */
    @Test
    void constructor_throws_whenReadFails() throws Exception {
        // Make file exist & non-empty so DAO attempts to read from filesystem
        Files.writeString(DATA_FILE, "seed");

        ObjectMapper bad = mock(ObjectMapper.class);
        when(bad.readValue(any(InputStream.class), eq(UFund[].class)))
                .thenThrow(new IOException("read failed"));

        assertThrows(IOException.class, () -> new UFundApiFileDAO(DATA_FILE.toString(), bad));
    }

    // ---------- load() behavior ----------

    /**
     * When the filesystem file exists and is non-empty, load() should read it and populate the DAO.
     */
    @Test
    void load_fromExistingNonEmptyFile_readsAll() throws Exception {
        ObjectMapper real = new ObjectMapper();

        Path file = tmpDir.resolve("subs.json");
        UFund[] seedData = new UFund[] {
                make("sub-10", "Starter"),
                make("sub-11", "Pro")
        };
        real.writerWithDefaultPrettyPrinter().writeValue(file.toFile(), seedData);

        UFundApiFileDAO fresh = new UFundApiFileDAO(file.toString(), real);
        UFund[] loaded = fresh.getSubscriptions();

        assertEquals(2, loaded.length);
        assertNotNull(fresh.getSubscription("sub-10"));
        assertEquals("Pro", fresh.getSubscription("sub-11").getName());
    }

    /**
     * If some loaded items have blank/null IDs, load() should assign IDs and
     * set the next numeric id strictly higher than any existing numeric suffix.
     */
    @Test
    void load_assignsMissingIds_andAdvancesCounter() throws Exception {
        ObjectMapper real = new ObjectMapper();

        Path file = tmpDir.resolve("advance.json");
        UFund[] seedData = new UFund[] {
                make("sub-5", "Access"),
                make(null,    "Controller (no id)")
        };
        real.writerWithDefaultPrettyPrinter().writeValue(file.toFile(), seedData);

        UFundApiFileDAO fresh = new UFundApiFileDAO(file.toString(), real);

        // Both are present; the null-id entry now has a generated id.
        UFund[] all = fresh.getSubscriptions();
        assertEquals(2, all.length);
        assertNotNull(fresh.getSubscription("sub-5"));

        UFund assigned = Arrays.stream(all)
                .filter(s -> "Controller (no id)".equals(s.getName()))
                .findFirst().orElse(null);
        assertNotNull(assigned);
        assertNotNull(assigned.getId());
        assertTrue(assigned.getId().matches("sub-\\d+"));

        // Creating a new one should yield an id > 5
        UFund created = fresh.createSubscription(new UFund());
        assertTrue(created.getId().matches("sub-(\\d+)"));
        int n = Integer.parseInt(created.getId().substring("sub-".length()));
        assertTrue(n > 5, "Generated id must advance beyond existing maximum suffix");
    }

    /**
     * If neither a file nor a classpath resource exists, load() creates the file and persists an empty array.
     */
    @Test
    void load_createsFileWhenMissing() throws Exception {
        ObjectMapper real = new ObjectMapper();

        Path file = tmpDir.resolve("brand-new").resolve("subs.json");
        assertFalse(Files.exists(file));

        UFundApiFileDAO fresh = new UFundApiFileDAO(file.toString(), real);

        assertEquals(0, fresh.getSubscriptions().length);
        assertTrue(Files.exists(file), "File should be materialized by load/save()");

        String content = Files.readString(file).trim();
        assertTrue(content.startsWith("[") && content.endsWith("]"), "Should persist a JSON array");
    }

    /**
     * If the file exists but is size 0, load() should not attempt to read it and should
     * materialize an empty array (no classpath resource for this temp path).
     */
    @Test
    void load_emptyExistingFile_materializesEmptyArray() throws Exception {
        ObjectMapper real = new ObjectMapper();

        Path file = tmpDir.resolve("empty.json");
        Files.createDirectories(file.getParent());
        Files.write(file, new byte[0]); // size = 0

        UFundApiFileDAO fresh = new UFundApiFileDAO(file.toString(), real);

        assertEquals(0, fresh.getSubscriptions().length);
        assertTrue(Files.size(file) > 0, "Empty JSON array should have been written");
    }

    /**
     * Malformed ids (e.g., "sub-abc") are ignored when computing next id.
     * After load, generated ids should start at 1 if no valid numeric suffix exists.
     */
    @Test
    void load_ignoresMalformedIdsForNextCounter() throws Exception {
        ObjectMapper real = new ObjectMapper();

        Path file = tmpDir.resolve("malformed.json");
        UFund bad = make("sub-abc", "Bad id");
        UFund blank = make("", "Blank id");
        real.writerWithDefaultPrettyPrinter().writeValue(file.toFile(), new UFund[]{ bad, blank });

        UFundApiFileDAO fresh = new UFundApiFileDAO(file.toString(), real);

        UFund created = fresh.createSubscription(new UFund());
        assertTrue(created.getId().matches("sub-(\\d+)"));
        int n = Integer.parseInt(created.getId().substring("sub-".length()));
        assertTrue(n >= 1, "Counter should start from 1 when no valid numeric ids exist");
    }
}
