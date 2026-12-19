package org.delcom.ifs25035springboottuturtoba.domain.repository;

import java.util.Optional;
import org.delcom.ifs25035springboottuturtoba.domain.entity.Role;
import org.delcom.ifs25035springboottuturtoba.domain.entity.User;
import org.delcom.ifs25035springboottuturtoba.domain.exception.EntityNotFoundException;

public interface IUserRepository extends IRepository<User, Integer> {

    User save(String username, String passwordHash, String fullName, Role role);

    Optional<User> findByUsername(String username);

    void updateProfile(int id, String fullName, String passwordHash) throws EntityNotFoundException;

    void updatePhoto(int id, String photoPath) throws EntityNotFoundException;
}