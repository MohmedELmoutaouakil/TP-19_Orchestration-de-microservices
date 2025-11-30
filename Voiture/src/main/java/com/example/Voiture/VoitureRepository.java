package com.example.Voiture;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface VoitureRepository extends JpaRepository<Voiture, Long> {

    // Correct : basé sur le champ clientId
    List<Voiture> findByClientId(Long clientId);
}
