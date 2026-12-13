package com.beautyzone.repository;

import com.beautyzone.entity.User;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);

    long countByRoles_Name(String roleName);

    List<User> findByRoles_NameOrderByFullNameAsc(String roleName);

    @Query("select u from User u join u.roles r where r.name = 'ROLE_CUSTOMER' and "
            + "(lower(u.fullName) like lower(concat('%', :q, '%')) "
            + "or lower(u.email) like lower(concat('%', :q, '%')) "
            + "or u.phone like concat('%', :q, '%')) order by u.createdAt desc")
    List<User> searchCustomers(@Param("q") String q);
}
