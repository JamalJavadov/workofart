package org.example.attproject.service;

import lombok.RequiredArgsConstructor;
import org.example.attproject.model.dto.attUserDto.AttUserMiniResponseDto;
import org.example.attproject.model.entity.AttUser;
import org.example.attproject.model.entity.Department;
import org.example.attproject.model.entity.Role;
import org.example.attproject.model.mapper.AttUserMapper;
import org.example.attproject.repository.AttUserRepository;
import org.example.attproject.repository.DepartmentRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class WorkerDetailsService {
    private final AttUserRepository attUserRepository;
    private final DepartmentRepository departmentRepository;
    private final AttUserMapper attUserMapper;

    public List<AttUserMiniResponseDto> getOwnWorkers(String email) {
        AttUser attUser = attUserRepository.findByEmail(email).orElseThrow();

        Set<Role> roles = attUser.getRoles();
        if (roles == null || roles.isEmpty()) {
            return Collections.emptyList();
        }

        Role mainRole = getMainRole(roles);
        if (mainRole == null) {
            return Collections.emptyList();
        }

        Department department = attUser.getDepartment();
        if (department == null) {
            return Collections.emptyList();
        }

        // Bütün alt departamentləri rekursiv şəkildə tap
        List<Department> departments = getAllSubDepartments(department);
        departments.add(department); // Öz departamentini də əlavə et

        // Departamentlərdəki bütün işçiləri tap
        List<AttUser> users = attUserRepository.findAll().stream()
                .filter(attUser1 -> {
                    if (attUser1 == null || attUser1.getDepartment() == null) {
                        return false;
                    }
                    return departments.contains(attUser1.getDepartment());
                }).toList();

        // Yalnız özündən aşağı rollu işçiləri qaytar
        return users.stream()
                .filter(attUser1 -> {
                    // Özünü buraxma
                    if (attUser1.getId().equals(attUser.getId())) {
                        return false;
                    }

                    if (attUser1.getRoles() == null || attUser1.getRoles().isEmpty()) {
                        return false;
                    }

                    Role userMainRole = getMainRole(attUser1.getRoles());
                    if (userMainRole == null) {
                        return false;
                    }

                    // Eyni rollu işçiləri buraxma
                    if (userMainRole.getId().equals(mainRole.getId())) {
                        return false;
                    }

                    // Yoxla ki, işçinin rolu sizin rolunuzun alt iyerarxiyasındadır
                    return isSubordinateRole(userMainRole, mainRole);
                })
                .map(attUserMapper::toMiniDto)
                .toList();
    }

    /**
     * Bir departamentin bütün alt departamentlərini rekursiv olaraq tapır
     */
    private List<Department> getAllSubDepartments(Department parentDepartment) {
        List<Department> allDepartments = departmentRepository.findAll();
        List<Department> subDepartments = new ArrayList<>();

        for (Department dept : allDepartments) {
            if (isSubDepartment(dept, parentDepartment, allDepartments)) {
                subDepartments.add(dept);
            }
        }

        return subDepartments;
    }

    /**
     * Bir departamentin başqa departamentin alt departamenti olub-olmadığını yoxlayır
     */
    private boolean isSubDepartment(Department dept, Department parentDept, List<Department> allDepartments) {
        if (dept == null || dept.getParentDepartment() == null) {
            return false;
        }

        Department current = dept;
        while (current.getParentDepartment() != null) {
            if (current.getParentDepartment().getId().equals(parentDept.getId())) {
                return true;
            }
            // Növbəti parent-ə keç
            current = current.getParentDepartment();
        }

        return false;
    }

    /**
     * Bir rolun başqa rolun altında (subordinate) olub-olmadığını yoxlayır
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
     * İstifadəçinin əsas rolunu tapır (USER və ADMIN rollarını istisna edir)
     */
    private Role getMainRole(Set<Role> roles) {
        for (Role role : roles) {
            if (role.getRole().equals("USER") || role.getRole().equals("ADMIN")) {
                continue;
            }
            return role;
        }
        return null;
    }
}
