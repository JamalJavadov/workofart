package org.example.attproject.repository;


import jakarta.transaction.Transactional;
import org.example.attproject.model.entity.AttUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AttUserRepository extends JpaRepository<AttUser,Long> {
    Optional<AttUser> findByEmail(String email);
    void deleteByEmail(String email);

    @Modifying
    @Transactional
    @Query("delete from AttUser r where r.id = :id")
    int deleteByIdReturningCount(long id);

    Optional<AttUser> findByUserNameAtt(String userNameAtt);
}
