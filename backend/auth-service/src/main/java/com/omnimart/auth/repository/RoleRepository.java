package com.omnimart.auth.repository;

import com.omnimart.auth.entity.Role;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RoleRepository extends JpaRepository<Role, Short> {

    public Optional<Role> findByName(String name);
}
