package org.delcom.ifs25035springboottuturtoba.usecase;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.delcom.ifs25035springboottuturtoba.domain.entity.Partuturan;
import org.delcom.ifs25035springboottuturtoba.domain.entity.Role;
import org.delcom.ifs25035springboottuturtoba.domain.entity.RulePartuturan;
import org.delcom.ifs25035springboottuturtoba.domain.entity.User;
import org.delcom.ifs25035springboottuturtoba.domain.exception.EntityNotFoundException;
import org.delcom.ifs25035springboottuturtoba.domain.repository.IPartuturanRepository;
import org.delcom.ifs25035springboottuturtoba.domain.repository.IRulePartuturanRepository;
import org.delcom.ifs25035springboottuturtoba.domain.repository.IUserRepository;

/** Repository di memori untuk tes use case, supaya tes tidak butuh database atau Mockito. */
final class RepoPalsu {

    private RepoPalsu() {
    }

    static final class Pengguna implements IUserRepository {
        private final List<User> data = new ArrayList<>();
        private int berikutnya = 1;

        @Override
        public List<User> findAll() {
            return List.copyOf(data);
        }

        @Override
        public User findById(Integer id) throws EntityNotFoundException {
            return data.stream().filter(u -> u.id() == id).findFirst()
                    .orElseThrow(() -> new EntityNotFoundException("Pengguna tidak ada"));
        }

        @Override
        public User update(User entity) throws EntityNotFoundException {
            ganti(entity);
            return entity;
        }

        @Override
        public void delete(Integer id) throws EntityNotFoundException {
            data.remove(findById(id));
        }

        @Override
        public User save(String username, String passwordHash, String fullName, Role role) {
            User baru = new User(berikutnya++, username, passwordHash, fullName, role, null);
            data.add(baru);
            return baru;
        }

        @Override
        public Optional<User> findByUsername(String username) {
            return data.stream().filter(u -> u.username().equals(username)).findFirst();
        }

        @Override
        public void updateProfile(int id, String fullName, String passwordHash) throws EntityNotFoundException {
            ganti(findById(id).denganProfil(fullName, passwordHash));
        }

        @Override
        public void updatePhoto(int id, String photoPath) throws EntityNotFoundException {
            ganti(findById(id).denganFoto(photoPath));
        }

        private void ganti(User baru) throws EntityNotFoundException {
            User lama = findById(baru.id());
            data.set(data.indexOf(lama), baru);
        }
    }

    static final class Istilah implements IPartuturanRepository {
        private final List<Partuturan> data;

        Istilah(List<Partuturan> data) {
            this.data = data;
        }

        @Override
        public List<Partuturan> findAll() {
            return data;
        }

        @Override
        public Partuturan findById(String id) throws EntityNotFoundException {
            return data.stream().filter(p -> p.idTutur().equals(id)).findFirst()
                    .orElseThrow(() -> new EntityNotFoundException("Istilah tidak ada"));
        }

        @Override
        public Partuturan update(Partuturan entity) {
            return entity;
        }

        @Override
        public void delete(String id) {
            data.removeIf(p -> p.idTutur().equals(id));
        }

        @Override
        public Partuturan save(Partuturan partuturan) {
            data.add(partuturan);
            return partuturan;
        }
    }

    static final class Aturan implements IRulePartuturanRepository {
        private final List<RulePartuturan> data;

        Aturan(List<RulePartuturan> data) {
            this.data = data;
        }

        @Override
        public List<RulePartuturan> findAll() {
            return data;
        }

        @Override
        public RulePartuturan findById(String id) throws EntityNotFoundException {
            return data.stream().filter(r -> r.idRule().equals(id)).findFirst()
                    .orElseThrow(() -> new EntityNotFoundException("Aturan tidak ada"));
        }

        @Override
        public RulePartuturan update(RulePartuturan entity) {
            return entity;
        }

        @Override
        public void delete(String id) {
            data.removeIf(r -> r.idRule().equals(id));
        }

        @Override
        public RulePartuturan save(RulePartuturan rule) {
            data.add(rule);
            return rule;
        }
    }
}