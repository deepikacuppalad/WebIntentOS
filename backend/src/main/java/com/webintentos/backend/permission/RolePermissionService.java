
package com.webintentos.backend.permission;

import java.util.EnumSet;
import java.util.Set;

import org.springframework.stereotype.Service;

@Service
public class RolePermissionService {

    public Set<Permission> getPermissions(UserRole role) {

        if (role == null) {
            return EnumSet.noneOf(Permission.class);
        }

        switch (role) {

            case ADMIN:
                return EnumSet.allOf(Permission.class);

            case USER:
                return EnumSet.of(
                        Permission.VIEW_TASKS,
                        Permission.CREATE_TASK,
                        Permission.VIEW_EXECUTION_HISTORY
                );

            default:
                return EnumSet.noneOf(Permission.class);
        }
    }

    public boolean hasPermission(
            UserRole role,
            Permission permission) {

        return getPermissions(role).contains(permission);
    }
}
