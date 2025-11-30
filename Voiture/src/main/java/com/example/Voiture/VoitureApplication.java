package com.example.Voiture;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
@EnableFeignClients
@EnableDiscoveryClient
public class VoitureApplication {

	public static void main(String[] args) {
		SpringApplication.run(VoitureApplication.class, args);
	}

	@Bean
	CommandLineRunner initialiserBaseH2(VoitureRepository voitureRepository, ClientService clientService) {
		return args -> {
			try {
				// 1. Récupération des clients distants
				// Assurez-vous que le SERVICE-CLIENT est démarré et contient ces IDs
				Client c1 = clientService.clientById(2L);
				Client c2 = clientService.clientById(1L);

				// Affichage pour debug
				System.out.println("**************************");
				System.out.println("Client récupéré (ID 1) : " + c2.getNom());
				System.out.println("Client récupéré (ID 2) : " + c1.getNom());
				System.out.println("**************************");

				// 2. Enregistrement des voitures
				// ATTENTION : Le premier paramètre (ID) DOIT être null pour @GeneratedValue

				voitureRepository.save(new Voiture(null, "Toyota", "A 25 333", "Corolla", 1L, c2));
				voitureRepository.save(new Voiture(null, "Renault", "B 6 3456", "Megane", 1L, c2));
				voitureRepository.save(new Voiture(null, "Peugeot", "A 55 4444", "301", 2L, c1));

				System.out.println("✅ Base de données H2 initialisée avec succès !");

			} catch (Exception e) {
				// Gestion propre de l'erreur sans crasher l'app si le service Client est absent
				System.err.println("❌ Erreur lors de l'initialisation des données : " + e.getMessage());
				// e.printStackTrace(); // Décommentez pour voir tout le détail
			}
		};
	}
}