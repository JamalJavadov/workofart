package org.example.attproject.repository;

import jakarta.transaction.Transactional;
import org.example.attproject.model.entity.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface RoleRepository extends JpaRepository<Role,Long> {

    @Modifying
    @Transactional
    @Query("delete from Role r where r.id = :id")
    int deleteByIdReturningCount(@Param("id") Long id);
}
