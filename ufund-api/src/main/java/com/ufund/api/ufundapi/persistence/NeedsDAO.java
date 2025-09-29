package com.ufund.api.ufundapi.persistence;

import com.ufund.api.ufundapi.model.Need;
import java.io.IOException;

public interface NeedsDAO {
    Need[] getNeeds() throws IOException;
    Need getNeed(String id) throws IOException;
    Need[] searchNeeds(String containsText) throws IOException;
    Need createNeed(Need need) throws IOException;
    Need updateNeed(Need need) throws IOException;
    boolean deleteNeed(String id) throws IOException;
}
