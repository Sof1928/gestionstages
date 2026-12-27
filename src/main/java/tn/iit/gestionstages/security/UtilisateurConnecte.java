package tn.iit.gestionstages.security;

import java.util.Collection;
import java.util.List;

import org.springframework.security.core.CredentialsContainer;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import tn.iit.gestionstages.entity.Role;
import tn.iit.gestionstages.entity.Utilisateur;

/** Identité gardée en session. Son identifiant est transmis aux services pour le contrôle par propriétaire. */
public class UtilisateurConnecte implements UserDetails, CredentialsContainer {

	private static final long serialVersionUID = 1L;

	private final Long id;

	private final String nomComplet;

	private final String email;

	private final Role role;

	private final boolean actif;

	private String motDePasse;

	public UtilisateurConnecte(Utilisateur utilisateur) {
		this.id = utilisateur.getId();
		this.nomComplet = utilisateur.getNomComplet();
		this.email = utilisateur.getEmail();
		this.role = utilisateur.getRole();
		this.actif = utilisateur.isActif();
		this.motDePasse = utilisateur.getMotDePasse();
	}

	public Long getId() {
		return id;
	}

	public String getNomComplet() {
		return nomComplet;
	}

	public Role getRole() {
		return role;
	}

	@Override
	public Collection<? extends GrantedAuthority> getAuthorities() {
		return List.of(new SimpleGrantedAuthority("ROLE_" + role.name()));
	}

	@Override
	public String getUsername() {
		return email;
	}

	@Override
	public String getPassword() {
		return motDePasse;
	}

	@Override
	public boolean isEnabled() {
		return actif;
	}

	/** Appelé par Spring Security après la connexion : le hachage ne reste pas en session. */
	@Override
	public void eraseCredentials() {
		this.motDePasse = null;
	}

}
