package tn.iit.gestionstages.security;

import java.io.IOException;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import tn.iit.gestionstages.exception.AccesRefuseException;
import tools.jackson.databind.json.JsonMapper;

/** L'API répond en JSON : une redirection vers la page de connexion serait inexploitable par fetch. */
@Component
class ErreursApi implements AuthenticationEntryPoint, AccessDeniedHandler {

	private final JsonMapper json;

	ErreursApi(JsonMapper json) {
		this.json = json;
	}

	@Override
	public void commence(HttpServletRequest requete, HttpServletResponse reponse, AuthenticationException exception)
			throws IOException {
		ecrire(reponse, HttpStatus.UNAUTHORIZED, "Connectez-vous pour continuer.");
	}

	@Override
	public void handle(HttpServletRequest requete, HttpServletResponse reponse, AccessDeniedException exception)
			throws IOException {
		// Session expirée : le jeton CSRF disparaît avec elle et son contrôle échoue avant celui de la connexion.
		if (SecurityContextHolder.getContext().getAuthentication() == null) {
			ecrire(reponse, HttpStatus.UNAUTHORIZED, "Votre session a expiré : reconnectez-vous.");
			return;
		}
		String detail = exception instanceof AccesRefuseException ? exception.getMessage()
				: "Vous n'avez pas accès à cette ressource.";
		ecrire(reponse, HttpStatus.FORBIDDEN, detail);
	}

	private void ecrire(HttpServletResponse reponse, HttpStatus statut, String detail) throws IOException {
		reponse.setStatus(statut.value());
		reponse.setContentType(MediaType.APPLICATION_PROBLEM_JSON_VALUE);
		reponse.setCharacterEncoding("UTF-8");
		json.writeValue(reponse.getWriter(), ProblemDetail.forStatusAndDetail(statut, detail));
	}

}
