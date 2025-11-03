package com.ufund.api.ufundapi.persistence;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ufund.api.ufundapi.model.Bundle;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

@Tag("Persistence-tier")
public class BundleFileDAOTest {

    @TempDir
    Path tmp;

    private Path dataFile;

    @BeforeEach
    void setupFile() throws IOException {
        dataFile = tmp.resolve("bundles.json");
        Files.writeString(dataFile, "[]");
    }

    private void seed(ObjectMapper mapper, Bundle[] items) throws IOException {
        mapper.writeValue(dataFile.toFile(), items);
    }

    private Bundle b(String id, String name) {
        return new Bundle(id, name, "desc-" + id, Arrays.asList("A", "B"), 12.34);
    }

    @Test
    void load_readsFileIntoMap() throws IOException {
        ObjectMapper real = new ObjectMapper();
        Bundle[] seed = new Bundle[] {
                new Bundle("starter", "Starter", "basic", Arrays.asList("Router"), 49.0),
                new Bundle("netkit", "Networking Kit", "full", Arrays.asList("Switch", "Cable"), 99.0)
        };
        seed(real, seed);

        BundleFileDAO dao = new BundleFileDAO(dataFile.toString(), real);

        Bundle[] all = dao.getBundles();
        assertEquals(2, all.length);
        assertNotNull(dao.getBundle("starter"));
        assertEquals("Networking Kit", dao.getBundle("netkit").getName());
    }

    @Test
    void getBundles_returnsAll() throws IOException {
        ObjectMapper real = new ObjectMapper();
        seed(real, new Bundle[]{
                b("A", "Alpha"),
                b("B", "Beta"),
                b("C", "Charlie")
        });

        BundleFileDAO dao = new BundleFileDAO(dataFile.toString(), real);

        assertEquals(3, dao.getBundles().length);
    }

    @Test
    void findBundles_filtersBySubstring_orAllWhenNull() throws IOException {
        ObjectMapper real = new ObjectMapper();
        seed(real, new Bundle[]{
                new Bundle("1", "Starter Pack", "d", Arrays.asList(), 10.0),
                new Bundle("2", "Patch Cables", "d", Arrays.asList(), 20.0),
                new Bundle("3", "Wi-Fi Starter", "d", Arrays.asList(), 30.0)
        });

        BundleFileDAO dao = new BundleFileDAO(dataFile.toString(), real);

        assertEquals(3, dao.findBundles(null).length);
        assertEquals(2, dao.findBundles("starter").length); // case-insensitive
        assertEquals("Patch Cables", dao.findBundles("patch")[0].getName());
        assertEquals(0, dao.findBundles("zzz").length);
    }

    @Test
    void getBundle_byId_andNotFound() throws IOException {
        ObjectMapper real = new ObjectMapper();
        seed(real, new Bundle[]{
                b("id-1", "One")
        });

        BundleFileDAO dao = new BundleFileDAO(dataFile.toString(), real);

        assertNotNull(dao.getBundle("id-1"));
        assertNull(dao.getBundle("missing"));
    }

    @Test
    void createBundle_insertsAndPersists() throws IOException {
        ObjectMapper real = new ObjectMapper();
        seed(real, new Bundle[]{ b("base", "Base") });
        BundleFileDAO dao = new BundleFileDAO(dataFile.toString(), real);

        Bundle toCreate = new Bundle("new", "New Bundle", "d", Arrays.asList("X"), 1.0);
        Bundle created = dao.createBundle(toCreate);

        assertNotNull(created);
        assertEquals("new", created.getId());
        assertNotNull(dao.getBundle("new"));

        // reload to verify persistence
        BundleFileDAO reloaded = new BundleFileDAO(dataFile.toString(), real);
        assertNotNull(reloaded.getBundle("new"));
        assertEquals("New Bundle", reloaded.getBundle("new").getName());
    }

    @Test
    void createBundle_conflict_returnsNull() throws IOException {
        ObjectMapper real = new ObjectMapper();
        seed(real, new Bundle[]{ b("dup", "Existing") });
        BundleFileDAO dao = new BundleFileDAO(dataFile.toString(), real);

        Bundle conflict = new Bundle("dup", "Other Name", "d", Arrays.asList(), 2.0);
        assertNull(dao.createBundle(conflict));
    }

