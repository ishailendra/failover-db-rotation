package dev.techsphere.failover.controller;

import dev.techsphere.failover.dto.EmployeeProjection;
import dev.techsphere.failover.dto.EmployeeRecord;
import dev.techsphere.failover.entity.Employee;
import dev.techsphere.failover.repo.EmployeeRepo;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/employees")
public class EmployeeController {

    private final EmployeeRepo repo;


    public EmployeeController(EmployeeRepo repo) {
        this.repo = repo;
    }

    @GetMapping
    public List<Employee> all() throws Exception {
        return repo.findAll();
    }

    @PostMapping
    public Employee add(@RequestBody Employee emp) {
        return repo.save(emp);
    }

    @PostMapping(value = "/insert/{name}/{dept}")
    public Employee addInsert(@PathVariable("name") String name, @PathVariable("dept") String dept) {
        return repo.insertEmp(name, dept);
    }

    @GetMapping("/{dept}")
    public List<EmployeeProjection> getByDept(@PathVariable(value = "dept") String dept) throws Exception {
        return repo.getEmployees(dept);
    }

    @GetMapping("/record/{dept}")
    public List<EmployeeRecord> getByDeptRecord(@PathVariable(value = "dept") String dept) throws Exception {
        return repo.getEmployeesRecord(dept);
    }
}
