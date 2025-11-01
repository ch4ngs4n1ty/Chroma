package com.ufund.api.ufundapi.persistence;

import java.io.IOException;
import com.ufund.api.ufundapi.model.Bundle;

/**
 * Defines the interface for Bundle persistence
 */
public interface BundleDAO {
    Bundle[] getBundles() throws IOException;
    Bundle[] findBundles(String containsText) throws IOException;
    Bundle getBundle(String id) throws IOException;
    Bundle createBundle(Bundle bundle) throws IOException;
    Bundle updateBundle(Bundle bundle) throws IOException;
    boolean deleteBundle(String id) throws IOException;
}

