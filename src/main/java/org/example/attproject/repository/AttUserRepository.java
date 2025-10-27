package org.example.attproject.repository;


import org.example.attproject.model.entity.AttUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AttUserRepository extends JpaRepository<AttUser,Long> {
    Optional<AttUser> findByEmail(String email);
    void deleteByEmail(String email);



    Optional<AttUser> findByUserNameAtt(String userNameAtt);
}
