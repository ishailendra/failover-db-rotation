package dev.techsphere.failover.repo;

import dev.techsphere.failover.dto.EmployeeProjection;
import dev.techsphere.failover.dto.EmployeeRecord;
import dev.techsphere.failover.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface EmployeeRepo extends JpaRepository<Employee, Long> {

    @Query(value = "INSERT INTO EMPLOYEE ('NAME', 'DEPARTMENT') VALUES (:name, :dept)", nativeQuery = true)
    Employee insertEmp(@Param("name") String name, @Param("dept") String dept);

    @Query(value = "SELECT name AS name, department as dept from employee where department = :dept", nativeQuery = true)
    List<EmployeeProjection> getEmployees(@Param("dept") String dept);

    @Query(value = "SELECT name AS name, department as dept from employee where department = :dept", nativeQuery = true)
    List<EmployeeRecord> getEmployeesRecord(@Param("dept") String dept);
}
