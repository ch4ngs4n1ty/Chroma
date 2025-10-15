package com.ufund.api.ufundapi.persistence;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.ObjectWriter;
import com.ufund.api.ufundapi.model.UFund;
import org.junit.jupiter.api.*;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.*;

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
}
