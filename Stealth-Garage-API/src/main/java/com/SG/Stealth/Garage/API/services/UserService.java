package com.SG.Stealth.Garage.API.services;

import com.SG.Stealth.Garage.API.controllers.exceptions.DatabaseException;
import com.SG.Stealth.Garage.API.controllers.exceptions.ResourceNotFoundException;
import com.SG.Stealth.Garage.API.entities.User;
import com.SG.Stealth.Garage.API.entities.enums.UserRole;
import com.SG.Stealth.Garage.API.repositories.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UserService {

    private UserRepository repository;
    private PasswordEncoder passwordEncoder;
    private List<String> adminEmails;

    public record UserRequestDTO(String name, String email, String phoneNumber, String password) {}

    public record UserResponseDTO(Long id, String name, String email, String phoneNumber, UserRole role) {
        public UserResponseDTO(User user) {
            this(user.getId(), user.getName(), user.getEmail(), user.getPhoneNumber(), user.getRole());
        }
    }

    public UserService(UserRepository repository,
                       PasswordEncoder passwordEncoder,
                       @Value("${admin.emails}") List<String> adminEmails) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
        this.adminEmails = adminEmails;
    }

    public List<User> findAll() {
        return repository.findAll();
    }

    public User findById(Long id) {
        Optional<User> obj = repository.findById(id);
        return obj.orElseThrow(() -> new ResourceNotFoundException(id));
    }

    public User insert(User obj) {
        if (obj.getEmail() == null || obj.getEmail().isBlank()) {
            throw new DatabaseException("Email is required.");
        }
        if (repository.findByEmail(obj.getEmail()) != null) {
            throw new DatabaseException("Email already registered.");
        }
        obj.setPassword(passwordEncoder.encode(obj.getPassword()));
        if (adminEmails.contains(obj.getEmail())) {
            obj.setRole(UserRole.ADMIN);
        } else {
            obj.setRole(UserRole.USER);
        }
        return repository.save(obj);
    }

    public User update(Long id, User obj, User loggedUser){
        if (!id.equals(loggedUser.getId()) && loggedUser.getRole() != UserRole.ADMIN) {
            throw new RuntimeException("Access Denied: You do not have permission to modify this account.");
        }
        try {
            User entity = repository.getReferenceById(id);
            updateData(entity, obj);
            return repository.save(entity);
        } catch (EntityNotFoundException e){
            throw new ResourceNotFoundException(id);
        }
    }

    private void updateData(User entity, User obj){
        entity.setName(obj.getName());
        entity.setEmail(obj.getEmail());
        entity.setPhoneNumber(obj.getPhoneNumber());
    }

    public void delete(Long id, User loggedUser){
        if (!id.equals(loggedUser.getId()) && loggedUser.getRole() != UserRole.ADMIN) {
            throw new RuntimeException("Access Denied: You do not have permission to delete this account.");
        }
        try {
            repository.deleteById(id);
        } catch (EmptyResultDataAccessException e){
            throw new ResourceNotFoundException(id);
        } catch (DataIntegrityViolationException e){
            throw new DatabaseException("Cannot delete user. Data integrity violation.");
        }
    }
}