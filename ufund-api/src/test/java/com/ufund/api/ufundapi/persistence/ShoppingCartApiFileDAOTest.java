package com.ufund.api.ufundapi.persistence;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.ObjectWriter;
import com.ufund.api.ufundapi.model.Need;
import com.ufund.api.ufundapi.model.ShoppingCart;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

@Tag("Persistence-tier")
public class ShoppingCartApiFileDAOTest {

    @TempDir
    Path tmp;

    private Path dataFile;

    @BeforeEach
    void setupFile() throws IOException {
        dataFile = tmp.resolve("carts.json");
        // ensure directory exists
        Files.createDirectories(dataFile.getParent());
        // start empty so load() takes the "create new {}" path
        Files.write(dataFile, new byte[0]);
    }

    @Test
    void load_emptyFile_createsFileAndEmptyMap() throws IOException {
        ObjectMapper real = new ObjectMapper();

        ShoppingCartApiFileDAO dao = new ShoppingCartApiFileDAO(dataFile.toString(), real);

        ShoppingCart cart = dao.getShoppingCart("alice");
        assertNotNull(cart);
        assertEquals(0, cart.getItemsInShoppingCart().length);

        String content = Files.readString(dataFile).trim();
        assertTrue(content.startsWith("{") && content.endsWith("}"));
    }

    @Test
    void load_existingFile_readsMap() throws IOException {
        ObjectMapper real = new ObjectMapper();

        ShoppingCart seedCart = new ShoppingCart();
        seedCart.addItem(new Need("Router", 49.0, 2, 10, "hardware"));

        var map = new java.util.HashMap<String, ShoppingCart>();
        map.put("alice", seedCart);
        real.writerWithDefaultPrettyPrinter().writeValue(dataFile.toFile(), map);

        ShoppingCartApiFileDAO dao = new ShoppingCartApiFileDAO(dataFile.toString(), real);

        ShoppingCart loaded = dao.getShoppingCart("alice");
        assertEquals(1, loaded.getItemsInShoppingCart().length);
        assertEquals("Router", loaded.getItemsInShoppingCart()[0].getName());
        assertEquals(2, loaded.getItemsInShoppingCart()[0].getCurrentQuantity());
    }

    @Test
    void getShoppingCart_newUser_persistsCart() throws IOException {
        ObjectMapper real = new ObjectMapper();
        ShoppingCartApiFileDAO dao = new ShoppingCartApiFileDAO(dataFile.toString(), real);

        ShoppingCart cart = dao.getShoppingCart("bob");
        assertNotNull(cart);

        ShoppingCartApiFileDAO reloaded = new ShoppingCartApiFileDAO(dataFile.toString(), real);
        assertNotNull(reloaded.getShoppingCart("bob"));
    }

    @Test
    void addItem_newItem_addedWithMinQuantity1_andPersists() throws IOException {
        ObjectMapper real = new ObjectMapper();
        ShoppingCartApiFileDAO dao = new ShoppingCartApiFileDAO(dataFile.toString(), real);

        Need n = new Need("Cable", 9.5, 0, 100, "accessory");
        ShoppingCart after = dao.addItemToShoppingCart("bob", n);

        assertEquals(1, after.getItemsInShoppingCart().length);
        assertEquals("Cable", after.getItemsInShoppingCart()[0].getName());
        assertEquals(1, after.getItemsInShoppingCart()[0].getCurrentQuantity());

        ShoppingCartApiFileDAO reloaded = new ShoppingCartApiFileDAO(dataFile.toString(), real);
        assertEquals(1, reloaded.getShoppingCart("bob").getItemsInShoppingCart().length);
    }

    @Test
    void addItem_existingItem_incrementsQuantity() throws IOException {
        ObjectMapper real = new ObjectMapper();
        ShoppingCartApiFileDAO dao = new ShoppingCartApiFileDAO(dataFile.toString(), real);

        dao.addItemToShoppingCart("bob", new Need("Router", 49, 2, 10, "hardware"));
        dao.addItemToShoppingCart("bob", new Need("Router", 49, 3, 10, "hardware"));

        ShoppingCart cart = dao.getShoppingCart("bob");
        assertEquals(1, cart.getItemsInShoppingCart().length);
        assertEquals(5, cart.getItemsInShoppingCart()[0].getCurrentQuantity());
    }

