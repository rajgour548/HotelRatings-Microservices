
package com.raj.user.service.services;

import com.raj.user.service.entities.User;
import java.util.List;

public interface UserService {

    User syncCurrentUser();

    User getCurrentUser();

    List<User> getAllUser();

    User getUser(String userId);

    void deleteUser(String userId);
}
