package org.dawid.backend.user;

import org.dawid.backend.auth.RegistrationRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class UserService {

    private final UserDao userDao;

    @Autowired
    public UserService(UserDao userDao) {
        this.userDao = userDao;
    }

    public User findByEmail(String email) {
        return userDao.findByEmail(email);
    }

    public User findByKeycloakId(UUID keycloak_id) {
        return userDao.findByKeycloakId(keycloak_id);
    }

    public void createUser(User user) {
        userDao.save(user);
    }

    public void createUser(RegistrationRequest registrationRequest, UUID keycloak_id) {
        User user = new User();
        user.setEmail(registrationRequest.getEmail());
        user.setKeycloakId(keycloak_id);
        user.setFirstName(registrationRequest.getFirstname());
        user.setLastName(registrationRequest.getLastname());
        userDao.save(user);
    }

}
