/**
 * UFund Contoller testing file, tests subscription functionalities
 * @author Kai Fan
 */
package com.ufund.api.ufundapi.controller;
import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.ufund.api.ufundapi.model.UFund;
import com.ufund.api.ufundapi.persistence.UFundDAO;


@Tag("Controller-tier")
public class UFundControllerTest {
    private UFundDAO ufundDAO;
    private UFundController controller;

    @BeforeEach
    void setup() {
        ufundDAO = mock(UFundDAO.class); //set up subscription
        controller = new UFundController(ufundDAO); //initiate new controller for subscription only
    }

    //getSubscriptions() Success Case
    @Test
    void getSubscriptions_ok() throws Exception {
        UFund s1 = mock(UFund.class);
        UFund s2 = mock(UFund.class);
        when(ufundDAO.getSubscriptions()).thenReturn(new UFund[]{s1, s2});
        ResponseEntity<UFund[]> resp = controller.getSubscriptions();
        assertEquals(HttpStatus.OK, resp.getStatusCode());
        assertArrayEquals(new UFund[]{s1, s2}, resp.getBody());
    }
    //getSubscriptions() IO Exception Case
    @Test
    void getSubscriptions_handlesIOException() throws Exception {
        when(ufundDAO.getSubscriptions()).thenThrow(new IOException("io"));
        ResponseEntity<UFund[]> resp = controller.getSubscriptions();
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, resp.getStatusCode());
    }

    //getSubscription(ID) Success Case
    @Test
    void getSubscription_found() throws Exception {
        UFund sub = mock(UFund.class);
        when(ufundDAO.getSubscription("sub-1")).thenReturn(sub);
        ResponseEntity<UFund> resp = controller.getSubscription("sub-1");
        assertEquals(HttpStatus.OK, resp.getStatusCode());
        assertSame(sub, resp.getBody());
    }
    //getSubscription(ID) Subscription Not Found Case
    @Test
    void getSubscription_notFound() throws Exception {
        when(ufundDAO.getSubscription("missing")).thenReturn(null);
        ResponseEntity<UFund> resp = controller.getSubscription("missing");
        assertEquals(HttpStatus.NOT_FOUND, resp.getStatusCode());
        assertNull(resp.getBody());
    }
    //getSubscription(ID) IO Exception Case
    @Test
    void getSubscription_handlesIOException() throws Exception {
        when(ufundDAO.getSubscription("boom")).thenThrow(new IOException("io"));
        ResponseEntity<UFund> resp = controller.getSubscription("boom");
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, resp.getStatusCode());
    }

    //searchSubscriptions(paritial name) Success Case
    @Test
    void searchSubscriptions_ok() throws Exception {
        UFund sub = mock(UFund.class);
        when(ufundDAO.searchSubscriptions("alpha")).thenReturn(new UFund[]{sub});
        ResponseEntity<UFund[]> resp = controller.searchSubscriptions("alpha");
        assertEquals(HttpStatus.OK, resp.getStatusCode());
        assertArrayEquals(new UFund[]{sub}, resp.getBody());
    }
    //searchSubscriptions(partial name) IO Exception Case
    @Test
    void searchSubscriptions_handlesIOException() throws Exception {
        when(ufundDAO.searchSubscriptions("x")).thenThrow(new IOException());
        ResponseEntity<UFund[]> resp = controller.searchSubscriptions("x");
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, resp.getStatusCode());
    }
    //createSubscription(Subscription) Success Case
    @Test
    void createSubscription_created() throws Exception {
        UFund toCreate = mock(UFund.class);
        when(ufundDAO.createSubscription(toCreate)).thenReturn(toCreate);
        ResponseEntity<UFund> resp = controller.createSubscription(toCreate);
        assertEquals(HttpStatus.CREATED, resp.getStatusCode());
        assertSame(toCreate, resp.getBody());
    }
    //createSubscription(Subscription) IO Exception Case
    @Test
    void createSubscription_handlesIOException() throws Exception {
        UFund toCreate = mock(UFund.class);
        when(ufundDAO.createSubscription(toCreate)).thenThrow(new IOException());
        ResponseEntity<UFund> resp = controller.createSubscription(toCreate);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, resp.getStatusCode());
    }

    //updateSubscription(id, update) Success CAse
    @Test
    void updateSubscription_ok() throws Exception {
        UFund incoming = mock(UFund.class);
        UFund updated  = mock(UFund.class);
        when(ufundDAO.updateSubscription(any(UFund.class))).thenReturn(updated);
        ResponseEntity<UFund> resp = controller.updateSubscription("sub-9", incoming);
        assertEquals(HttpStatus.OK, resp.getStatusCode());
        assertSame(updated, resp.getBody());
        verify(incoming).setId("sub-9"); //controller sets path id on body
    }
    //updateSubscription(id, update) ID not found case
    @Test
    void updateSubscription_notFound() throws Exception {
        when(ufundDAO.updateSubscription(any(UFund.class))).thenReturn(null);
        ResponseEntity<UFund> resp = controller.updateSubscription("sub-9", mock(UFund.class));
        assertEquals(HttpStatus.NOT_FOUND, resp.getStatusCode());
    }
    //updateSubscription(id, update) IO Exception case
    @Test
    void updateSubscription_handlesIOException() throws Exception {
        when(ufundDAO.updateSubscription(any(UFund.class))).thenThrow(new IOException());
        ResponseEntity<UFund> resp = controller.updateSubscription("sub-9", mock(UFund.class));
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, resp.getStatusCode());
    }

    //deleteSubscription(ID) deletes subscription with no content success case
    @Test
    void deleteSubscription_noContent() throws Exception {
        when(ufundDAO.deleteSubscription("sub-1")).thenReturn(true);
        ResponseEntity<Void> resp = controller.deleteSubscription("sub-1");
        assertEquals(HttpStatus.NO_CONTENT, resp.getStatusCode());
    }
    //deleteSubscription(ID) Subscription Not Found Case
    @Test
    void deleteSubscription_notFound() throws Exception {
        when(ufundDAO.deleteSubscription("sub-1")).thenReturn(false);
        ResponseEntity<Void> resp = controller.deleteSubscription("sub-1");
        assertEquals(HttpStatus.NOT_FOUND, resp.getStatusCode());
    }
    //deleteSubscription(ID) IO Exception Case
    @Test
    void deleteSubscription_handlesIOException() throws Exception {
        when(ufundDAO.deleteSubscription("sub-1")).thenThrow(new IOException());
        ResponseEntity<Void> resp = controller.deleteSubscription("sub-1");
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, resp.getStatusCode());
    }
}
