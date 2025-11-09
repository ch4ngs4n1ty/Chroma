package com.ufund.api.ufundapi.controller;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.ufund.api.ufundapi.model.Subscription;
import com.ufund.api.ufundapi.persistence.SubscriptionDAO;

public class SubscriptionControllerTest {

        private SubscriptionController controller;
    private SubscriptionDAO mockDao;

    @BeforeEach
    public void setup() {
        mockDao = mock(SubscriptionDAO.class);
        controller = new SubscriptionController(mockDao);
    }

    /* ---------------- Helpers ---------------- */

    private Subscription sub(
            String id, String name, List<String> target,
            String downUp, String policy,
            Double monthly, Double subsidized, Boolean tenPct
    ) {
        return new Subscription(id, name, target, downUp, policy, monthly, subsidized, tenPct);
    }

    /* --------------- GET /subscriptions --------------- */

    @Test
    public void testGetSubscriptionsOk() throws IOException {
        Subscription[] arr = new Subscription[] {
            sub("sub-1", "Basic", Arrays.asList("Students"), "50/10", "U", 10.0, 5.0, false),
            sub("sub-2", "Plus", Arrays.asList("Low-income"), "100/20", "U", 20.0, 10.0, true)
        };
        when(mockDao.getSubscriptions()).thenReturn(arr);

        ResponseEntity<Subscription[]> resp = controller.getSubscriptions();

        assertEquals(HttpStatus.OK, resp.getStatusCode());
        assertEquals(arr, resp.getBody());
    }

