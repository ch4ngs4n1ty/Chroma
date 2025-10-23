package com.ufund.api.ufundapi.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.times;

import java.io.IOException;

import com.ufund.api.ufundapi.model.Need;
import com.ufund.api.ufundapi.model.ShoppingCart;
import com.ufund.api.ufundapi.persistence.NeedDAO;
import com.ufund.api.ufundapi.persistence.ShoppingCartDAO;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

public class ShoppingCartControllerTest {
    private ShoppingCartController cartController;
    private ShoppingCartDAO mockCartDAO;
    private NeedDAO mockNeedDAO;

    @BeforeEach
    public void setup() {
        mockCartDAO = mock(ShoppingCartDAO.class);
        mockNeedDAO = mock(NeedDAO.class);
        cartController = new ShoppingCartController(mockCartDAO, mockNeedDAO);
    }

    @Test
    public void testGetShoppingCartOk() throws IOException {
        String username = "alice";
        ShoppingCart cart = new ShoppingCart();
        when(mockCartDAO.getShoppingCart(username)).thenReturn(cart);
        ResponseEntity<ShoppingCart> response = cartController.getShoppingCart(username);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(cart, response.getBody());
    }

    @Test
    public void testGetShoppingCartIOException() throws IOException {
        String username = "alice";
        doThrow(new IOException()).when(mockCartDAO).getShoppingCart(username);
        ResponseEntity<ShoppingCart> response = cartController.getShoppingCart(username);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    }

    @Test
    public void testAddItemToCartOk() throws IOException {
        String username = "bob";
        Need incoming = new Need("Router", 0, 1, 10, "hardware");
        Need global = new Need("Router", 49.0, 0, 10, "hardware");
        ShoppingCart cart = new ShoppingCart();
        when(mockNeedDAO.getNeed("Router")).thenReturn(global);
        when(mockCartDAO.addItemToShoppingCart(username, incoming)).thenReturn(cart);
        ResponseEntity<ShoppingCart> response = cartController.addItemToCart(username, incoming);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(cart, response.getBody());
    }

