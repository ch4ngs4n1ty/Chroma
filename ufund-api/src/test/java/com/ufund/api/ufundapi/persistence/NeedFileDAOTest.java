package com.ufund.api.ufundapi.persistence;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ufund.api.ufundapi.model.Need;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

@Tag("Persistence-tier")
public class NeedFileDAOTest {

    @TempDir
    Path tmp;

    private Path dataFile;

    @BeforeEach
    void setupFile() throws IOException {
        dataFile = tmp.resolve("needs.json");
        Files.writeString(dataFile, "[]");
    }

    private void seed(ObjectMapper mapper, Need[] items) throws IOException {
        mapper.writeValue(dataFile.toFile(), items);
    }

    @Test
    void load_readsFileIntoMap() throws IOException {
        ObjectMapper real = new ObjectMapper();
        Need[] seed = {
                new Need("Router", 49.0, 10, 100, "hardware"),
                new Need("Cable", 9.5, 200, 500, "accessory")
        };
        seed(real, seed);
        NeedFileDAO dao = new NeedFileDAO(dataFile.toString(), real);

        Need[] all = dao.getNeeds();
        assertEquals(2, all.length);
        assertNotNull(dao.getNeed("Router"));
        assertEquals("accessory", dao.getNeed("Cable").getType());
    }

    @Test
    void getNeeds_returnsAll() throws IOException {
        ObjectMapper real = new ObjectMapper();
        seed(real, new Need[]{
                new Need("A", 1, 1, 2, "t"),
                new Need("B", 2, 2, 3, "t"),
                new Need("C", 3, 3, 4, "t")
        });
        NeedFileDAO dao = new NeedFileDAO(dataFile.toString(), real);

        Need[] all = dao.getNeeds();
        assertEquals(3, all.length);
    }

    @Test
    void findNeeds_filtersBySubstring_orAllWhenNull() throws IOException {
        ObjectMapper real = new ObjectMapper();
        seed(real, new Need[]{
                new Need("Modem", 79, 5, 20, "hardware"),
                new Need("Fiber Patch Cable", 2.5, 50, 200, "accessory"),
                new Need("Wi-Fi Router", 49, 12, 100, "hardware")
        });
        NeedFileDAO dao = new NeedFileDAO(dataFile.toString(), real);

        assertEquals(3, dao.findNeeds(null).length);
        assertEquals(1, dao.findNeeds("Patch").length);
        assertEquals("Fiber Patch Cable", dao.findNeeds("Patch")[0].getName());
        assertEquals(0, dao.findNeeds("zzz").length);
    }

    @Test
    void getNeed_byName_andNotFound() throws IOException {
        ObjectMapper real = new ObjectMapper();
        seed(real, new Need[]{
                new Need("Router", 49, 10, 100, "hardware")
        });
        NeedFileDAO dao = new NeedFileDAO(dataFile.toString(), real);

        assertNotNull(dao.getNeed("Router"));
        assertNull(dao.getNeed("Nope"));
    }

    @Test
    void createNeed_insertsAndPersists() throws IOException {
        ObjectMapper real = new ObjectMapper();
        seed(real, new Need[]{
                new Need("Router", 49, 10, 100, "hardware")
        });
        NeedFileDAO dao = new NeedFileDAO(dataFile.toString(), real);

        Need toCreate = new Need("Switch", 79, 3, 10, "hardware");
        Need created = dao.createNeed(toCreate);

        assertNotNull(created);
        assertEquals("Switch", created.getName());
        assertNotNull(dao.getNeed("Switch"));

        NeedFileDAO reloaded = new NeedFileDAO(dataFile.toString(), real);
        assertNotNull(reloaded.getNeed("Switch"));
        assertEquals(79, reloaded.getNeed("Switch").getCost(), 0.0001);
    }

    @Test
    void createNeed_saveIOException_bubbles() throws IOException {
        ObjectMapper mapper = mock(ObjectMapper.class);
        File f = dataFile.toFile();

        when(mapper.readValue(eq(f), eq(Need[].class))).thenReturn(new Need[0]);
        doThrow(new IOException("boom")).when(mapper).writeValue(eq(f), any(Need[].class));

        NeedFileDAO dao = new NeedFileDAO(dataFile.toString(), mapper);
        assertThrows(IOException.class,
                () -> dao.createNeed(new Need("X", 1, 1, 1, "t")));
    }

