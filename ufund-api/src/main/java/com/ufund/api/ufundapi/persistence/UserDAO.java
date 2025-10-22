package com.ufund.api.ufundapi.persistence;

import java.io.IOException;

import com.ufund.api.ufundapi.model.ShoppingCart;
import com.ufund.api.ufundapi.model.Need;
import com.ufund.api.ufundapi.model.Users;

public interface UserDAO {

    Users getUser(String name) throws IOException;

    Users[] getUsers(String containsText) throws IOException;

    String createUser(String username, String password) throws IOException;

    boolean deleteUser(String user) throws IOException;

    Users login(String username, String password);
}