package com.tech.wixblog.identity.user.repository;

import com.tech.wixblog.identity.user.domain.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface UserRepository
        extends JpaRepository<User, Long>, JpaSpecificationExecutor<User> {
    boolean existsByEmailIgnoreCase (String email);

    boolean existsByUsernameIgnoreCase (String username);

    Optional<User> findByEmailIgnoreCase (String email);

    Optional<User> findByUsernameIgnoreCase (String username);

    Optional<User> findByUsername (String username);

    Boolean existsByUsername (String username);

    @EntityGraph(attributePaths = {"profile", "roles"})
    Optional<User> findById (Long id);

    Boolean existsByEmail (String email);

    @Query("""
            SELECT u FROM User u
            JOIN FETCH u.profile p
            WHERE (LOWER(u.username) LIKE LOWER(CONCAT('%', :query, '%'))
               OR LOWER(p.firstName) LIKE LOWER(CONCAT('%', :query, '%'))
               OR LOWER(p.lastName) LIKE LOWER(CONCAT('%', :query, '%')))
            ORDER BY u.username ASC
            """)
    Page<User> searchPublicUsers (
            @Param("query") String query,
            Pageable pageable
                                 );

    boolean existsByUsernameAndIdNot (String username, Long id);

    boolean existsByEmailAndIdNot (String email, Long id);

    void deleteById (Long id);

    void deleteUserByEmail (String email);

    Optional<User> findByEmail (String email);

    //todo investigate the null results within the profile enitty when using left join
    /*@Query(
            value = """
                    SELECT u FROM User u
                    LEFT JOIN FETCH u.profile p
                    WHERE UPPER(p.firstName) LIKE UPPER(CONCAT('%', :keyword, '%'))
                       OR UPPER(p.lastName)  LIKE UPPER(CONCAT('%', :keyword, '%'))
                       OR UPPER(u.email)     LIKE UPPER(CONCAT('%', :keyword, '%'))
                       OR UPPER(u.username)  LIKE UPPER(CONCAT('%', :keyword, '%'))
                    """,
            countQuery = """
                    SELECT COUNT(u) FROM User u
                    LEFT JOIN u.profile p
                    WHERE UPPER(p.firstName) LIKE UPPER(CONCAT('%', :keyword, '%'))
                       OR UPPER(p.lastName)  LIKE UPPER(CONCAT('%', :keyword, '%'))
                       OR UPPER(u.email)     LIKE UPPER(CONCAT('%', :keyword, '%'))
                       OR UPPER(u.username)  LIKE UPPER(CONCAT('%', :keyword, '%'))
                    """
    )
    Page<User> searchByKeyword (@Param("keyword") String keyword, Pageable pageable);
*/
    @Query(
            value = """
                    SELECT u FROM User u
                    LEFT JOIN FETCH u.profile p
                    WHERE (p IS NOT NULL AND (UPPER(p.firstName) LIKE UPPER(CONCAT('%', :keyword, '%')) 
                                           OR UPPER(p.lastName) LIKE UPPER(CONCAT('%', :keyword, '%'))))
                       OR UPPER(u.email)     LIKE UPPER(CONCAT('%', :keyword, '%'))
                       OR UPPER(u.username)  LIKE UPPER(CONCAT('%', :keyword, '%'))
                    """,
            countQuery = """
                    SELECT COUNT(u) FROM User u
                    LEFT JOIN u.profile p
                    WHERE (p IS NOT NULL AND (UPPER(p.firstName) LIKE UPPER(CONCAT('%', :keyword, '%')) 
                                           OR UPPER(p.lastName) LIKE UPPER(CONCAT('%', :keyword, '%'))))
                       OR UPPER(u.email)     LIKE UPPER(CONCAT('%', :keyword, '%'))
                       OR UPPER(u.username)  LIKE UPPER(CONCAT('%', :keyword, '%'))
                    """
    )
    Page<User> searchByKeyword (@Param("keyword") String keyword, Pageable pageable);

    @EntityGraph(attributePaths = {"profile"})
    Page<User> findAll (Specification<User> spec, Pageable pageable);
}