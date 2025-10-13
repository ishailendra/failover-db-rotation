package dev.techsphere.db.rotation.controller;

import dev.techsphere.db.rotation.Employee;
import dev.techsphere.db.rotation.config.FailoverRoutingDataSource;
import dev.techsphere.db.rotation.repo.EmployeeRepo;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/employees")
public class EmployeeController {

    private final EmployeeRepo repo;
    private final FailoverRoutingDataSource routingDataSource;

    public EmployeeController(EmployeeRepo repo, FailoverRoutingDataSource routingDataSource) {
        this.repo = repo;
        this.routingDataSource = routingDataSource;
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
}
