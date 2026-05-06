package pres.david.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pres.david.model.UserSession;

public interface SessionRepository extends JpaRepository<UserSession, String> {
}