    @Test
    public void testGetSubscriptionsIOException() throws IOException {
        doThrow(new IOException()).when(mockDao).getSubscriptions();

        ResponseEntity<Subscription[]> resp = controller.getSubscriptions();

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, resp.getStatusCode());
    }

    /* --------------- GET /subscriptions/?name=... (with slash) --------------- */

    @Test
    public void testSearchSubscriptionsWithSlashOk() throws IOException {
        Subscription[] found = new Subscription[] {
            sub("sub-10", "Starter Internet", Arrays.asList("A"), "25/5", "U", 10.0, 5.0, false)
        };
        when(mockDao.findSubscriptions("starter")).thenReturn(found);

        ResponseEntity<Subscription[]> resp = controller.searchSubscriptions("starter");

        assertEquals(HttpStatus.OK, resp.getStatusCode());
        assertEquals(found, resp.getBody());
    }

    @Test
    public void testSearchSubscriptionsWithSlashIOException() throws IOException {
        doThrow(new IOException()).when(mockDao).findSubscriptions("kit");

        ResponseEntity<Subscription[]> resp = controller.searchSubscriptions("kit");

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, resp.getStatusCode());
    }

    /* --------------- GET /subscriptions?name=... (no slash) --------------- */

    @Test
    public void testSearchSubscriptionsNoSlashDelegates() throws IOException {
        Subscription[] found = new Subscription[] {
            sub("sub-12", "Wi-Fi Starter", Arrays.asList("B"), "50/10", "U", 30.0, 12.0, true),
            sub("sub-13", "Starter Pack", Arrays.asList("C"), "50/10", "U", 25.0, 10.0, true)
        };
        when(mockDao.findSubscriptions("starter")).thenReturn(found);

        ResponseEntity<Subscription[]> resp = controller.searchSubscriptionsNoSlash("starter");

        assertEquals(HttpStatus.OK, resp.getStatusCode());
        assertEquals(found, resp.getBody());
    }

    /* --------------- GET /subscriptions/{id} --------------- */

    @Test
    public void testGetSubscriptionFound() throws IOException {
        Subscription s = sub("sub-5", "Plus", Arrays.asList("Seniors"), "100/20", "U", 20.0, 10.0, true);
        when(mockDao.getSubscription("sub-5")).thenReturn(s);

        ResponseEntity<Subscription> resp = controller.getSubscription("sub-5");

        assertEquals(HttpStatus.OK, resp.getStatusCode());
        assertEquals(s, resp.getBody());
    }

    @Test
    public void testGetSubscriptionNotFound() throws IOException {
        when(mockDao.getSubscription("missing")).thenReturn(null);

        ResponseEntity<Subscription> resp = controller.getSubscription("missing");

        assertEquals(HttpStatus.NOT_FOUND, resp.getStatusCode());
    }

    @Test
    public void testGetSubscriptionIOException() throws IOException {
        doThrow(new IOException()).when(mockDao).getSubscription("boom");

        ResponseEntity<Subscription> resp = controller.getSubscription("boom");

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, resp.getStatusCode());
    }

    /* --------------- POST /subscriptions --------------- */

    @Test
    public void testCreateSubscriptionCreated() throws IOException {
        Subscription incoming = sub(null, "New Sub", Arrays.asList("X"), "1/1", "U", 1.0, 0.5, false);
        Subscription created  = sub("sub-1", "New Sub", Arrays.asList("X"), "1/1", "U", 1.0, 0.5, false);

        when(mockDao.createSubscription(incoming)).thenReturn(created);

        ResponseEntity<Subscription> resp = controller.createSubscription(incoming);

        assertEquals(HttpStatus.CREATED, resp.getStatusCode());
        assertEquals(created, resp.getBody());
    }

    @Test
    public void testCreateSubscriptionConflictWhenDaoReturnsNull() throws IOException {
        Subscription incoming = sub("dup", "Dup", Arrays.asList("X"), "1/1", "U", 1.0, 0.5, false);
        when(mockDao.createSubscription(incoming)).thenReturn(null); // DAO signals conflict

        ResponseEntity<Subscription> resp = controller.createSubscription(incoming);

        assertEquals(HttpStatus.CONFLICT, resp.getStatusCode());
    }

    @Test
    public void testCreateSubscriptionIOException() throws IOException {
        Subscription incoming = sub(null, "Err", Arrays.asList("X"), "1/1", "U", 1.0, 0.5, false);
        doThrow(new IOException()).when(mockDao).createSubscription(incoming);

        ResponseEntity<Subscription> resp = controller.createSubscription(incoming);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, resp.getStatusCode());
    }

    /* --------------- PUT /subscriptions --------------- */

    @Test
    public void testUpdateSubscriptionBadRequestWhenIdNull() throws IOException {
        Subscription incoming = sub(null, "X", Arrays.asList("A"), "1/1", "U", 1.0, 0.5, false);

        ResponseEntity<Subscription> resp = controller.updateSubscription(incoming);

        assertEquals(HttpStatus.BAD_REQUEST, resp.getStatusCode());
    }

    @Test
    public void testUpdateSubscriptionBadRequestWhenIdBlank() throws IOException {
        Subscription incoming = sub("   ", "X", Arrays.asList("A"), "1/1", "U", 1.0, 0.5, false);

        ResponseEntity<Subscription> resp = controller.updateSubscription(incoming);

        assertEquals(HttpStatus.BAD_REQUEST, resp.getStatusCode());
    }

    @Test
    public void testUpdateSubscriptionOk() throws IOException {
        Subscription incoming = sub("sub-7", "Updated", Arrays.asList("A"), "10/2", "U", 2.0, 1.0, true);
        Subscription updated  = sub("sub-7", "Updated", Arrays.asList("A"), "10/2", "U", 2.0, 1.0, true);

        when(mockDao.updateSubscription(incoming)).thenReturn(updated);

        ResponseEntity<Subscription> resp = controller.updateSubscription(incoming);

        assertEquals(HttpStatus.OK, resp.getStatusCode());
        assertEquals(updated, resp.getBody());
    }

    @Test
    public void testUpdateSubscriptionNotFound() throws IOException {
        Subscription incoming = sub("missing", "X", Arrays.asList("A"), "1/1", "U", 1.0, 0.5, false);
        when(mockDao.updateSubscription(incoming)).thenReturn(null);

        ResponseEntity<Subscription> resp = controller.updateSubscription(incoming);

        assertEquals(HttpStatus.NOT_FOUND, resp.getStatusCode());
    }

    @Test
    public void testUpdateSubscriptionIOException() throws IOException {
        Subscription incoming = sub("sub-3", "X", Arrays.asList("A"), "1/1", "U", 1.0, 0.5, false);
        doThrow(new IOException()).when(mockDao).updateSubscription(incoming);

        ResponseEntity<Subscription> resp = controller.updateSubscription(incoming);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, resp.getStatusCode());
    }

    /* --------------- DELETE /subscriptions/{id} --------------- */

    @Test
    public void testDeleteSubscriptionOk() throws IOException {
        when(mockDao.deleteSubscription("sub-9")).thenReturn(true);

        ResponseEntity<HttpStatus> resp = controller.deleteSubscription("sub-9");

        assertEquals(HttpStatus.OK, resp.getStatusCode());
    }

    @Test
    public void testDeleteSubscriptionNotFound() throws IOException {
        when(mockDao.deleteSubscription("nope")).thenReturn(false);

        ResponseEntity<HttpStatus> resp = controller.deleteSubscription("nope");

        assertEquals(HttpStatus.NOT_FOUND, resp.getStatusCode());
    }

    @Test
    public void testDeleteSubscriptionIOException() throws IOException {
        doThrow(new IOException()).when(mockDao).deleteSubscription("boom");

        ResponseEntity<HttpStatus> resp = controller.deleteSubscription("boom");

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, resp.getStatusCode());
    }
    
}
