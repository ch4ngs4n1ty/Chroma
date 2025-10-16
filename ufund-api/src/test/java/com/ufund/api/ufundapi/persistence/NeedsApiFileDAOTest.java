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
}