    @Test
    void createBundle_saveIOException_bubbles() throws IOException {
        ObjectMapper mapper = mock(ObjectMapper.class);
        File f = dataFile.toFile();

        // existing file has "[]", so constructor should read value (not write)
        when(mapper.readValue(eq(f), eq(Bundle[].class))).thenReturn(new Bundle[0]);
        BundleFileDAO dao = new BundleFileDAO(dataFile.toString(), mapper);

        // now fail on the save() triggered by create
        doThrow(new IOException("boom")).when(mapper).writeValue(eq(f), any(Bundle[].class));

        assertThrows(IOException.class,
                () -> dao.createBundle(b("x", "X")));
    }

    @Test
    void updateBundle_existing_updatesAndPersists() throws IOException {
        ObjectMapper real = new ObjectMapper();
        seed(real, new Bundle[]{ new Bundle("id", "Old Name", "old", Arrays.asList("A"), 5.0) });
        BundleFileDAO dao = new BundleFileDAO(dataFile.toString(), real);

        Bundle updated = new Bundle("id", "New Name", "new desc", Arrays.asList("A","B"), 15.0);
        Bundle out = dao.updateBundle(updated);

        assertNotNull(out);
        assertEquals("New Name", dao.getBundle("id").getName());

        BundleFileDAO reloaded = new BundleFileDAO(dataFile.toString(), real);
        assertEquals("New Name", reloaded.getBundle("id").getName());
        assertEquals(2, reloaded.getBundle("id").getNeedNames().size());
    }

    @Test
    void updateBundle_nonexistent_returnsNull() throws IOException {
        ObjectMapper real = new ObjectMapper();
        seed(real, new Bundle[]{}); // empty
        BundleFileDAO dao = new BundleFileDAO(dataFile.toString(), real);

        assertNull(dao.updateBundle(b("nope", "Nope")));
    }

    @Test
    void updateBundle_saveIOException_bubbles() throws IOException {
        ObjectMapper mapper = mock(ObjectMapper.class);
        File f = dataFile.toFile();
        Bundle[] seed = new Bundle[]{ new Bundle("id", "N", "d", Arrays.asList(), 1.0) };

        when(mapper.readValue(eq(f), eq(Bundle[].class))).thenReturn(seed);
        // construct DAO (constructor just reads)
        BundleFileDAO dao = new BundleFileDAO(dataFile.toString(), mapper);

        doThrow(new IOException("fail-save")).when(mapper).writeValue(eq(f), any(Bundle[].class));
        assertThrows(IOException.class,
                () -> dao.updateBundle(new Bundle("id", "Updated", "d2", Arrays.asList(), 2.0)));
    }

    @Test
    void deleteBundle_existing_true_andPersists() throws IOException {
        ObjectMapper real = new ObjectMapper();
        seed(real, new Bundle[]{ b("A", "Alpha"), b("B", "Beta") });
        BundleFileDAO dao = new BundleFileDAO(dataFile.toString(), real);

        assertTrue(dao.deleteBundle("A"));
        assertNull(dao.getBundle("A"));
        assertNotNull(dao.getBundle("B"));

        BundleFileDAO reloaded = new BundleFileDAO(dataFile.toString(), real);
        assertNull(reloaded.getBundle("A"));
        assertNotNull(reloaded.getBundle("B"));
    }

    @Test
    void deleteBundle_nonexistent_false() throws IOException {
        ObjectMapper real = new ObjectMapper();
        seed(real, new Bundle[]{ b("Only", "Only One") });
        BundleFileDAO dao = new BundleFileDAO(dataFile.toString(), real);

        assertFalse(dao.deleteBundle("Nope"));
    }

    @Test
    void deleteBundle_saveIOException_bubbles() throws IOException {
        ObjectMapper mapper = mock(ObjectMapper.class);
        File f = dataFile.toFile();
        Bundle[] seed = new Bundle[]{ b("A", "Alpha") };

        when(mapper.readValue(eq(f), eq(Bundle[].class))).thenReturn(seed);
        BundleFileDAO dao = new BundleFileDAO(dataFile.toString(), mapper);

        doThrow(new IOException("boom")).when(mapper).writeValue(eq(f), any(Bundle[].class));
        assertThrows(IOException.class, () -> dao.deleteBundle("A"));
    }
}
