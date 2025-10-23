package com.ufund.api.ufundapi.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.io.IOException;

import com.ufund.api.ufundapi.model.Need;
import com.ufund.api.ufundapi.persistence.NeedDAO;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

@Tag("Controller-tier")
public class NeedControllerTest {
    private NeedController needController;
    private NeedDAO mockNeedDAO;

    @BeforeEach
    public void setupNeedController() throws IOException {
        mockNeedDAO = mock(NeedDAO.class);
        needController = new NeedController(mockNeedDAO);
    }

    @Test
    public void testGetNeed() throws IOException {
        Need need = new Need("Trashcans", 6.78, 22, 30, "Household");
        when(mockNeedDAO.getNeed(need.getName())).thenReturn(need);

        ResponseEntity<Need> response = needController.getNeed(need.getName());

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(need, response.getBody());
    }

    @Test
    public void testGetNeedNotFound() throws Exception {
        String needName = "Toilet Paper";
        when(mockNeedDAO.getNeed(needName)).thenReturn(null);

        ResponseEntity<Need> response = needController.getNeed(needName);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    public void testGetNeedHandleException() throws Exception {
        String name = "Trashcans";
        doThrow(new IOException()).when(mockNeedDAO).getNeed(name);

        ResponseEntity<Need> response = needController.getNeed(name);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    }

    @Test
    public void testGetNeeds() throws IOException {
        Need[] needs = new Need[2];
        needs[0] = new Need("Toilet Paper", 4.99, 24, 30, "Household");
        needs[1] = new Need("Trashcans", 6.78, 22, 30, "Household");
        when(mockNeedDAO.getNeeds()).thenReturn(needs);

        ResponseEntity<Need[]> response = needController.getNeeds();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(needs, response.getBody());
    }

    @Test
    public void testGetNeedsHandleException() throws IOException {
        doThrow(new IOException()).when(mockNeedDAO).getNeeds();

        ResponseEntity<Need[]> response = needController.getNeeds();

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    }

    @Test
    public void testGetNeedsNotFound() throws IOException {
        when(mockNeedDAO.getNeeds()).thenReturn(null);

        ResponseEntity<Need[]> response = needController.getNeeds();

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    public void testSearchNeeds() throws IOException {
        String searchString = "la";
        Need[] needs = new Need[2];
        needs[0] = new Need("Toilet Paper", 4.99, 24, 30, "Household");
        needs[1] = new Need("Trashcans", 6.78, 22, 30, "Household");
        when(mockNeedDAO.findNeeds(searchString)).thenReturn(needs);

        ResponseEntity<Need[]> response = needController.searchNeeds(searchString);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(needs, response.getBody());
    }

    @Test
    public void testSearchNeedsHandleException() throws IOException {
        String searchString = "an";
        doThrow(new IOException()).when(mockNeedDAO).findNeeds(searchString);

        ResponseEntity<Need[]> response = needController.searchNeeds(searchString);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    }

    @Test
    public void testSearchNeedsNotFound() throws IOException {
        String searchString = "an";
        when(mockNeedDAO.findNeeds(searchString)).thenReturn(null);

        ResponseEntity<Need[]> response = needController.searchNeeds(searchString);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    public void testCreateNeed() throws IOException {
        Need need = new Need("Toilet Paper", 4.99, 24, 30, "Household");
        when(mockNeedDAO.getNeeds()).thenReturn(new Need[0]);
        when(mockNeedDAO.createNeed(need)).thenReturn(need);

        ResponseEntity<Need> response = needController.createNeed(need);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(need, response.getBody());
    }

    @Test
    public void testCreateNeedConflictWhenExists() throws IOException {
        String name = "Trashcans";
        Need existingNeed = new Need(name, 6.78, 22, 30, "Household");
        when(mockNeedDAO.getNeeds()).thenReturn(new Need[]{ existingNeed });
        when(mockNeedDAO.getNeed(name)).thenReturn(existingNeed);

        ResponseEntity<Need> response = needController.createNeed(existingNeed);

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
    }

    @Test
    public void testCreateNeedHandleExceptionFromCreate() throws IOException {
        Need need = new Need("Trashcans", 6.78, 22, 30, "Household");
        when(mockNeedDAO.getNeeds()).thenReturn(new Need[0]);
        doThrow(new IOException()).when(mockNeedDAO).createNeed(need);

        ResponseEntity<Need> response = needController.createNeed(need);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    }

    @Test
    public void testCreateNeedInternalServerErrorWhenDaoReturnsNull() throws IOException {
        Need need = new Need("Trashcans", 6.78, 22, 30, "Household");
        when(mockNeedDAO.getNeeds()).thenReturn(new Need[0]);
        when(mockNeedDAO.createNeed(need)).thenReturn(null);

        ResponseEntity<Need> response = needController.createNeed(need);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    }

    @Test
    public void testUpdateNeedSuccess() throws IOException {
        Need existingNeed = new Need("Toilet Paper", 4.99, 24, 30, "Household");
        Need incoming = new Need("Toilet Paper", 5.99, 30, 40, "Household");
        when(mockNeedDAO.getNeed(existingNeed.getName())).thenReturn(existingNeed);
        when(mockNeedDAO.updateNeed(existingNeed)).thenReturn(incoming);

        ResponseEntity<Need> response = needController.updateNeed(incoming);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(incoming, response.getBody());
    }

    @Test
    public void testUpdateNeedNotFound() throws IOException {
        Need incoming = new Need("Toilet Paper", 5.99, 30, 40, "Household");
        when(mockNeedDAO.getNeed(incoming.getName())).thenReturn(null);

        ResponseEntity<Need> response = needController.updateNeed(incoming);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    public void testUpdateNeedInternalServerErrorWhenDaoReturnsNull() throws IOException {
        Need existingNeed = new Need("Toilet Paper", 4.99, 24, 30, "Household");
        Need incoming = new Need("Toilet Paper", 5.99, 30, 40, "Household");
        when(mockNeedDAO.getNeed(existingNeed.getName())).thenReturn(existingNeed);
        when(mockNeedDAO.updateNeed(existingNeed)).thenReturn(null);

        ResponseEntity<Need> response = needController.updateNeed(incoming);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    }

    @Test
    public void testUpdateNeedHandleException() throws IOException {
        Need incoming = new Need("Toilet Paper", 5.99, 30, 40, "Household");
        doThrow(new IOException()).when(mockNeedDAO).getNeed(incoming.getName());

        ResponseEntity<Need> response = needController.updateNeed(incoming);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    }

    @Test
    public void testDeleteNeedSuccess() throws IOException {
        String name = "Trashcans";
        Need existing = new Need(name, 0, 0, 0, "Household");
        when(mockNeedDAO.getNeed(name)).thenReturn(existing);
        when(mockNeedDAO.deleteNeed(name)).thenReturn(true);

        ResponseEntity<Need> response = needController.deleteNeed(name);

        assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    @Test
    public void testDeleteNeedNotFound() throws IOException {
        String name = "Trashcans";
        when(mockNeedDAO.getNeed(name)).thenReturn(null);

        ResponseEntity<Need> response = needController.deleteNeed(name);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    public void testDeleteNeedInternalServerErrorWhenDaoDeleteReturnsFalse() throws IOException {
        String name = "Trashcans";
        Need existing = new Need(name, 6.78, 22, 30, "Household");
        when(mockNeedDAO.getNeed(name)).thenReturn(existing);
        when(mockNeedDAO.deleteNeed(name)).thenReturn(false);

        ResponseEntity<Need> response = needController.deleteNeed(name);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    }

    @Test
    public void testDeleteNeedHandleExceptionOnGet() throws IOException {
        String name = "Trashcans";
        doThrow(new IOException()).when(mockNeedDAO).getNeed(name);

        ResponseEntity<Need> response = needController.deleteNeed(name);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    }
}
