package com.practice.employee;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@RestController
@RequestMapping("/api/employees")
public class EmployeeController {
  private final Map<Long, Employee> employees = new ConcurrentHashMap<>();
  private final AtomicLong ids = new AtomicLong();
  @GetMapping public List<Employee> all() { return employees.values().stream().sorted(Comparator.comparing(Employee::id)).toList(); }
  @GetMapping("/{id}") public Employee get(@PathVariable Long id) {
    Employee e = employees.get(id); if (e == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Employee not found"); return e;
  }
  @PostMapping @ResponseStatus(HttpStatus.CREATED) public Employee create(@Valid @RequestBody Employee input) {
    long id = ids.incrementAndGet(); Employee e = new Employee(id, input.name(), input.email(), input.role()); employees.put(id, e); return e;
  }
  @PutMapping("/{id}") public Employee update(@PathVariable Long id, @Valid @RequestBody Employee input) {
    if (!employees.containsKey(id)) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Employee not found");
    Employee e = new Employee(id, input.name(), input.email(), input.role()); employees.put(id, e); return e;
  }
  @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void delete(@PathVariable Long id) {
    if (employees.remove(id) == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Employee not found");
  }
}
