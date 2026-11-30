package com.devsecops.gestiontaches.controller;

import com.devsecops.gestiontaches.entity.Tache;
import com.devsecops.gestiontaches.service.TacheService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/taches")
@CrossOrigin
public class TacheController {

    private final TacheService service;

    public TacheController(TacheService service) {
        this.service = service;
    }

    @GetMapping
    public List<Tache> getAll() {
        return service.getAll();
    }

    @GetMapping("/{id}")
    public Tache getById(@PathVariable Long id) {
        return service.getById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Tache create(@Valid @RequestBody Tache tache) {
        return service.create(tache);
    }

    @PutMapping("/{id}")
    public Tache update(@PathVariable Long id, @Valid @RequestBody Tache tache) {
        return service.update(id, tache);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
// Controller responsible for managing tasks (CRUD operations)
