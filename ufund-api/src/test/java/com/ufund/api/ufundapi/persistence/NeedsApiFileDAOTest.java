package com.ufund.api.ufundapi.persistence;

// java
import java.io.File;
import java.io.IOException;

//JUnit
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

// Mockito
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

//used to make mock object
import com.fasterxml.jackson.databind.ObjectMapper;

import com.ufund.api.ufundapi.model.Need; //friendly

@Tag("Persistence-tier")
public class NeedsApiFileDAOTest {
    NeedsApiFileDAO needsFileDAO; 
    Need[] testNeeds;
    ObjectMapper mockObjectMapper;  

    @BeforeEach
    public void setupNeedFileDAO() throws IOException {
        mockObjectMapper = mock(ObjectMapper.class);

        testNeeds = new Need[3];
        testNeeds[0] = new Need("need-67", "Router power cable");
        testNeeds[2] = new Need("need-68", "Wifi USB adapter");
        testNeeds[3] = new Need("need-69", "Dual-band Mesh Wifi");

        when(mockObjectMapper.readValue(new File("idk.txt"), Need[].class)).thenReturn(testNeeds);

        needsFileDAO = new NeedsApiFileDAO("idk.txt", mockObjectMapper);
    }
    
    //setup and happy path tests
    @Test
    public void testGetNeeds() {
        Need[] all = needsFileDAO.getNeeds();
        assertEquals(3, all.length, "Should load 3 needs from seed file");
        assertEquals("need-67", all[0].getId());
        assertEquals("Router power cable", all[0].getName());
    }

    @Test
    public void testfindNeeds() {
        Need[] usb = needsFileDAO.searchNeeds("usb");
        
        // case sensitive
        assertEquals(1, usb.length);
        assertEquals("need-68", usb[0].getId());

        //blank or null
        assertEquals(3, needsFileDAO.searchNeeds("").length);
        assertEquals(3, needsFileDAO.searchNeeds(null).length);
    }

    @Test
    public void testGetNeed() {

    }

    @Test
    public void testDeleteNeed() {

    }

    @Test
    public void testCreateHero() {

    }

    //error handling tests
    @Test
    public void testSaveException() {

    }

    @Test
    public void testGetHeroNotFound() {

    }

    @Test
    public void testDeleteHeroNotFound() {

    }

    @Test
    public void testUpdateHeroNotFound() {

    }

    @Test
    public void testConstructorException() throws IOException {

    }
}
