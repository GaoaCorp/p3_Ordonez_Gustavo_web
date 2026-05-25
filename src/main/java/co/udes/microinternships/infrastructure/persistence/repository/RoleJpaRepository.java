package co.udes.microinternships.infrastructure.persistence.repository;

import co.udes.microinternships.infrastructure.persistence.entity.RoleJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RoleJpaRepository extends JpaRepository<RoleJpaEntity, UUID> {
    Optional<RoleJpaEntity> findByName(String name);
    boolean existsByName(String name);

    @Query("""
        SELECT r FROM RoleJpaEntity r
        WHERE LOWER(r.name) LIKE LOWER(CONCAT('%', :term, '%'))
           OR LOWER(COALESCE(r.description,'')) LIKE LOWER(CONCAT('%', :term, '%'))
        """)
    List<RoleJpaEntity> searchByTerm(@Param("term") String term);
}
