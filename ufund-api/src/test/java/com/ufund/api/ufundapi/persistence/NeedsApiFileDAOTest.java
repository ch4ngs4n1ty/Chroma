package com.ufund.api.ufundapi.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.ObjectWriter;
import com.ufund.api.ufundapi.model.Need;

/**
 * Unit tests for the NeedsApiFileDAO class.
 * 
 * These tests validate correct persistence and retrieval of Need objects,
 * covering normal usage, persistence with a real ObjectMapper, and
 * error-handling scenarios.
 */
@Tag("Persistence-tier")
public class NeedsApiFileDAOTest {
    @TempDir
    Path tmp;

    private Path dataFile;
    private NeedsApiFileDAO needsFileDAO;
    private Need[] testNeeds;
    private ObjectMapper mockObjectMapper;


    /**
     * Initializes a temporary data file and seeds it with mocked Need objects
     * before each test. Mocks the ObjectMapper to avoid actual file reads.
     */
    @BeforeEach
    public void setupNeedFileDAO() throws IOException {
        dataFile = tmp.resolve("needs.json");

        // Seed file so Files.exists(path) && Files.size(path) > 0 is true,
        // but actual contents are irrelevant because we mock readValue(InputStream,...)
        Files.writeString(dataFile, "[]");

        mockObjectMapper = mock(ObjectMapper.class);

        testNeeds = new Need[3];
        testNeeds[0] = new Need("need-67", "Router power cable");
        testNeeds[1] = new Need("need-68", "Wifi USB adapter");
        testNeeds[2] = new Need("need-69", "Dual-band Mesh Wifi");

        when(mockObjectMapper.readValue(any(InputStream.class), eq(Need[].class))).thenReturn(testNeeds);

        ObjectWriter writer = mock(ObjectWriter.class);
        when(mockObjectMapper.writerWithDefaultPrettyPrinter()).thenReturn(writer);

        needsFileDAO = new NeedsApiFileDAO(dataFile.toString(), mockObjectMapper);
    }

    // ---------- Happy path ----------

    /**
     * Tests that getNeeds returns all needs loaded from the seed data.
     */
    @Test
    public void testGetNeeds() {
        Need[] all = needsFileDAO.getNeeds();
        assertEquals(3, all.length, "Should load 3 needs from seed");
        assertEquals("need-67", all[0].getId());
        assertEquals("Router power cable", all[0].getName());
    }

    /**
     * Tests searching needs by substring (case-insensitive) and that blank or null
     * queries return all results.
     */
    @Test
    public void testSearchNeeds() {
        Need[] usb = needsFileDAO.searchNeeds("usb"); // case-insensitive by impl
        assertEquals(1, usb.length);
        assertEquals("need-68", usb[0].getId());

        // blank or null returns all
        assertEquals(3, needsFileDAO.searchNeeds("").length);
        assertEquals(3, needsFileDAO.searchNeeds(null).length);
    }


    /**
     * Tests retrieving a need by id and that unknown ids return null.
     */
    @Test
    public void testGetNeed() {
        Need n = needsFileDAO.getNeed("need-69");
        assertNotNull(n);
        assertEquals("Dual-band Mesh Wifi", n.getName());
        assertNull(needsFileDAO.getNeed("need-999"), "Unknown id returns null");
    }


    /**
     * Tests deleting a need by id and ensures repeated deletion returns false.
     */
    @Test
    public void testDeleteNeed() throws IOException {
        assertTrue(needsFileDAO.deleteNeed("need-68"));
        assertNull(needsFileDAO.getNeed("need-68"));
        assertEquals(2, needsFileDAO.getNeeds().length);

        // deleting again should be false
        assertFalse(needsFileDAO.deleteNeed("need-68"));
    }

