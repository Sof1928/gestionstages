package tn.iit.gestionstages.service;

import java.nio.charset.StandardCharsets;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import tn.iit.gestionstages.entity.Utilisateur;
import tn.iit.gestionstages.exception.ChampInvalideException;
import tn.iit.gestionstages.repository.UtilisateurRepository;

/** Règles communes aux comptes des étudiants et des enseignants. */
@Component
class GestionComptes {

	// Limite de l'algorithme BCrypt, en octets et non en caractères.
	private static final int TAILLE_MAX_BCRYPT = 72;

	private final UtilisateurRepository utilisateurs;

	private final PasswordEncoder encodeur;

	GestionComptes(UtilisateurRepository utilisateurs, PasswordEncoder encodeur) {
		this.utilisateurs = utilisateurs;
		this.encodeur = encodeur;
	}

	void verifierEmailDisponible(String email) {
		if (utilisateurs.existsByEmail(Utilisateur.normaliserEmail(email))) {
			throw new ChampInvalideException("email", "Cet email est déjà utilisé.");
		}
	}

	String hacher(String motDePasse) {
		if (motDePasse == null || motDePasse.isBlank()) {
			throw new ChampInvalideException("motDePasse", "Le mot de passe est obligatoire.");
		}
		if (motDePasse.getBytes(StandardCharsets.UTF_8).length > TAILLE_MAX_BCRYPT) {
			throw new ChampInvalideException("motDePasse", "Le mot de passe est trop long.");
		}
		return encodeur.encode(motDePasse);
	}

	/** Un mot de passe vide conserve l'actuel. */
	void modifier(Utilisateur compte, String nom, String prenom, String email, String motDePasse) {
		// À vérifier avant toute modification : la requête enverrait sinon le nouvel email en base.
		if (!Utilisateur.normaliserEmail(email).equals(compte.getEmail())) {
			verifierEmailDisponible(email);
		}
		if (motDePasse != null && !motDePasse.isBlank()) {
			compte.setMotDePasse(hacher(motDePasse));
		}
		compte.setNom(nom);
		compte.setPrenom(prenom);
		compte.setEmail(email);
	}

}
