package com.ufund.api.ufundapi.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.times;

import java.io.IOException;
import java.util.Arrays;

import com.ufund.api.ufundapi.model.Bundle;
import com.ufund.api.ufundapi.model.Need;
import com.ufund.api.ufundapi.persistence.BundleDAO;
import com.ufund.api.ufundapi.persistence.NeedDAO;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

public class BundleControllerTest {
    private BundleController controller;
    private BundleDAO mockBundleDAO;
    private NeedDAO mockNeedDAO;

    @BeforeEach
    public void setup() {
        mockBundleDAO = mock(BundleDAO.class);
        mockNeedDAO = mock(NeedDAO.class);
        controller = new BundleController(mockBundleDAO, mockNeedDAO);
    }

    // ----- GET /bundles -----

    @Test
    public void testGetBundlesOk_ComputesTotalCost() throws IOException {
        Bundle b1 = mock(Bundle.class);
        Bundle b2 = mock(Bundle.class);

        when(b1.getNeedNames()).thenReturn(Arrays.asList("Router", "Switch"));
        when(b2.getNeedNames()).thenReturn(Arrays.asList("Cable"));

        Need nRouter = new Need("Router", 50.0, 0, 10, "hardware");
        Need nSwitch = new Need("Switch", 80.0, 0, 10, "hardware");
        Need nCable  = new Need("Cable", 9.0,  0, 100, "accessory");

        when(mockNeedDAO.getNeed("Router")).thenReturn(nRouter);
        when(mockNeedDAO.getNeed("Switch")).thenReturn(nSwitch);
        when(mockNeedDAO.getNeed("Cable")).thenReturn(nCable);

        Bundle[] bundles = new Bundle[] { b1, b2 };
        when(mockBundleDAO.getBundles()).thenReturn(bundles);

        ResponseEntity<Bundle[]> response = controller.getBundles();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(bundles, response.getBody());
        verify(b1, times(1)).setTotalCostUsd(130.0); // 50 + 80
        verify(b2, times(1)).setTotalCostUsd(9.0);
    }

    @Test
    public void testGetBundlesIOException() throws IOException {
        doThrow(new IOException()).when(mockBundleDAO).getBundles();
        ResponseEntity<Bundle[]> response = controller.getBundles();
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    }

    @Test
    public void testGetBundles_ComputeCostIgnoresIOException() throws IOException {
        Bundle b1 = mock(Bundle.class);
        when(b1.getNeedNames()).thenReturn(Arrays.asList("Router"));

        // Throw during cost lookup — controller should swallow and not set total
        doThrow(new IOException()).when(mockNeedDAO).getNeed("Router");

        when(mockBundleDAO.getBundles()).thenReturn(new Bundle[] { b1 });

        ResponseEntity<Bundle[]> response = controller.getBundles();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(b1, times(0)).setTotalCostUsd(org.mockito.ArgumentMatchers.anyDouble());
    }

    // ----- GET /bundles/?name=... (with slash) -----

    @Test
    public void testSearchBundlesWithSlashOk() throws IOException {
        Bundle[] found = new Bundle[] { mock(Bundle.class) };
        when(mockBundleDAO.findBundles("kit")).thenReturn(found);

        ResponseEntity<Bundle[]> response = controller.searchBundles("kit");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(found, response.getBody());
    }

    @Test
    public void testSearchBundlesWithSlashIOException() throws IOException {
        doThrow(new IOException()).when(mockBundleDAO).findBundles("kit");
        ResponseEntity<Bundle[]> response = controller.searchBundles("kit");
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    }

    // ----- GET /bundles?name=... (no slash) -----

    @Test
    public void testSearchBundlesNoSlashDelegates() throws IOException {
        Bundle[] found = new Bundle[] { mock(Bundle.class), mock(Bundle.class) };
        when(mockBundleDAO.findBundles("starter")).thenReturn(found);

        ResponseEntity<Bundle[]> response = controller.searchBundlesNoSlash("starter");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(found, response.getBody());
    }

    // ----- GET /bundles/{id} -----

    @Test
    public void testGetBundleFound_ComputesTotalCost() throws IOException {
        Bundle b = mock(Bundle.class);
        when(b.getNeedNames()).thenReturn(Arrays.asList("Router", "Cable"));

        when(mockBundleDAO.getBundle("b001")).thenReturn(b);
        when(mockNeedDAO.getNeed("Router")).thenReturn(new Need("Router", 49.0, 0, 10, "hardware"));
        when(mockNeedDAO.getNeed("Cable")).thenReturn(new Need("Cable", 10.0, 0, 100, "accessory"));

        ResponseEntity<Bundle> response = controller.getBundle("b001");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(b, response.getBody());
        verify(b, times(1)).setTotalCostUsd(59.0);
    }

