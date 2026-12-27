package tn.iit.gestionstages.security;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import tn.iit.gestionstages.entity.Utilisateur;
import tn.iit.gestionstages.repository.UtilisateurRepository;

/** Indique à Spring Security comment retrouver un compte à partir de l'email saisi. */
@Service
class UtilisateurConnecteService implements UserDetailsService {

	private final UtilisateurRepository utilisateurs;

	UtilisateurConnecteService(UtilisateurRepository utilisateurs) {
		this.utilisateurs = utilisateurs;
	}

	@Override
	public UserDetails loadUserByUsername(String email) {
		return utilisateurs.findByEmail(Utilisateur.normaliserEmail(email))
			.map(UtilisateurConnecte::new)
			.orElseThrow(() -> new UsernameNotFoundException("Compte inconnu"));
	}

}
