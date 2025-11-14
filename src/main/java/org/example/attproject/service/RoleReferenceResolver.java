package org.example.attproject.service;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.example.attproject.model.entity.Role;
import org.example.attproject.repository.RoleRepository;
import org.mapstruct.Named;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class RoleReferenceResolver {

    private final RoleRepository roleRepository;

    @Named("roleByIdOrNull")
    public Role roleByIdOrNull(Long id) {
        if (id == null) return null;
        return roleRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Parent role tapılmadı: " + id));
    }

}
