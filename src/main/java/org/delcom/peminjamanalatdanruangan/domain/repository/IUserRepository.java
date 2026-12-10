package org.delcom.peminjamanalatdanruangan.domain.repository;

import org.delcom.peminjamanalatdanruangan.domain.entity.User;
import org.delcom.peminjamanalatdanruangan.domain.exception.EntityNotFoundException;
import org.delcom.peminjamanalatdanruangan.domain.entity.Role;

import java.util.Optional;

public interface IUserRepository extends IRepository<User, Integer> {

    User save(String username, String passwordHash, String fullName, Role role);

    Optional<User> findByUsername(String username);

    void updateProfile(int id, String fullName, String passwordHash) throws EntityNotFoundException;

    void updatePhoto(int id, String photoPath) throws EntityNotFoundException;
}