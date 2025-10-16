/**
 * Tests for NeedsController
 * @author Kai Fan
 */
package com.ufund.api.ufundapi.controller;

import com.ufund.api.ufundapi.model.Need;
import com.ufund.api.ufundapi.model.UFund;
import com.ufund.api.ufundapi.persistence.NeedsDAO;
import com.ufund.api.ufundapi.persistence.UFundDAO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

//test begins here
@Tag("Controller-tier")
public class NeedsControllerTest {

    private NeedsDAO needsDAO;
    private UFundDAO uFundDAO;
    private NeedsController controller;

    @BeforeEach
    void setup() {
        needsDAO = mock(NeedsDAO.class); //set up needsDAO to access need
        uFundDAO = mock(UFundDAO.class); //set up uFundDAO to access subscriptions
        controller = new NeedsController(needsDAO, uFundDAO); //create centralized controller to manage needs with subscription
    }

    //GET(needs, no expand) success case
    @Test
    void get_found_noExpand() throws Exception {
        Need need = new Need("need-99", "Galactic Agent");
        when(needsDAO.getNeed("need-99")).thenReturn(need);

        ResponseEntity<?> response = controller.get("need-99", null);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertSame(need, response.getBody());
    }
    //GET(needs, no expand) not found case
    @Test
    void get_notFound() throws Exception {
        when(needsDAO.getNeed("missing")).thenReturn(null);

        ResponseEntity<?> response = controller.get("missing", null);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNull(response.getBody());
    }
    //Get(needs, no expand) IO exception case
    @Test
    void get_handlesIOException() throws Exception {
        when(needsDAO.getNeed("boom")).thenThrow(new IOException("disk error"));

        ResponseEntity<?> response = controller.get("boom", null);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    }

    //Get(needs, subscription) success case
    @Test
    void get_withExpand_subscriptionPresent() throws Exception {
        Need need = new Need("need-1", "Food");
        need.setSubscriptionId("sub-123");
        UFund sub = mock(UFund.class);

        when(needsDAO.getNeed("need-1")).thenReturn(need);
        when(uFundDAO.getSubscription("sub-123")).thenReturn(sub);

        ResponseEntity<?> response = controller.get("need-1", "subscription");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody() instanceof Map);