    /**
     * Tests that creating a need persists it to disk when using a real ObjectMapper.
     */
    @Test
    public void testCreateNeed_Persists() throws IOException {
        ObjectMapper real = new ObjectMapper();

        // Seed the file with 0 items explicitly
        real.writerWithDefaultPrettyPrinter().writeValue(dataFile.toFile(), new Need[0]);

        NeedsApiFileDAO dao1 = new NeedsApiFileDAO(dataFile.toString(), real);
        Need created = dao1.createNeed(new Need(null, "5G Hotspot"));

        assertNotNull(created.getId(), "Id should be assigned");
        assertTrue(created.getId().startsWith("need-"));

        // Reload in a fresh DAO to verify data round-trips to disk
        NeedsApiFileDAO dao2 = new NeedsApiFileDAO(dataFile.toString(), real);
        assertNotNull(dao2.getNeed(created.getId()), "Created need should be persisted to disk");
        assertEquals("5G Hotspot", dao2.getNeed(created.getId()).getName());
    }

    /**
     * Tests that updating a need persists its changes to disk when using a real ObjectMapper.
     */
    @Test
    public void testUpdateNeed_Persists() throws IOException {
        ObjectMapper real = new ObjectMapper();

        // Seed with one item
        Need[] seed = new Need[]{ new Need("need-67", "Router power cable") };
        real.writerWithDefaultPrettyPrinter().writeValue(dataFile.toFile(), seed);

        NeedsApiFileDAO dao1 = new NeedsApiFileDAO(dataFile.toString(), real);
        Need existing = dao1.getNeed("need-67");
        existing.setName("Router power cable - 6ft");
        Need updated = dao1.updateNeed(existing);

        assertNotNull(updated);
        assertEquals("Router power cable - 6ft", dao1.getNeed("need-67").getName());

        // Reload to verify persisted update
        NeedsApiFileDAO dao2 = new NeedsApiFileDAO(dataFile.toString(), real);
        assertEquals("Router power cable - 6ft", dao2.getNeed("need-67").getName());
    }

    // Error handling / edge cases 

    /**
     * Tests that createNeed throws an exception if saving to disk fails.
     */
    @Test
    public void testSaveException_onCreate() throws IOException {
        // Fresh file + mapper that throws on save
        Path file = tmp.resolve("boom.json");
        Files.writeString(file, "[]");

        ObjectMapper mapper = mock(ObjectMapper.class);
        // Reads succeed (load())
        when(mapper.readValue(any(InputStream.class), eq(Need[].class)))
                .thenReturn(new Need[0]);
        // Writes fail
        ObjectWriter writer = mock(ObjectWriter.class);
        when(mapper.writerWithDefaultPrettyPrinter()).thenReturn(writer);
        doThrow(new IOException("boom")).when(writer).writeValue(any(OutputStream.class), any());

        NeedsApiFileDAO dao = new NeedsApiFileDAO(file.toString(), mapper);

        IOException ex = assertThrows(IOException.class,
                () -> dao.createNeed(new Need(null, "Will fail on save")));
        assertTrue(ex.getMessage().toLowerCase().contains("boom"));
    }


    /**
     * Tests that getNeed returns null if the id does not exist.
     */
    @Test
    public void testGetNeedNotFound() {
        assertNull(needsFileDAO.getNeed("does-not-exist"));
    }


    /**
     * Tests that deleteNeed returns false when the id does not exist.
     */
    @Test
    public void testDeleteNeedNotFound() throws IOException {
        assertFalse(needsFileDAO.deleteNeed("nope"));
    }


    /**
     * Tests that updateNeed returns null when the id does not exist.
     */
    @Test
    public void testUpdateNeedNotFound() throws IOException {
        Need ghost = new Need("need-999", "Not present");
        assertNull(needsFileDAO.updateNeed(ghost));
    }


    /**
     * Tests that the constructor throws an exception when reading from the file fails.
     */
    @Test
    public void testConstructorException_whenReadFails() throws IOException {
        Path file = tmp.resolve("bad.json");
        Files.writeString(file, "seed"); // exists + non-empty triggers file read path

        ObjectMapper mapper = mock(ObjectMapper.class);
        when(mapper.readValue(any(InputStream.class), eq(Need[].class)))
                .thenThrow(new IOException("read failed"));

        assertThrows(IOException.class, () -> new NeedsApiFileDAO(file.toString(), mapper));
    }

