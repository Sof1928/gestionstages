package tn.iit.gestionstages.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import tn.iit.gestionstages.service.AdministrateurService;

/** Seul un administrateur crée des comptes : sans ce premier compte, une base vide serait inaccessible. */
@Component
@Order(1)
class AdministrateurInitial implements ApplicationRunner {

	private static final Logger journal = LoggerFactory.getLogger(AdministrateurInitial.class);

	private final AdministrateurService administrateurs;

	private final String email;

	private final String motDePasse;

	AdministrateurInitial(AdministrateurService administrateurs, @Value("${app.admin.email}") String email,
			@Value("${app.admin.mot-de-passe}") String motDePasse) {
		this.administrateurs = administrateurs;
		this.email = email;
		this.motDePasse = motDePasse;
	}

	@Override
	public void run(ApplicationArguments arguments) {
		if (administrateurs.existeAuMoinsUn()) {
			return;
		}
		if (email.isBlank() || motDePasse.isBlank()) {
			journal.warn("Aucun administrateur : définissez ADMIN_EMAIL et ADMIN_MOT_DE_PASSE, puis redémarrez.");
			return;
		}
		administrateurs.creer("Pédagogique", "Administrateur", email, motDePasse);
		journal.info("Premier compte administrateur créé.");
	}

}