    @Test
    void updateNeed_existing_updatesAndPersists() throws IOException {
        ObjectMapper real = new ObjectMapper();
        seed(real, new Need[]{
                new Need("Router", 49, 10, 100, "hardware")
        });
        NeedFileDAO dao = new NeedFileDAO(dataFile.toString(), real);

        Need updated = new Need("Router", 59, 8, 90, "hardware");
        Need out = dao.updateNeed(updated);
        assertNotNull(out);
        assertEquals(59, dao.getNeed("Router").getCost(), 0.0001);

        NeedFileDAO reloaded = new NeedFileDAO(dataFile.toString(), real);
        assertEquals(59, reloaded.getNeed("Router").getCost(), 0.0001);
    }

    @Test
    void updateNeed_nonexistent_returnsNull() throws IOException {
        ObjectMapper real = new ObjectMapper();
        seed(real, new Need[]{});
        NeedFileDAO dao = new NeedFileDAO(dataFile.toString(), real);

        assertNull(dao.updateNeed(new Need("Nope", 1, 1, 1, "t")));
    }

    @Test
    void updateNeed_saveIOException_bubbles() throws IOException {
        ObjectMapper mapper = mock(ObjectMapper.class);
        File f = dataFile.toFile();
        Need[] seed = new Need[]{ new Need("Router", 49, 10, 100, "hardware") };

        when(mapper.readValue(eq(f), eq(Need[].class))).thenReturn(seed);
        // first write may succeed (constructor never writes), fail on update
        doNothing().when(mapper).writeValue(eq(f), any(Need[].class));
        NeedFileDAO dao = new NeedFileDAO(dataFile.toString(), mapper);

        doThrow(new IOException("fail-save")).when(mapper).writeValue(eq(f), any(Need[].class));
        assertThrows(IOException.class,
                () -> dao.updateNeed(new Need("Router", 59, 8, 90, "hardware")));
    }

    @Test
    void deleteNeed_existing_true_andPersists() throws IOException {
        ObjectMapper real = new ObjectMapper();
        seed(real, new Need[]{
                new Need("A", 1, 1, 2, "t"),
                new Need("B", 2, 2, 3, "t")
        });
        NeedFileDAO dao = new NeedFileDAO(dataFile.toString(), real);

        assertTrue(dao.deleteNeed("A"));
        assertNull(dao.getNeed("A"));
        assertNotNull(dao.getNeed("B"));

        NeedFileDAO reloaded = new NeedFileDAO(dataFile.toString(), real);
        assertNull(reloaded.getNeed("A"));
        assertNotNull(reloaded.getNeed("B"));
    }

    @Test
    void deleteNeed_nonexistent_false() throws IOException {
        ObjectMapper real = new ObjectMapper();
        seed(real, new Need[]{ new Need("Only", 1, 1, 1, "t") });
        NeedFileDAO dao = new NeedFileDAO(dataFile.toString(), real);

        assertFalse(dao.deleteNeed("Nope"));
    }

    @Test
    void deleteNeed_saveIOException_bubbles() throws IOException {
        ObjectMapper mapper = mock(ObjectMapper.class);
        File f = dataFile.toFile();
        Need[] seed = new Need[]{ new Need("A", 1, 1, 1, "t") };

        when(mapper.readValue(eq(f), eq(Need[].class))).thenReturn(seed);
        NeedFileDAO dao = new NeedFileDAO(dataFile.toString(), mapper);

        doThrow(new IOException("boom")).when(mapper).writeValue(eq(f), any(Need[].class));
        assertThrows(IOException.class, () -> dao.deleteNeed("A"));
    }

    @Test
    void modifyNeedQuantity_existing_incrementsAndPersists() throws IOException {
        ObjectMapper real = new ObjectMapper();
        seed(real, new Need[]{ new Need("Router", 49, 10, 100, "hardware") });
        NeedFileDAO dao = new NeedFileDAO(dataFile.toString(), real);

        dao.modifyNeedQuantity("Router", 5);
        assertEquals(15, dao.getNeed("Router").getCurrentQuantity());

        NeedFileDAO reloaded = new NeedFileDAO(dataFile.toString(), real);
        assertEquals(15, reloaded.getNeed("Router").getCurrentQuantity());
    }

    @Test
    void modifyNeedQuantity_nonexistent_noop() throws IOException {
        ObjectMapper real = new ObjectMapper();
        seed(real, new Need[]{});
        NeedFileDAO dao = new NeedFileDAO(dataFile.toString(), real);

        dao.modifyNeedQuantity("Ghost", 5);
        assertNull(dao.getNeed("Ghost"));
        assertEquals(0, dao.getNeeds().length);
    }
}
