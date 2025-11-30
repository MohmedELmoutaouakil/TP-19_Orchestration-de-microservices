package com.example.Voiture;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class VoitureController {

    @Autowired
    private VoitureRepository voitureRepository;

    @Autowired
    private ClientService clientService;

    // 1. Récupérer toutes les voitures (avec infos Clients)
    @GetMapping(value = "/voitures", produces = {"application/json"})
    public ResponseEntity<Object> findAll() {
        try {
            List<Voiture> voitures = voitureRepository.findAll();
            for (Voiture v : voitures) {
                // Remplissez l'objet transient "client" avec les données du microservice Client
                // ⚠️ Si votre méthode s'appelle getId_client(), modifiez la ligne ci-dessous
                v.setClient(clientService.clientById(v.getClientId()));
            }
            return ResponseEntity.ok(voitures);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Erreur lors de la récupération des voitures : " + e.getMessage());
        }
    }

    // 2. Récupérer une voiture par ID
    @GetMapping("/voitures/{id}")
    public ResponseEntity<Object> findById(@PathVariable Long id) {
        try {
            Voiture voiture = voitureRepository.findById(id)
                    .orElseThrow(() -> new Exception("Voiture introuvable avec l'ID " + id));

            // Récupération des infos du client distant
            // ⚠️ Vérifiez getClientId() vs getId_client()
            voiture.setClient(clientService.clientById(voiture.getClientId()));

            return ResponseEntity.ok(voiture);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Voiture introuvable");
        }
    }

    // 3. Récupérer les voitures d'un client spécifique
    @GetMapping("/voitures/client/{id}")
    public ResponseEntity<List<Voiture>> findByClient(@PathVariable Long id) {
        try {
            Client client = clientService.clientById(id);
            if (client != null) {
                // Cette méthode doit exister dans votre VoitureRepository
                List<Voiture> voitures = voitureRepository.findByClientId(id);
                return ResponseEntity.ok(voitures);
            } else {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    // 4. Enregistrer une nouvelle voiture pour un client
    @PostMapping("/voitures/{clientId}")
    public ResponseEntity<Object> save(@PathVariable Long clientId, @RequestBody Voiture voiture) {
        try {
            // Vérifier si le client existe avant d'enregistrer
            Client client = clientService.clientById(clientId);

            if (client != null) {
                // On associe l'ID du client à la voiture
                // ⚠️ Vérifiez setClientId() vs setId_client()
                voiture.setClientId(clientId);

                // On met l'ID de la voiture à null pour forcer la création (et non la mise à jour)
                voiture.setId(null);

                Voiture savedVoiture = voitureRepository.save(voiture);

                // On remet l'objet client pour la réponse JSON
                savedVoiture.setClient(client);

                return ResponseEntity.ok(savedVoiture);
            } else {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("Client introuvable avec l'ID : " + clientId);
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Erreur lors de l'enregistrement : " + e.getMessage());
        }
    }

    // 5. Mettre à jour une voiture existante
    @PutMapping("/voitures/{id}")
    public ResponseEntity<Object> update(@PathVariable Long id, @RequestBody Voiture updatedVoiture) {
        try {
            Voiture existingVoiture = voitureRepository.findById(id)
                    .orElseThrow(() -> new Exception("Voiture introuvable avec l'ID : " + id));

            // Mise à jour partielle (uniquement si les champs ne sont pas vides)
            if (updatedVoiture.getMatricule() != null && !updatedVoiture.getMatricule().isEmpty()) {
                existingVoiture.setMatricule(updatedVoiture.getMatricule());
            }
            if (updatedVoiture.getMarque() != null && !updatedVoiture.getMarque().isEmpty()) {
                existingVoiture.setMarque(updatedVoiture.getMarque());
            }
            if (updatedVoiture.getModel() != null && !updatedVoiture.getModel().isEmpty()) {
                existingVoiture.setModel(updatedVoiture.getModel());
            }
            // Possibilité de changer le propriétaire si fourni
            if (updatedVoiture.getClientId() != null) {
                existingVoiture.setClientId(updatedVoiture.getClientId());
            }

            Voiture savedVoiture = voitureRepository.save(existingVoiture);
            return ResponseEntity.ok(savedVoiture);

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Erreur lors de la mise à jour : " + e.getMessage());
        }
    }
}