    // ---------- load() behavior ----------

    /**
     * When the filesystem file exists and is non-empty, load() should read it and populate the DAO.
     */
    @Test
    public void testLoad_FromExistingNonEmptyFile() throws IOException {
        ObjectMapper real = new ObjectMapper();

        Need[] seed = new Need[] {
                new Need("need-10", "Switch"),
                new Need("need-11", "Patch cable")
        };
        // Write seed file directly (non-empty)
        real.writerWithDefaultPrettyPrinter().writeValue(dataFile.toFile(), seed);

        NeedsApiFileDAO dao = new NeedsApiFileDAO(dataFile.toString(), real);
        Need[] loaded = dao.getNeeds();

        assertEquals(2, loaded.length, "Should read the two seeded needs from file");
        assertNotNull(dao.getNeed("need-10"));
        assertEquals("Patch cable", dao.getNeed("need-11").getName());
    }

    /**
     * If some loaded items have blank/null IDs, load() should assign IDs and
     * set the next numeric id strictly higher than any existing numeric suffix.
     */
    @Test
    public void testLoad_AssignsMissingIdsAndAdvancesCounter() throws IOException {
        ObjectMapper real = new ObjectMapper();

        // One has a proper id (need-5), one has blank id to force assignment during load
        Need[] seed = new Need[] {
                new Need("need-5", "Access Point"),
                new Need(null, "Controller (no id in file)")
        };
        real.writerWithDefaultPrettyPrinter().writeValue(dataFile.toFile(), seed);

        NeedsApiFileDAO dao = new NeedsApiFileDAO(dataFile.toString(), real);

        // Both should be present, and the previously null id should now be non-null
        Need[] afterLoad = dao.getNeeds();
        assertEquals(2, afterLoad.length);

        Need withId = dao.getNeed("need-5");
        assertNotNull(withId, "Existing id must remain addressable");

        // Find the other (the one that had null id) by name and verify it now has an id
        Need assigned = Arrays.stream(afterLoad).filter(n -> "Controller (no id in file)".equals(n.getName())).findFirst().orElse(null);
        assertNotNull(assigned, "Second item should be present");
        assertNotNull(assigned.getId(), "Missing id should be assigned during load");
        assertTrue(assigned.getId().matches("need-\\d+"), "Assigned id should follow 'need-<num>'");

        // Now create a brand-new Need; its id should be > 5 (max existing numeric suffix)
        Need created = dao.createNeed(new Need(null, "New Thing"));
        assertTrue(created.getId().matches("need-(\\d+)"));
        int k = Integer.parseInt(created.getId().substring("need-".length()));
        assertTrue(k > 5, "Generated id must advance beyond existing maximum suffix");
    }

    /**
     * If neither a file nor a classpath resource exists for the given filename,
     * load() should create the file and persist an empty array.
     */
    @Test
    public void testLoad_CreatesFileWhenMissing() throws IOException {
        ObjectMapper real = new ObjectMapper();

        // Use a file under the temp dir that doesn't exist yet
        Path neverExisted = tmp.resolve("brand-new-folder").resolve("brand-new-needs.json");
        assertFalse(Files.exists(neverExisted));

        NeedsApiFileDAO dao = new NeedsApiFileDAO(neverExisted.toString(), real);

        // DAO should be empty and the file should now exist with an empty array persisted
        assertEquals(0, dao.getNeeds().length);
        assertTrue(Files.exists(neverExisted), "File should be materialized by load/save()");

        String content = Files.readString(neverExisted).trim();
        // Jackson pretty printer will write either "[]\n" or pretty JSON for empty list
        assertTrue(content.startsWith("[") && content.endsWith("]"), "Should persist a JSON array");
    }

