package org.example.attproject.service;

import lombok.RequiredArgsConstructor;
import org.example.attproject.model.dto.attUserDto.AttUserResponseDto;
import org.example.attproject.model.entity.AttUser;
import org.example.attproject.model.entity.Department;
import org.example.attproject.model.entity.Role;
import org.example.attproject.model.mapper.AttUserMapper;
import org.example.attproject.repository.AttUserRepository;
import org.example.attproject.repository.DepartmentRepository;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class WorkerService {
    private final AttUserRepository attUserRepository;
    private final DepartmentRepository departmentRepository;
    private final AttUserMapper attUserMapper;

    public List<AttUserResponseDto> getOwnWorkers(String email) {
        AttUser manager = attUserRepository.findByEmail(email)
                .orElseThrow(() -> new NoSuchElementException("User not found"));

        Role mainRole = getMainRole(manager.getRoles());
        if (mainRole == null || manager.getDepartment() == null) {
            return Collections.emptyList();
        }

        // 1. Bütün departmentləri bir dəfə yüklə və Map-ə çevir
        Map<Long, Department> departmentMap = departmentRepository.findAll().stream()
                .collect(Collectors.toMap(Department::getId, dept -> dept));

        // 2. Alt departamentləri tap
        Set<Long> subordinateDeptIds = new HashSet<>();
        subordinateDeptIds.add(manager.getDepartment().getId());
        collectSubDepartments(manager.getDepartment().getId(), departmentMap, subordinateDeptIds);

        // 3. Bir stream ilə filter et və DTO-ya çevir
        return attUserRepository.findAll().stream()
                .filter(user -> !user.getId().equals(manager.getId()))
                .filter(user -> user.getDepartment() != null
                        && subordinateDeptIds.contains(user.getDepartment().getId()))
                .filter(user -> {
                    Role userRole = getMainRole(user.getRoles());
                    return userRole != null
                            && !userRole.getId().equals(mainRole.getId())
                            && isSubordinateRole(userRole, mainRole);
                })
                .map(attUserMapper::toDto)
                .toList();
    }

    /**
     * Bütün alt departamentləri rekursiv olaraq Set-ə əlavə edir
     */
    private void collectSubDepartments(Long parentId, Map<Long, Department> deptMap, Set<Long> result) {
        deptMap.values().stream()
                .filter(dept -> dept.getParentDepartment() != null
                        && dept.getParentDepartment().getId().equals(parentId))
                .forEach(dept -> {
                    if (result.add(dept.getId())) {
                        collectSubDepartments(dept.getId(), deptMap, result);
                    }
                });
    }

    /**
     * Bir rolun başqa rolun altında olub-olmadığını yoxlayır
     */
    private boolean isSubordinateRole(Role userRole, Role managerRole) {
        if (userRole == null || managerRole == null) {
            return false;
        }

        Role currentRole = userRole;
        while (currentRole.getParentRole() != null) {
            if (currentRole.getParentRole().getId().equals(managerRole.getId())) {
                return true;
            }
            currentRole = currentRole.getParentRole();
        }

        return false;
    }

    /**
     * İstifadəçinin əsas rolunu tapır (USER və ADMIN istisna edilir)
     */
    private Role getMainRole(Set<Role> roles) {
        if (roles == null || roles.isEmpty()) {
            return null;
        }

        return roles.stream()
                .filter(role -> !"USER".equals(role.getRole()) && !"ADMIN".equals(role.getRole()))
                .findFirst()
                .orElse(null);
    }
}