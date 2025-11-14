package org.example.attproject.service;

import lombok.RequiredArgsConstructor;
import org.example.attproject.model.entity.AttUser;
import org.example.attproject.model.entity.Department;
import org.example.attproject.model.entity.Role;
import org.example.attproject.repository.AttUserRepository;
import org.example.attproject.repository.DepartmentRepository;
import org.example.attproject.repository.RoleRepository;
import org.mapstruct.Named;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class RoleLookupService {
    private final RoleRepository roleRepository;
    private final AttUserRepository attUserRepository;
    private final DepartmentRepository departmentRepository;

    @Named("toEntitiesByIds")
    public Set<Role> toEntitiesByIds (List<Long> ids)
    {
        if (ids == null || ids.isEmpty()) {return Collections.emptySet();}

        List<Long> distinct = ids.stream().distinct().toList();

        List<Role> roles = roleRepository.findAllById(distinct);

        if(roles.size() != distinct.size()) {throw new IllegalArgumentException("Rollar Tapilmadi");}

        return new HashSet<>(roles);
    }

    @Named("getDepartment")
    public Department getDepartment(Long id) {
        if (id == null) return null;
        return departmentRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Department not found"));
    }

    @Named("getUser")
    public AttUser getUser(Long id) {
        if (id == null) return null;
        return attUserRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Manager not found"));
    }
}
