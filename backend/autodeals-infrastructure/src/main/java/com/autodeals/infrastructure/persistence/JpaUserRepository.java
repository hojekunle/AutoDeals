package com.autodeals.infrastructure.persistence;

import com.autodeals.application.port.UserRepository;
import com.autodeals.domain.entity.User;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface JpaUserRepository extends JpaRepository<User, UUID>, UserRepository {
}