    @Test
    void deleteItem_removesAndPersists() throws IOException {
        ObjectMapper real = new ObjectMapper();
        ShoppingCartApiFileDAO dao = new ShoppingCartApiFileDAO(dataFile.toString(), real);

        dao.addItemToShoppingCart("sam", new Need("AP", 99, 1, 5, "hardware"));
        assertEquals(1, dao.getShoppingCart("sam").getItemsInShoppingCart().length);

        ShoppingCart after = dao.deleteItemFromShoppingCart("sam", new Need("AP", 99, 1, 5, "hardware"));
        assertEquals(0, after.getItemsInShoppingCart().length);

        ShoppingCartApiFileDAO reloaded = new ShoppingCartApiFileDAO(dataFile.toString(), real);
        assertEquals(0, reloaded.getShoppingCart("sam").getItemsInShoppingCart().length);
    }

    @Test
    void incrementItem_increasesQuantityByOne() throws IOException {
        ObjectMapper real = new ObjectMapper();
        ShoppingCartApiFileDAO dao = new ShoppingCartApiFileDAO(dataFile.toString(), real);

        dao.addItemToShoppingCart("u", new Need("SIM", 1.0, 2, 10, "acc"));
        dao.incrementItemInShoppingCart("u", new Need("SIM", 1.0, 99, 10, "acc"));

        ShoppingCart cart = dao.getShoppingCart("u");
        assertEquals(3, cart.getItemsInShoppingCart()[0].getCurrentQuantity());
    }

    @Test
    void decrementItem_decreasesQuantityAndRemovesAtZero() throws IOException {
        ObjectMapper real = new ObjectMapper();
        ShoppingCartApiFileDAO dao = new ShoppingCartApiFileDAO(dataFile.toString(), real);

        dao.addItemToShoppingCart("u", new Need("Modem", 10.0, 1, 10, "hw"));
        dao.decrementItemInShoppingCart("u", new Need("Modem", 10.0, 1, 10, "hw"));

        ShoppingCart cart = dao.getShoppingCart("u");
        assertEquals(0, cart.getItemsInShoppingCart().length);
    }

   @Test
    void addItem_IOExceptionFromSave_bubbles() throws IOException {
        ObjectMapper mapper = mock(ObjectMapper.class);
        ObjectWriter writer = mock(ObjectWriter.class);

        // Ensure the file exists and is empty so ctor will call save()
        Files.write(dataFile, new byte[0]);

        when(mapper.writerWithDefaultPrettyPrinter()).thenReturn(writer);
        // 1st save (from ctor) succeeds, 2nd save (from addItem) throws
        doNothing()
            .doThrow(new IOException("boom"))
            .when(writer).writeValue(any(OutputStream.class), any());

        ShoppingCartApiFileDAO dao = new ShoppingCartApiFileDAO(dataFile.toString(), mapper);

        Need item = new Need("X", 1, 1, 1, "t");
        assertThrows(IOException.class, () -> dao.addItemToShoppingCart("u", item));
    }

    @Test
    void getShoppingCart_newUser_IOExceptionOnSave_bubbles() throws IOException {
        ObjectMapper mapper = mock(ObjectMapper.class);
        ObjectWriter writer = mock(ObjectWriter.class);

        Files.write(dataFile, new byte[0]);

        when(mapper.writerWithDefaultPrettyPrinter()).thenReturn(writer);
        // 1st save (ctor) succeeds, 2nd save (creating cart for new user) throws
        doNothing()
            .doThrow(new IOException("fail"))
            .when(writer).writeValue(any(OutputStream.class), any());

        ShoppingCartApiFileDAO dao = new ShoppingCartApiFileDAO(dataFile.toString(), mapper);

        assertThrows(IOException.class, () -> dao.getShoppingCart("new-user"));
    }
}