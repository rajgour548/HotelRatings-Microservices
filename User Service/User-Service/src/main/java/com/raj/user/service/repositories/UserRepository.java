
package com.raj.user.service.repositories;

import com.raj.user.service.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, String> {

    Optional<User> findByAuth0Subject(String auth0Subject);

    Optional<User> findByUserEmail(String userEmail);

    boolean existsByAuth0Subject(String auth0Subject);
}
