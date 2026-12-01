package cp.campus.campustech.repository;

import cp.campus.campustech.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {
}
