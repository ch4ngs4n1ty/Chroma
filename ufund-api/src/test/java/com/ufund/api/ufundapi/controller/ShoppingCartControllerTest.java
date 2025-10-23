package com.ufund.api.ufundapi.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.doThrow;


import java.io.IOException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.ufund.api.ufundapi.model.ShoppingCart;
import com.ufund.api.ufundapi.model.Need;
import com.ufund.api.ufundapi.model.User;
import com.ufund.api.ufundapi.persistence.ShoppingCartDAO;
import com.ufund.api.ufundapi.persistence.NeedDAO;

public class ShoppingCartControllerTest {
    private ShoppingCartController cartController;
    private NeedController needController;
    private ShoppingCartDAO mockCartDAO;
    private NeedDAO mockNeedDAO;

 
    /**
     * Before each test, create a new NeedController object and inject
     * a mock Need DAO
     * @throws IOException
     */
    @BeforeEach
    public void setupNeedController() throws IOException {
        mockCartDAO = mock(ShoppingCartDAO.class);
        mockNeedDAO = mock(NeedDAO.class);
        cartController = new ShoppingCartController(mockCartDAO, mockNeedDAO);
    }

    @Test
    public void testgetShoppingCart() throws IOException{
        String username = "_AbelGirma";
        ShoppingCart cart = new ShoppingCart();
        when(mockCartDAO.getShoppingCart(username)).thenReturn(cart);
        ResponseEntity<ShoppingCart> response = cartController.getShoppingCart(username);
        assertEquals(HttpStatus.OK, response.getStatusCode());

    }
    @Test
    public void testgetShoppingCartHandleException() throws IOException{
        String username = "_AbelGirma";
        doThrow(new IOException()).when(mockCartDAO).getShoppingCart(username);
        ResponseEntity<ShoppingCart> response = cartController.getShoppingCart(username);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    }

    @Test
    public void testaddItemToCart() throws IOException{
        String name = "Trashcans";
        Need need = new Need("Trashcans", 6.78, 22, 30, "Household");
        when(mockNeedDAO.getNeed(name)).thenReturn(need);
        ResponseEntity<ShoppingCart> response = cartController.addItemToCart(name, need);
        assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    @Test
    public void testaddItemToCartNotFound() throws IOException{
        String name = "Trashcans";
        Need need = new Need("Trashcans", 6.78, 22, 30, "Household");
        when(mockNeedDAO.getNeed(name)).thenReturn(null);
        ResponseEntity<ShoppingCart> response = cartController.addItemToCart(name, need);
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    // @Test 
    // public void testaddItemToCartHandleException() throws IOException{
    //     String usernameString = "_AbelGirma";
    //     Need need = new Need("Trashcans", 6.78, 22, 30, "Household");       
    //     doThrow(new IOException()).when(mockCartDAO).addItemToShoppingCart(usernameString, need);
    //     ResponseEntity<ShoppingCart> response = cartController.addItemToCart(usernameString, need);
    //     assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    // }

    @Test 
    public void testdeleteItemToCart() throws IOException{
        String usernameString = "_AbelGirma";
        Need need = new Need("Trashcans", 6.78, 22, 30, "Household");    
        ShoppingCart cart = new ShoppingCart();
        when(mockCartDAO.deleteItemFromShoppingCart(usernameString, need)).thenReturn(cart);
        ResponseEntity<ShoppingCart> response = cartController.deleteItemToCart(usernameString, need);
        assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    @Test 
    public void testdeleteItemToCartHandleException() throws IOException{
        String usernameString = "_AbelGirma";
        Need need = new Need("Trashcans", 6.78, 22, 30, "Household");    
        doThrow(new IOException()).when(mockCartDAO).deleteItemFromShoppingCart(usernameString, need);
        ResponseEntity<ShoppingCart> response = cartController.deleteItemToCart(usernameString, need);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    }

    @Test
    public void testcheckout() throws IOException{
        String usernameString = "_AbelGirma";
        ShoppingCart cart = new ShoppingCart();
        when(mockCartDAO.getShoppingCart(usernameString)).thenReturn(cart);
        ResponseEntity<ShoppingCart> response = cartController.checkout(usernameString);
        assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    @Test
    public void testcheckoutHandleException() throws IOException{
        String usernameString = "_AbelGirma";
        doThrow(new IOException()).when(mockCartDAO).getShoppingCart(usernameString);
        ResponseEntity<ShoppingCart> response = cartController.checkout(usernameString);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    }

    @Test
    public void testincrementItem() throws IOException{
        String usernameString = "_AbelGirma";
        Need need = new Need("Trashcans", 6.78, 22, 30, "Household");  
        ShoppingCart cart = new ShoppingCart();
        when(mockCartDAO.incrementItemInShoppingCart(usernameString, need)).thenReturn(cart);
        ResponseEntity<ShoppingCart> response = cartController.incrementItem(usernameString, need);
        assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    @Test
    public void testincrementItemHandleException() throws IOException{
        String usernameString = "_AbelGirma";
        Need need = new Need("Trashcans", 6.78, 22, 30, "Household");
        doThrow(new IOException()).when(mockCartDAO).incrementItemInShoppingCart(usernameString, need);
        ResponseEntity<ShoppingCart> response = cartController.incrementItem(usernameString, need);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    }
    

    @Test
    public void testdecrementItem() throws IOException{
        String usernameString = "_AbelGirma";
        Need need = new Need("Trashcans", 6.78, 22, 30, "Household");  
        ShoppingCart cart = new ShoppingCart();
        when(mockCartDAO.decrementItemInShoppingCart(usernameString, need)).thenReturn(cart);
        ResponseEntity<ShoppingCart> response = cartController.decrementItem(usernameString, need);
        assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    @Test
    public void testdecrementItemHandleException() throws IOException{
        String usernameString = "_AbelGirma";
        Need need = new Need("Trashcans", 6.78, 22, 30, "Household");
        doThrow(new IOException()).when(mockCartDAO).decrementItemInShoppingCart(usernameString, need);
        ResponseEntity<ShoppingCart> response = cartController.decrementItem(usernameString, need);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    }
}