package org.example.attproject.repository;

import jakarta.transaction.Transactional;
import org.example.attproject.model.entity.Department;
import org.example.attproject.model.entity.UserFile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface UserFileRepository extends JpaRepository<UserFile, Long> {


    @Modifying
    @Transactional
    Integer deleteUserFileById(Long id);

    @Query(
            value = """
              select distinct uf
              from UserFile uf
              join uf.departments d
              where d = :dept and (uf.deleted = false or uf.deleted is null)
              """,
            countQuery = """
              select count(distinct uf)
              from UserFile uf
              join uf.departments d
              where d = :dept and (uf.deleted = false or uf.deleted is null)
              """
    )
    Page<UserFile> findByDepartment(@Param("dept") Department dept, Pageable pageable);

}
