package dev.techsphere.db.rotation.controller;

import dev.techsphere.db.rotation.Employee;
import dev.techsphere.db.rotation.config.FailoverRoutingDataSource;
import dev.techsphere.db.rotation.repo.EmployeeRepo;
import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/employees")
public class EmployeeController {

    private final EmployeeRepo repo;
    private final FailoverRoutingDataSource routingDataSource;
    private EntityManager entityManager;

    public EmployeeController(EmployeeRepo repo, FailoverRoutingDataSource routingDataSource, EntityManager entityManager) {
        this.repo = repo;
        this.routingDataSource = routingDataSource;
        this.entityManager = entityManager;
    }

    @GetMapping
    public List<Employee> all() throws Exception {
        System.out.println("Currently using DB: " + routingDataSource.getCurrent());
        return repo.findAll();
    }

    @GetMapping("/whichdb")
    public String currentDB() {
        return "Currently using DB: " + routingDataSource.getCurrent();
    }

    @PostMapping
    public Employee add(@RequestBody Employee emp) {
        return repo.save(emp);
    }

    @PostMapping(value = "/insert/{name}/{dept}")
    public Employee addInsert(@PathVariable("name") String name, @PathVariable("dept") String dept) {
        return repo.insertEmp(name, dept);
    }

    @PostMapping(value = "/qinsert/{name}/{dept}")
    public int addPrepStmt(@PathVariable("name") String name, @PathVariable("dept") String dept) {
        String sql = "INSERT INTO EMPLOYEE ('NAME', 'DEPARTMENT') VALUES (:name, :dept)";

        // Create query
        Query query = entityManager.createNativeQuery(sql);

        // Set the parameter
        query.setParameter("name", name);
        query.setParameter("dept", dept);

        // Execute the query
        return query.executeUpdate();

    }
}
