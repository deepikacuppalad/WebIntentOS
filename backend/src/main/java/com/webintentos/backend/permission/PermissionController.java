
package com.webintentos.backend.permission;

import java.util.Map;
import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/permissions")
@CrossOrigin(origins = "http://localhost:5173")
public class PermissionController {

    private final RolePermissionService rolePermissionService;

    public PermissionController(
            RolePermissionService rolePermissionService) {
        this.rolePermissionService = rolePermissionService;
    }

    @GetMapping("/{role}")
    public Map<String, Object> getRolePermissions(
            @PathVariable String role) {

        try {
            UserRole userRole = UserRole.valueOf(role.toUpperCase());

            Set<Permission> permissions =
                    rolePermissionService.getPermissions(userRole);

            return Map.of(
                    "role", userRole,
                    "permissions", permissions
            );

        } catch (IllegalArgumentException exception) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid role. Use ADMIN or USER."
            );
        }
    }
}
