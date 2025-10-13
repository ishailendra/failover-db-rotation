package dev.techsphere.db.rotation.repo;

import dev.techsphere.db.rotation.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface EmployeeRepo extends JpaRepository<Employee, Long> {

    @Query(value = "INSERT INTO EMPLOYEE ('NAME', 'DEPARTMENT') VALUES (:name, :dept)", nativeQuery = true)
    Employee insertEmp(@Param("name") String name, @Param("dept") String dept);
}