        Map<?,?> body = (Map<?,?>) response.getBody();
        assertSame(need, body.get("need"));
        assertSame(sub, body.get("subscription"));
    }
    //Get(needs, subscription) subscription = null case
    @Test
    void get_withExpand_noSubscriptionId_returnsNeedOnly() throws Exception {
        Need need = new Need("need-2", "Water");
        need.setSubscriptionId(null);

        when(needsDAO.getNeed("need-2")).thenReturn(need);

        ResponseEntity<?> response = controller.get("need-2", "subscription");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertSame(need, response.getBody());
    }
    //Get(needs, subscription) mismatch subscription case, only return the need
    @Test
    void get_withExpand_otherValue_returnsNeedOnly() throws Exception {
        Need need = new Need("need-3", "Shelter");
        when(needsDAO.getNeed("need-3")).thenReturn(need);

        ResponseEntity<?> response = controller.get("need-3", "need");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertSame(need, response.getBody());
    }

    //list() success case
    @Test
    void list_ok() throws Exception {
        Need[] needs = new Need[] {
            new Need("n1","A"),
            new Need("n2","B")
        };
        when(needsDAO.getNeeds()).thenReturn(needs);

        ResponseEntity<Need[]> response = controller.list();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertArrayEquals(needs, response.getBody());
    }
    //list() IO exception case
    @Test
    void list_handlesIOException() throws Exception {
        when(needsDAO.getNeeds()).thenThrow(new IOException());

        ResponseEntity<Need[]> response = controller.list();

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    }

    //search(partial name) success case 
    @Test
    void search_ok() throws Exception {
        Need[] hits = new Need[] { new Need("n1", "Alpha") };
        when(needsDAO.searchNeeds("al")).thenReturn(hits);

        ResponseEntity<Need[]> response = controller.search("al");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertArrayEquals(hits, response.getBody());
    }
    //search(partial name) Not Found Exception
    @Test
    void search_handlesException() throws Exception {
        when(needsDAO.searchNeeds("x")).thenThrow(new RuntimeException("oops"));

        ResponseEntity<Need[]> response = controller.search("x");

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    }

    //create(need) success case
    @Test
    void create_ok_created() throws Exception {
        Need toCreate = new Need("n9","Create Me");
        when(needsDAO.createNeed(toCreate)).thenReturn(toCreate);

        ResponseEntity<Need> response = controller.create(toCreate);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertSame(toCreate, response.getBody());
    }

    //create(need) IO Exception case
    @Test
    void create_handlesIOException() throws Exception {
        Need toCreate = new Need("n9","Create Me");
        when(needsDAO.createNeed(toCreate)).thenThrow(new IOException());

        ResponseEntity<Need> response = controller.create(toCreate);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    }

    //patch(id, update) success case
    @Test
    void patch_ok_updatesAndReturns() throws Exception {
        Need current = new Need("n7","OldName");
        current.setType("t1");
        current.setQuantity(1);

        when(needsDAO.getNeed("n7")).thenReturn(current);
        when(needsDAO.updateNeed(any(Need.class))).thenAnswer(inv -> inv.getArgument(0));

        Map<String,Object> patch = new HashMap<>();
        patch.put("name", "NewName");
        patch.put("quantity", 5);
        patch.put("type", "t1");
        patch.put("cost_usd", 100);
        patch.put("subscription_id", "s1");

        ResponseEntity<Need> response = controller.patch("n7", patch);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("NewName", response.getBody().getName());
        assertEquals(5, response.getBody().getQuantity());
        assertEquals("t1", response.getBody().getType());
        assertEquals(100, response.getBody().getCostUsd());
        assertEquals("s1", response.getBody().getSubscriptionId());
    }

    //patch(id, update) missing id case
    @Test
    void patch_notFound() throws Exception {
        when(needsDAO.getNeed("missing")).thenReturn(null);

        ResponseEntity<Need> response = controller.patch("missing", Map.of("name","X"));

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    //patch(id, update) IO Exception case
    @Test
    void patch_handlesIOException() throws Exception {
        when(needsDAO.getNeed("n1")).thenThrow(new IOException());

        ResponseEntity<Need> response = controller.patch("n1", Map.of("name","X"));

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    }

    //put(id, update) Success Case
    @Test
    void put_ok() throws Exception {
        Need incoming = new Need("ignored-by-test", "Name");
        Need updated  = new Need("n5", "Updated");
        when(needsDAO.updateNeed(any(Need.class))).thenReturn(updated);

        ResponseEntity<Need> response = controller.put("n5", incoming);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertSame(updated, response.getBody());
    }

    //put(id, update) need not found case
    @Test
    void put_notFound() throws Exception {
        when(needsDAO.updateNeed(any(Need.class))).thenReturn(null);

        ResponseEntity<Need> response = controller.put("n5", new Need("x","y"));

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    //put(id, update) IO Exception case
    @Test
    void put_handlesIOException() throws Exception {
        when(needsDAO.updateNeed(any(Need.class))).thenThrow(new IOException());

        ResponseEntity<Need> response = controller.put("n5", new Need("x","y"));

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    }

    //delete(id) success case
    @Test
    void delete_noContent() throws Exception {
        when(needsDAO.deleteNeed("n1")).thenReturn(true);

        ResponseEntity<Void> response = controller.delete("n1");

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
    }

    //delete(id) need not found case
    @Test
    void delete_notFound() throws Exception {
        when(needsDAO.deleteNeed("n1")).thenReturn(false);

        ResponseEntity<Void> response = controller.delete("n1");

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    //delete(id) IO Exception case
    @Test
    void delete_handlesIOException() throws Exception {
        when(needsDAO.deleteNeed("n1")).thenThrow(new IOException());

        ResponseEntity<Void> response = controller.delete("n1");

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    }
}
