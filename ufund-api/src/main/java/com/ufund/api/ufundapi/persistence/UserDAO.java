package com.ufund.api.ufundapi.persistence;

import com.ufund.api.ufundapi.model.User;
import java.io.IOException;

public interface UserDAO {
    User[] getUsers() throws IOException;
    User getUser(String id) throws IOException;
    User[] searchUsers(String containsText) throws IOException;
    User createUser(User user) throws IOException;
    User updateUser(User user) throws IOException;
    boolean deleteUser(String id) throws IOException;
}
