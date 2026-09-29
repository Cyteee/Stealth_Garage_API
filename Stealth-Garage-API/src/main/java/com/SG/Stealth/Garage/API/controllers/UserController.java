package com.SG.Stealth.Garage.API.controllers;

import com.SG.Stealth.Garage.API.entities.User;
import com.SG.Stealth.Garage.API.services.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.stream.Collectors;

@Tag(name = "User Management", description = "Endpoints for managing users securely")
@RestController
@RequestMapping(value = "/users")
public class UserController {

    @Autowired
    private UserService userService;

    @Operation(summary = "Find all users", description = "Find all users in the database")
    @ApiResponse(responseCode = "200", description = "Found successfully")
    @ApiResponse(responseCode = "400", description = "Invalid input data")
    @GetMapping
    public ResponseEntity<List<UserService.UserResponseDTO>> findAll() {
        List<UserService.UserResponseDTO> listDto = userService.findAll().stream()
                .map(UserService.UserResponseDTO::new)
                .collect(Collectors.toList());
        return ResponseEntity.ok(listDto);
    }

    @Operation(summary = "Find a user by ID", description = "Find a user by ID in the database")
    @ApiResponse(responseCode = "200", description = "Found successfully")
    @ApiResponse(responseCode = "400", description = "Invalid input data")
    @ApiResponse(responseCode = "404", description = "Resource not found")
    @GetMapping(value = "/{id}")
    public ResponseEntity<UserService.UserResponseDTO> findById(@PathVariable Long id){
        User obj = userService.findById(id);
        return ResponseEntity.ok().body(new UserService.UserResponseDTO(obj));
    }

    @Operation(summary = "Create a new user", description = "Create a user in the database")
    @ApiResponse(responseCode = "201", description = "User created successfully")
    @ApiResponse(responseCode = "400", description = "Invalid input data")
    @ApiResponse(responseCode = "404", description = "Resource not found")
    @PostMapping
    public ResponseEntity<Void> insert(@RequestBody UserService.UserRequestDTO dto) {
        User obj = new User(null, dto.name(), dto.email(), dto.phoneNumber(), dto.password());
        obj = userService.insert(obj);
        URI uri = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}")
                .buildAndExpand(obj.getId()).toUri();
        return ResponseEntity.created(uri).build();
    }

    @Operation(summary = "Update a user", description = "Update a user in the database")
    @ApiResponse(responseCode = "204", description = "Updated successfully")
    @ApiResponse(responseCode = "400", description = "Invalid input data")
    @ApiResponse(responseCode = "403", description = "Forbidden")
    @ApiResponse(responseCode = "404", description = "Resource not found")
    @PutMapping(value = "/{id}")
    public ResponseEntity<Void> update(
            @PathVariable Long id,
            @RequestBody UserService.UserRequestDTO dto,
            @AuthenticationPrincipal User loggedUser){
        User obj = new User(null, dto.name(), dto.email(), dto.phoneNumber(), null);
        userService.update(id, obj, loggedUser);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Delete a user", description = "Delete a user in the database")
    @ApiResponse(responseCode = "204", description = "Deleted successfully")
    @ApiResponse(responseCode = "400", description = "Invalid input data")
    @ApiResponse(responseCode = "403", description = "Forbidden")
    @ApiResponse(responseCode = "404", description = "Resource not found")
    @DeleteMapping(value = "/{id}")
    public ResponseEntity<Void> delete(
            @PathVariable Long id,
            @AuthenticationPrincipal User loggedUser){
        userService.delete(id, loggedUser);
        return ResponseEntity.noContent().build();
    }
}