    @Test
    public void testAddItemToCartNotFound() throws IOException {
        String username = "bob";
        Need incoming = new Need("Router", 0, 1, 10, "hardware");
        when(mockNeedDAO.getNeed("Router")).thenReturn(null);
        ResponseEntity<ShoppingCart> response = cartController.addItemToCart(username, incoming);
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    public void testAddItemToCartNeedLookupIOException() throws IOException {
        String username = "bob";
        Need incoming = new Need("Router", 0, 1, 10, "hardware");
        doThrow(new IOException()).when(mockNeedDAO).getNeed("Router");
        ResponseEntity<ShoppingCart> response = cartController.addItemToCart(username, incoming);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    }

    @Test
    public void testAddItemToCartCartDaoIOException() throws IOException {
        String username = "bob";
        Need incoming = new Need("Router", 0, 1, 10, "hardware");
        Need global = new Need("Router", 49.0, 0, 10, "hardware");
        when(mockNeedDAO.getNeed("Router")).thenReturn(global);
        doThrow(new IOException()).when(mockCartDAO).addItemToShoppingCart(username, incoming);
        ResponseEntity<ShoppingCart> response = cartController.addItemToCart(username, incoming);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    }

    @Test
    public void testDeleteItemFromCartOk() throws IOException {
        String username = "chris";
        Need item = new Need("Cable", 9.0, 1, 100, "accessory");
        ShoppingCart cart = new ShoppingCart();
        when(mockCartDAO.deleteItemFromShoppingCart(username, item)).thenReturn(cart);
        ResponseEntity<ShoppingCart> response = cartController.deleteItemToCart(username, item);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(cart, response.getBody());
    }

    @Test
    public void testDeleteItemFromCartIOException() throws IOException {
        String username = "chris";
        Need item = new Need("Cable", 9.0, 1, 100, "accessory");
        doThrow(new IOException()).when(mockCartDAO).deleteItemFromShoppingCart(username, item);
        ResponseEntity<ShoppingCart> response = cartController.deleteItemToCart(username, item);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    }

    @Test
    public void testCheckoutOkWithItems() throws IOException {
        String username = "dana";
        ShoppingCart cart = new ShoppingCart();
        Need n1 = new Need("Router", 49.0, 2, 10, "hardware");
        Need n2 = new Need("Switch", 79.0, 1, 5, "hardware");
        cart.addItem(n1);
        cart.addItem(n2);
        when(mockCartDAO.getShoppingCart(username)).thenReturn(cart);
        when(mockCartDAO.deleteItemFromShoppingCart(username, n1)).thenReturn(cart);
        when(mockCartDAO.deleteItemFromShoppingCart(username, n2)).thenReturn(cart);
        ResponseEntity<ShoppingCart> response = cartController.checkout(username);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(mockNeedDAO, times(1)).modifyNeedQuantity("Router", 2);
        verify(mockNeedDAO, times(1)).modifyNeedQuantity("Switch", 1);
        verify(mockCartDAO, times(1)).deleteItemFromShoppingCart(username, n1);
        verify(mockCartDAO, times(1)).deleteItemFromShoppingCart(username, n2);
    }

    @Test
    public void testCheckoutIOExceptionOnGetCart() throws IOException {
        String username = "dana";
        doThrow(new IOException()).when(mockCartDAO).getShoppingCart(username);
        ResponseEntity<ShoppingCart> response = cartController.checkout(username);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    }

    @Test
    public void testCheckoutIOExceptionOnModifyQuantity() throws IOException {
        String username = "erin";
        ShoppingCart cart = new ShoppingCart();
        Need n1 = new Need("Router", 49.0, 2, 10, "hardware");
        cart.addItem(n1);
        when(mockCartDAO.getShoppingCart(username)).thenReturn(cart);
        doThrow(new IOException()).when(mockNeedDAO).modifyNeedQuantity("Router", 2);
        ResponseEntity<ShoppingCart> response = cartController.checkout(username);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    }

    @Test
    public void testCheckoutIOExceptionOnDeleteFromCart() throws IOException {
        String username = "frank";
        ShoppingCart cart = new ShoppingCart();
        Need n1 = new Need("Cable", 9.0, 3, 100, "accessory");
        cart.addItem(n1);
        when(mockCartDAO.getShoppingCart(username)).thenReturn(cart);
        doThrow(new IOException()).when(mockCartDAO).deleteItemFromShoppingCart(username, n1);
        ResponseEntity<ShoppingCart> response = cartController.checkout(username);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    }

    @Test
    public void testIncrementItemOk() throws IOException {
        String username = "gina";
        Need item = new Need("Booster", 79.0, 1, 20, "hardware");
        ShoppingCart cart = new ShoppingCart();
        when(mockCartDAO.incrementItemInShoppingCart(username, item)).thenReturn(cart);
        ResponseEntity<ShoppingCart> response = cartController.incrementItem(username, item);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(cart, response.getBody());
    }

    @Test
    public void testIncrementItemIOException() throws IOException {
        String username = "gina";
        Need item = new Need("Booster", 79.0, 1, 20, "hardware");
        doThrow(new IOException()).when(mockCartDAO).incrementItemInShoppingCart(username, item);
        ResponseEntity<ShoppingCart> response = cartController.incrementItem(username, item);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    }

    @Test
    public void testDecrementItemOk() throws IOException {
        String username = "henry";
        Need item = new Need("Modem", 89.0, 1, 15, "hardware");
        ShoppingCart cart = new ShoppingCart();
        when(mockCartDAO.decrementItemInShoppingCart(username, item)).thenReturn(cart);
        ResponseEntity<ShoppingCart> response = cartController.decrementItem(username, item);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(cart, response.getBody());
    }

    @Test
    public void testDecrementItemIOException() throws IOException {
        String username = "henry";
        Need item = new Need("Modem", 89.0, 1, 15, "hardware");
        doThrow(new IOException()).when(mockCartDAO).decrementItemInShoppingCart(username, item);
        ResponseEntity<ShoppingCart> response = cartController.decrementItem(username, item);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    }
}
