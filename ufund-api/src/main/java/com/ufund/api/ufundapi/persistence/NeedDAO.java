package com.ufund.api.ufundapi.persistence;

import com.ufund.api.ufundapi.model.Need;
import java.io.IOException;

/**
 * Defines the contract for CRUD and search operations on {@link Need} objects.
 * <p>
 * Implementations of this interface handle the persistence of Needs — whether
 * in memory, file-backed (see {@link NeedsApiFileDAO}), or through another data source.
 * </p>
 *
 * <h2>Responsibilities</h2>
 * <ul>
 *   <li>Retrieve all existing Needs</li>
 *   <li>Search Needs by partial name match</li>
 *   <li>Create, update, or delete Needs</li>
 *   <li>Handle persistence-related exceptions through {@link IOException}</li>
 * </ul>
 */
public interface NeedsDAO {

    /**
     * Retrieves all {@link Need} objects from the data source.
     *
     * @return an array of all Needs currently stored
     * @throws IOException if the data source cannot be read
     */
    Need[] getNeeds() throws IOException;

    /**
     * Retrieves a specific {@link Need} by its unique identifier.
     *
     * @param id the ID of the Need (e.g., "need-101")
     * @return the corresponding Need, or {@code null} if not found
     * @throws IOException if reading from the data source fails
     */
    Need getNeed(String id) throws IOException;

    /**
     * Searches for Needs whose name contains the specified text (case-insensitive).
     *
     * @param containsText a substring to search for within Need names
     * @return an array of matching Needs; if {@code containsText} is null or blank,
     *         all Needs are returned
     * @throws IOException if an error occurs while accessing the data source
     */
    Need[] searchNeeds(String containsText) throws IOException;

    /**
     * Creates and persists a new {@link Need}.
     * <p>
     * Implementations may generate a new ID if none is provided or if a collision occurs.
     * </p>
     *
     * @param need the Need to create
     * @return the newly created Need (with a guaranteed unique ID)
     * @throws IOException if writing to the data source fails
     */
    Need createNeed(Need need) throws IOException;

    /**
     * Updates an existing {@link Need} identified by its ID.
     * <p>
     * If the Need does not exist, {@code null} is returned.
     * </p>
     *
     * @param need the Need containing updated data
     * @return the updated Need, or {@code null} if not found
     * @throws IOException if the update cannot be persisted
     */
    Need updateNeed(Need need) throws IOException;

    /**
     * Deletes a {@link Need} by its ID.
     *
     * @param id the unique identifier of the Need to delete
     * @return {@code true} if a Need was deleted; {@code false} if not found
     * @throws IOException if deletion cannot be persisted
     */
    boolean deleteNeed(String id) throws IOException;
}
