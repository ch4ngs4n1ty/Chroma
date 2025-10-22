package com.ufund.api.ufundapi.persistence;

import java.io.IOException;
import com.ufund.api.ufundapi.model.UFund;

/**
 * Defines the contract for CRUD and search operations on {@link UFund} subscription plans.
 * <p>
 * Implementations of this interface (for example, {@link UFundApiFileDAO}) handle the
 * persistence and retrieval of subscription data for the Chroma/UFund system.
 * </p>
 *
 * <h2>Responsibilities</h2>
 * <ul>
 *   <li>Retrieve all existing subscriptions</li>
 *   <li>Search subscriptions by partial name match</li>
 *   <li>Create, update, and delete subscriptions</li>
 *   <li>Handle persistence and I/O errors via {@link IOException}</li>
 * </ul>
 */
public interface UFundDAO {

    /**
     * Retrieves all {@link UFund} subscription plans from the data source.
     *
     * @return an array containing all subscriptions
     * @throws IOException if reading from the data source fails
     */
    UFund[] getSubscriptions() throws IOException;

    /**
     * Retrieves a specific {@link UFund} by its unique ID.
     *
     * @param id the subscription ID (e.g., "sub-101")
     * @return the matching subscription, or {@code null} if not found
     * @throws IOException if the data source cannot be accessed
     */
    UFund getSubscription(String id) throws IOException;

    /**
     * Searches for subscriptions whose name contains the specified text (case-insensitive).
     *
     * @param containsText a substring to search for within subscription names
     * @return an array of matching subscriptions; if {@code containsText} is null or blank,
     *         all subscriptions are returned
     * @throws IOException if reading from the data source fails
     */
    UFund[] searchSubscriptions(String containsText) throws IOException;

    /**
     * Creates and persists a new {@link UFund} subscription.
     * <p>
     * Implementations may generate a new unique ID if none is provided
     * or if an ID conflict exists.
     * </p>
     *
     * @param subscription the subscription object to create
     * @return the created subscription (with a guaranteed unique ID)
     * @throws IOException if writing to the data source fails
     */
    UFund createSubscription(UFund subscription) throws IOException;

    /**
     * Updates an existing {@link UFund} subscription.
     * <p>
     * If the subscription does not exist, {@code null} is returned.
     * </p>
     *
     * @param subscription the subscription with updated fields
     * @return the updated subscription, or {@code null} if not found
     * @throws IOException if updating the data source fails
     */
    UFund updateSubscription(UFund subscription) throws IOException;

    /**
     * Deletes a {@link UFund} subscription by its unique ID.
     *
     * @param id the subscription ID to delete
     * @return {@code true} if the subscription was successfully deleted;
     *         {@code false} if it was not found
     * @throws IOException if deleting from the data source fails
     */
    boolean deleteSubscription(String id) throws IOException;
}
