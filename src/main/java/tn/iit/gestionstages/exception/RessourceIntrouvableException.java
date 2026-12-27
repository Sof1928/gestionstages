package tn.iit.gestionstages.exception;

/** La ressource demandée n'existe pas (HTTP 404). */
public class RessourceIntrouvableException extends RuntimeException {

	public RessourceIntrouvableException(String message) {
		super(message);
	}

}
