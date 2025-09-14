package org.dawid.backend.user;


import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface UserDao  extends JpaRepository<User, Long> {
    User findByEmail(String email);

    User findByKeycloakId(UUID keycloakId);
}
