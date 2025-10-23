package com.ufund.api.ufundapi.persistence;

import com.ufund.api.ufundapi.model.ShoppingCart;
import com.ufund.api.ufundapi.model.User;
import com.ufund.api.ufundapi.model.Need;
import java.io.IOException;

/**
 * Defines the contract for CRUD and search operations on {@link User} accounts.
 * <p>
 * Implementations (e.g., {@link UserApiFileDAO}) are responsible for managing
 * user persistence, validation, and data retrieval for the Chroma/UFund API.
 * </p>
 *
 * <h2>Responsibilities</h2>
 * <ul>
 *   <li>Retrieve all users or search by partial match</li>
 *   <li>Create, update, and delete user records</li>
 *   <li>Ensure reserved usernames and uniqueness constraints are enforced</li>
 *   <li>Throw {@link IOException} on file or data access errors</li>
 * </ul>
 */

 /**
  * The UserDAO interface defines methods for managing User entities,
  * including CRUD operations and search functionality.
  * @author kf5601
  * @author qth9368
  */
public interface UserDAO {

    /**
     * Retrieves all {@link User} records from the data source.
     *
     * @return an array of all stored users
     * @throws IOException if reading the user data fails
     */
    User[] getUsers() throws IOException;

    /**
     * Retrieves a single {@link User} by its unique ID.
     *
     * @param id the unique user ID (e.g., "user-101")
     * @return the matching user, or {@code null} if not found
     * @throws IOException if reading from the data source fails
     */
    User getUser(String id) throws IOException;

    /**
     * Searches for users whose username or email contains the given text (case-insensitive).
     *
     * @param containsText a substring to match against usernames or emails
     * @return an array of matching users; if {@code containsText} is null or blank,
     *         all users are returned
     * @throws IOException if accessing the data source fails
     */
    User[] searchUsers(String containsText) throws IOException;

    /**
     * Creates and persists a new {@link User}.
     * <p>
     * Implementations must:
     * <ul>
     *   <li>Reject reserved usernames such as "admin"</li>
     *   <li>Ensure username and email uniqueness (case-insensitive)</li>
     *   <li>Generate a new unique ID if one is not provided</li>
     * </ul>
     * </p>
     *
     * @param user the user object to create
     * @return the created user, including a generated unique ID
     * @throws IOException if validation or file persistence fails
     */
    User createUser(User user) throws IOException;

    /**
     * Updates an existing {@link User}.
     * <p>
     * Implementations must maintain uniqueness constraints and return
     * {@code null} if the target user ID does not exist.
     * </p>
     *
     * @param user the updated user object
     * @return the updated user, or {@code null} if not found
     * @throws IOException if writing or validation fails
     */
    User updateUser(User user) throws IOException;

    /**
     * get user shopping cart
     * @param id
     * @return ShoppingCart
     * @throws IOException
     */
    ShoppingCart getUserShoppingCart(String id) throws IOException;

    /**
     * set user shopping cart
     * @param id
     * @return void
     * @throws IOException
     */
    void setUserShoppingCart(String id, ShoppingCart shoppingCart) throws IOException;

     /**
      * add to user shopping cart
      * @param id
      * @return void
      * @throws IOException
      */
    void addToUserShoppingCart(String id, Need item) throws IOException;

      /**
       * remove from user shopping cart
       * @param id
       * @return void
       * @throws IOException
       */
    void removeFromUserShoppingCart(String id, Need item) throws IOException;

    /**
     * Deletes a {@link User} by its unique ID.
     *
     * @param id the user ID to delete
     * @return {@code true} if the user was deleted successfully, or {@code false} if not found
     * @throws IOException if an error occurs during deletion
     */
    boolean deleteUser(String id) throws IOException;
}