package com.devsecops.gestiontaches.repository;

import com.devsecops.gestiontaches.entity.Tache;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TacheRepository extends JpaRepository<Tache, Long> {
}
