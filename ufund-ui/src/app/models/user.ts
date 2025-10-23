/**
 * Represents a user account within the Chroma / UFund application.
 * 
 * This interface defines the shape of user data exchanged between
 * the frontend and the backend API.
 * 
 * Typical use cases:
 *  - Form binding for registration and login
 *  - User authentication and authorization
 *  - Displaying user information in UI components
 */
export interface User {
  /**
   * Unique user identifier assigned by the backend.
   * Optional because it may not exist before the user is created.
   * Example: "user-101"
   */
  id?: string;

  /**
   * The user's chosen login name.
   * Must be unique and cannot be "admin" (reserved).
   */
  username: string;

  /**
   * The user's email address.
   * Must be unique and formatted as a valid email.
   */
  email: string;

  /**
   * The user's password (plain text before submission; 
   * should be securely hashed by the backend).
   */
  password: string;

  /**
   * The user's role within the system.
   * Optional — defaults to "user" unless explicitly set to "admin".
   */
  role?: string;
}