    /**
     * If the file exists but is size 0, load() should not try to read it and should
     * fall through to saving an empty array (since no classpath resource matches our temp path).
     */
    @Test
    public void testLoad_EmptyExistingFile_MaterializesEmptyArray() throws IOException {
        ObjectMapper real = new ObjectMapper();

        // Create an empty file (size 0)
        Files.createDirectories(dataFile.getParent());
        Files.write(dataFile, new byte[0]); // size = 0

        NeedsApiFileDAO dao = new NeedsApiFileDAO(dataFile.toString(), real);
        assertEquals(0, dao.getNeeds().length, "No items expected");

        // File should now contain a valid empty JSON array instead of size 0
        long size = Files.size(dataFile);
        assertTrue(size > 0, "Empty array should have been written to the file");
    }

    /**
     * Malformed ids (e.g., "need-abc") are ignored when computing the next id.
     * After load, generated ids should start at 1 if no valid numeric suffixes exist.
     */
    @Test
    public void testLoad_IgnoresMalformedIdsForNextCounter() throws IOException {
        ObjectMapper real = new ObjectMapper();

        Need[] seed = new Need[] {
                new Need("need-abc", "Bad id"),
                new Need("", "Blank id will be assigned on load")
        };
        real.writerWithDefaultPrettyPrinter().writeValue(dataFile.toFile(), seed);

        NeedsApiFileDAO dao = new NeedsApiFileDAO(dataFile.toString(), real);

        // After load, one item got a new valid id; none had valid numeric suffixes originally
        Need created = dao.createNeed(new Need(null, "First legit"));
        assertTrue(created.getId().matches("need-(\\d+)"));
        int n = Integer.parseInt(created.getId().substring("need-".length()));
        assertTrue(n >= 1, "Counter should start from 1 when no valid numeric ids exist");
    }


        // ---------- createNeed id assignment rules ----------

        /**
         * If id is null, createNeed should assign a generated id.
         */
        @Test
        public void testCreateNeed_AssignsId_WhenNull() throws IOException {
            Need created = needsFileDAO.createNeed(new Need(null, "Ethernet coupler"));
            assertNotNull(created.getId(), "Id should be generated when null");
            assertTrue(created.getId().startsWith("need-"));
            // And it should be retrievable by that id
            assertEquals("Ethernet coupler", needsFileDAO.getNeed(created.getId()).getName());
        }

        /**
         * If id is blank, createNeed should assign a generated id.
         */
        @Test
        public void testCreateNeed_AssignsId_WhenBlank() throws IOException {
            Need created = needsFileDAO.createNeed(new Need("   ", "RJ45 Crimper"));
            assertNotNull(created.getId(), "Id should be generated when blank");
            assertTrue(created.getId().startsWith("need-"));
            assertEquals("RJ45 Crimper", needsFileDAO.getNeed(created.getId()).getName());
        }

        /**
         * If id duplicates an existing one, createNeed should generate a new (different) id.
         */
        @Test
        public void testCreateNeed_AssignsNewId_WhenDuplicate() throws IOException {
            // "need-68" exists from setup
            Need created = needsFileDAO.createNeed(new Need("need-68", "Another Wifi USB adapter"));
            assertNotNull(created.getId());
            assertTrue(created.getId().startsWith("need-"));
            assertFalse("need-68".equals(created.getId()), "Duplicate id must be replaced");
            // Original should remain intact
            assertEquals("Wifi USB adapter", needsFileDAO.getNeed("need-68").getName());
            // New one must also exist
            assertEquals("Another Wifi USB adapter", needsFileDAO.getNeed(created.getId()).getName());
        }

        /**
         * If id is provided and unique, createNeed should preserve it (no reassignment).
         */
        @Test
        public void testCreateNeed_PreservesProvidedUniqueId() throws IOException {
            Need withCustomId = new Need("need-777", "LTE Antenna");
            Need created = needsFileDAO.createNeed(withCustomId);
            assertEquals("need-777", created.getId(), "Unique caller-supplied id should be preserved");
            assertNotNull(needsFileDAO.getNeed("need-777"));
            assertEquals("LTE Antenna", needsFileDAO.getNeed("need-777").getName());
        }
}
