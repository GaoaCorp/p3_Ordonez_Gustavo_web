package co.udes.microinternships.infrastructure.persistence.repository;

import co.udes.microinternships.infrastructure.persistence.entity.UserJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UserJpaRepository extends JpaRepository<UserJpaEntity, UUID> {
    Optional<UserJpaEntity> findByEmailIgnoreCase(String email);
    boolean existsByEmailIgnoreCase(String email);

    @Query("""
        SELECT u FROM UserJpaEntity u
        WHERE LOWER(u.firstName) LIKE LOWER(CONCAT('%', :term, '%'))
           OR LOWER(u.lastName)  LIKE LOWER(CONCAT('%', :term, '%'))
           OR LOWER(u.email)     LIKE LOWER(CONCAT('%', :term, '%'))
        """)
    List<UserJpaEntity> searchByTerm(@Param("term") String term);
}
