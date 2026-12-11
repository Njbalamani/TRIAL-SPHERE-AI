package com.trialsphere.repository;
import com.trialsphere.domain.*; import org.springframework.data.jpa.repository.JpaRepository; import java.util.Optional;
public interface RoleRepository extends JpaRepository<Role, Long> { Optional<Role> findByName(RoleName name); }
