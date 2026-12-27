package tn.iit.gestionstages.security;

import java.io.IOException;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandlerImpl;

import jakarta.servlet.DispatcherType;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import tn.iit.gestionstages.entity.Role;

/**
 * Deux chaînes partagent la même session : l'API répond en JSON, les pages redirigent vers la connexion. La protection
 * CSRF, active par défaut dans les deux, n'est volontairement pas mentionnée.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

	private static final String ADMIN = Role.ADMIN.name();

	private static final String ENSEIGNANT = Role.ENSEIGNANT.name();

	private static final String ETUDIANT = Role.ETUDIANT.name();

	@Bean
	@Order(1)
	SecurityFilterChain chaineApi(HttpSecurity http, ErreursApi erreurs) throws Exception {
		return http.securityMatcher("/api/**")
			.authorizeHttpRequests(acces -> acces.requestMatchers("/api/admin/**")
				.hasRole(ADMIN)
				.requestMatchers("/api/etudiant/**")
				.hasRole(ETUDIANT)
				.anyRequest()
				.denyAll())
			.exceptionHandling(config -> config.authenticationEntryPoint(erreurs).accessDeniedHandler(erreurs))
			.build();
	}

	@Bean
	@Order(2)
	SecurityFilterChain chaineWeb(HttpSecurity http) throws Exception {
		return http
			.authorizeHttpRequests(acces -> acces.dispatcherTypeMatchers(DispatcherType.ERROR)
				.permitAll()
				.requestMatchers("/connexion", "/css/**", "/js/**", "/favicon.ico")
				.permitAll()
				.requestMatchers("/admin/**")
				.hasRole(ADMIN)
				.requestMatchers("/enseignant/**")
				.hasRole(ENSEIGNANT)
				.requestMatchers("/etudiant/**")
				.hasRole(ETUDIANT)
				.anyRequest()
				.authenticated())
			// Toujours revenir à l'accueil : la page demandée avant la connexion peut relever d'un autre rôle.
			.formLogin(formulaire -> formulaire.loginPage("/connexion")
				.usernameParameter("email")
				.passwordParameter("motDePasse")
				.defaultSuccessUrl("/", true)
				.failureUrl("/connexion?erreur"))
			.logout(deconnexion -> deconnexion.logoutUrl("/deconnexion").logoutSuccessUrl("/connexion?deconnexion"))
			.exceptionHandling(config -> config.accessDeniedHandler(SecurityConfig::refuserPage))
			.build();
	}

	// Un formulaire envoyé après l'expiration de la session échoue au contrôle CSRF : mieux vaut se reconnecter.
	private static void refuserPage(HttpServletRequest requete, HttpServletResponse reponse,
			AccessDeniedException exception) throws IOException, ServletException {
		if (SecurityContextHolder.getContext().getAuthentication() == null) {
			reponse.sendRedirect(requete.getContextPath() + "/connexion?expiree");
			return;
		}
		new AccessDeniedHandlerImpl().handle(requete, reponse, exception);
	}

}
