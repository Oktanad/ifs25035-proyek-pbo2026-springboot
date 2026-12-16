package org.delcom.ifs25035springboottuturtoba.usecase;

import org.delcom.ifs25035springboottuturtoba.domain.entity.Role;
import org.delcom.ifs25035springboottuturtoba.domain.entity.User;
import org.delcom.ifs25035springboottuturtoba.domain.exception.EntityNotFoundException;
import org.delcom.ifs25035springboottuturtoba.domain.repository.IUserRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Repository user di memori, dipakai tes use case tanpa database. */
final class FakeUserRepository implements IUserRepository {

    private final List<User> data = new ArrayList<>();
    private int berikutnya = 1;

    @Override
    public User save(String username, String passwordHash, String fullName, Role role) {
        User user = new User(berikutnya++, username, passwordHash, fullName, role, null);
        data.add(user);
        return user;
    }

    @Override
    public Optional<User> findByUsername(String username) {
        return data.stream().filter(u -> u.getUsername().equals(username)).findFirst();
    }

    @Override
    public void updateProfile(int id, String fullName, String passwordHash) throws EntityNotFoundException {
        User user = findById(id);
        user.setFullName(fullName);
        user.setPasswordHash(passwordHash);
    }

    @Override
    public void updatePhoto(int id, String photoPath) throws EntityNotFoundException {
        findById(id).setPhotoPath(photoPath);
    }

    @Override
    public List<User> findAll() {
        return List.copyOf(data);
    }

    @Override
    public User findById(Integer id) throws EntityNotFoundException {
        return data.stream().filter(u -> u.getId() == id).findFirst()
                .orElseThrow(() -> new EntityNotFoundException("User " + id + " tidak ditemukan"));
    }

    @Override
    public User update(User user) {
        return user;
    }

    @Override
    public void delete(Integer id) {
        data.removeIf(u -> u.getId() == id);
    }
}
