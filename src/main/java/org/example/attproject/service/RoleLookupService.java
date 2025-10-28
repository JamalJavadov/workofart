package org.example.attproject.service;

import lombok.RequiredArgsConstructor;
import org.example.attproject.model.entity.Role;
import org.example.attproject.repository.RoleRepository;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class RoleLookupService {
    private final RoleRepository roleRepository;

    public Set<Role> toEntitiesByIds (List<Long> ids) {
        if (ids == null || ids.isEmpty()) {return Collections.emptySet();}

        List<Long> distinct = ids.stream().distinct().toList();

        List<Role> roles = roleRepository.findAllById(distinct);

        if(roles.size() != distinct.size()) {throw new IllegalArgumentException("Rollar Tapilmadi");}

        return new HashSet<>(roles);
    }
}