    @Test
    public void testGetBundleNotFound() throws IOException {
        when(mockBundleDAO.getBundle("missing")).thenReturn(null);
        ResponseEntity<Bundle> response = controller.getBundle("missing");
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    public void testGetBundleIOException() throws IOException {
        doThrow(new IOException()).when(mockBundleDAO).getBundle("b002");
        ResponseEntity<Bundle> response = controller.getBundle("b002");
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    }

    @Test
    public void testGetBundle_ComputeCostIgnoresIOException() throws IOException {
        Bundle b = mock(Bundle.class);
        when(b.getNeedNames()).thenReturn(Arrays.asList("Switch"));
        when(mockBundleDAO.getBundle("b003")).thenReturn(b);
        doThrow(new IOException()).when(mockNeedDAO).getNeed("Switch");

        ResponseEntity<Bundle> response = controller.getBundle("b003");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(b, response.getBody());
        verify(b, times(0)).setTotalCostUsd(org.mockito.ArgumentMatchers.anyDouble());
    }

    // ----- POST /bundles -----

    @Test
    public void testCreateBundleConflictWhenExists() throws IOException {
        Bundle incoming = mock(Bundle.class);
        when(incoming.getId()).thenReturn("b010");
        when(mockBundleDAO.getBundle("b010")).thenReturn(mock(Bundle.class));

        ResponseEntity<Bundle> response = controller.createBundle(incoming);

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
    }

    @Test
    public void testCreateBundleCreated() throws IOException {
        Bundle incoming = mock(Bundle.class);
        Bundle created  = mock(Bundle.class);
        when(incoming.getId()).thenReturn("b011");
        when(mockBundleDAO.getBundle("b011")).thenReturn(null);
        when(mockBundleDAO.createBundle(incoming)).thenReturn(created);

        ResponseEntity<Bundle> response = controller.createBundle(incoming);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(created, response.getBody());
    }

    @Test
    public void testCreateBundleCreateReturnsNull_InternalServerError() throws IOException {
        Bundle incoming = mock(Bundle.class);
        when(incoming.getId()).thenReturn("b012");
        when(mockBundleDAO.getBundle("b012")).thenReturn(null);
        when(mockBundleDAO.createBundle(incoming)).thenReturn(null);

        ResponseEntity<Bundle> response = controller.createBundle(incoming);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    }

    @Test
    public void testCreateBundleIOExceptionOnLookup() throws IOException {
        Bundle incoming = mock(Bundle.class);
        when(incoming.getId()).thenReturn("b013");
        doThrow(new IOException()).when(mockBundleDAO).getBundle("b013");

        ResponseEntity<Bundle> response = controller.createBundle(incoming);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    }

    @Test
    public void testCreateBundleIOExceptionOnCreate() throws IOException {
        Bundle incoming = mock(Bundle.class);
        when(incoming.getId()).thenReturn("b014");
        when(mockBundleDAO.getBundle("b014")).thenReturn(null);
        doThrow(new IOException()).when(mockBundleDAO).createBundle(incoming);

        ResponseEntity<Bundle> response = controller.createBundle(incoming);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    }

    // ----- PUT /bundles -----

    @Test
    public void testUpdateBundleOk() throws IOException {
        Bundle toUpdate = mock(Bundle.class);
        Bundle updated  = mock(Bundle.class);
        when(mockBundleDAO.updateBundle(toUpdate)).thenReturn(updated);

        ResponseEntity<Bundle> response = controller.updateBundle(toUpdate);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(updated, response.getBody());
    }

    @Test
    public void testUpdateBundleNotFound() throws IOException {
        Bundle toUpdate = mock(Bundle.class);
        when(mockBundleDAO.updateBundle(toUpdate)).thenReturn(null);

        ResponseEntity<Bundle> response = controller.updateBundle(toUpdate);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    public void testUpdateBundleIOException() throws IOException {
        Bundle toUpdate = mock(Bundle.class);
        doThrow(new IOException()).when(mockBundleDAO).updateBundle(toUpdate);

        ResponseEntity<Bundle> response = controller.updateBundle(toUpdate);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    }

    // ----- DELETE /bundles/{id} -----

    @Test
    public void testDeleteBundleOk() throws IOException {
        when(mockBundleDAO.deleteBundle("b020")).thenReturn(true);

        ResponseEntity<HttpStatus> response = controller.deleteBundle("b020");

        assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    @Test
    public void testDeleteBundleNotFound() throws IOException {
        when(mockBundleDAO.deleteBundle("b021")).thenReturn(false);

        ResponseEntity<HttpStatus> response = controller.deleteBundle("b021");

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    public void testDeleteBundleIOException() throws IOException {
        doThrow(new IOException()).when(mockBundleDAO).deleteBundle("b022");

        ResponseEntity<HttpStatus> response = controller.deleteBundle("b022");

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    }
}
