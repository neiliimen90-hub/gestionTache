package com.devsecops.gestiontaches.service;

import com.devsecops.gestiontaches.entity.Statut;
import com.devsecops.gestiontaches.entity.Tache;
import com.devsecops.gestiontaches.repository.TacheRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class TacheService {

    private final TacheRepository repository;

    public TacheService(TacheRepository repository) {
        this.repository = repository;
    }

    public List<Tache> getAll() {
        return repository.findAll();
    }

    public Tache getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Tâche introuvable"));
    }

    public Tache create(Tache tache) {
        if (tache.getStatut() == null) {
            tache.setStatut(Statut.A_FAIRE);
        }
        tache.setId(null);
        return repository.save(tache);
    }

    public Tache update(Long id, Tache details) {
        Tache tache = getById(id);
        tache.setTitre(details.getTitre());
        tache.setDescription(details.getDescription());
        if (details.getStatut() != null) {
            tache.setStatut(details.getStatut());
        }
        return repository.save(tache);
    }

    public void delete(Long id) {
        Tache tache = getById(id);
        repository.delete(tache);
    }
}
