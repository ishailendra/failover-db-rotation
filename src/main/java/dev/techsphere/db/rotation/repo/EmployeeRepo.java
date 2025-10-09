package dev.techsphere.db.rotation.repo;

import dev.techsphere.db.rotation.Employee;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EmployeeRepo extends JpaRepository<Employee, Long> {

}
