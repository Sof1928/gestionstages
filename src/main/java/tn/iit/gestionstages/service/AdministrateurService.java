package tn.iit.gestionstages.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.iit.gestionstages.entity.Administrateur;
import tn.iit.gestionstages.repository.AdministrateurRepository;

@Service
@Transactional(readOnly = true)
public class AdministrateurService {

	private final AdministrateurRepository administrateurs;

	private final GestionComptes comptes;

	AdministrateurService(AdministrateurRepository administrateurs, GestionComptes comptes) {
		this.administrateurs = administrateurs;
		this.comptes = comptes;
	}

	public boolean existeAuMoinsUn() {
		return administrateurs.count() > 0;
	}

	@Transactional
	public void creer(String nom, String prenom, String email, String motDePasse) {
		comptes.verifierEmailDisponible(email);
		administrateurs.save(new Administrateur(nom, prenom, email, comptes.hacher(motDePasse)));
	}

}
