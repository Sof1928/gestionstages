package tn.iit.gestionstages.controller.api;

import java.util.LinkedHashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.TypeMismatchException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import tn.iit.gestionstages.exception.RegleMetierException;
import tn.iit.gestionstages.exception.RessourceIntrouvableException;

/** Toutes les erreurs de l'API suivent le format ProblemDetail (RFC 9457). Les 401 et 403 viennent de ErreursApi. */
@RestControllerAdvice(basePackageClasses = ErreursRest.class)
class ErreursRest extends ResponseEntityExceptionHandler {

	private static final Logger journal = LoggerFactory.getLogger(ErreursRest.class);

	@ExceptionHandler(RessourceIntrouvableException.class)
	ProblemDetail introuvable(RessourceIntrouvableException exception) {
		return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, exception.getMessage());
	}

	@ExceptionHandler(RegleMetierException.class)
	ProblemDetail conflit(RegleMetierException exception) {
		return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, exception.getMessage());
	}

	@ExceptionHandler(DataIntegrityViolationException.class)
	ProblemDetail conflitEnBase() {
		return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT,
				"Ces données ont changé entre-temps : actualisez la page.");
	}

	/** Relancée telle quelle : Spring Security traite un refus par propriétaire comme un refus par rôle. */
	@ExceptionHandler(AccessDeniedException.class)
	void refus(AccessDeniedException exception) {
		throw exception;
	}

	@ExceptionHandler(Exception.class)
	ProblemDetail erreurInattendue(Exception exception) {
		journal.error("Erreur inattendue de l'API", exception);
		return ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR,
				"Une erreur inattendue est survenue.");
	}

	/** Ajoute le message de chaque champ, pour que l'interface l'affiche au bon endroit. */
	@Override
	protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException exception,
			HttpHeaders entetes, HttpStatusCode statut, WebRequest requete) {
		Map<String, String> erreurs = new LinkedHashMap<>();
		exception.getFieldErrors()
			.forEach(erreur -> erreurs.putIfAbsent(erreur.getField(), erreur.getDefaultMessage()));
		ProblemDetail probleme = ProblemDetail.forStatusAndDetail(statut, "Certains champs ne sont pas valides.");
		probleme.setProperty("erreurs", erreurs);
		return handleExceptionInternal(exception, probleme, entetes, statut, requete);
	}

	@Override
	protected ResponseEntity<Object> handleHttpMessageNotReadable(HttpMessageNotReadableException exception,
			HttpHeaders entetes, HttpStatusCode statut, WebRequest requete) {
		return handleExceptionInternal(exception,
				ProblemDetail.forStatusAndDetail(statut, "Le contenu envoyé est illisible."), entetes, statut, requete);
	}

	@Override
	protected ResponseEntity<Object> handleTypeMismatch(TypeMismatchException exception, HttpHeaders entetes,
			HttpStatusCode statut, WebRequest requete) {
		return handleExceptionInternal(exception,
				ProblemDetail.forStatusAndDetail(statut, "L'adresse demandée n'est pas valide."), entetes, statut,
				requete);
	}

}
