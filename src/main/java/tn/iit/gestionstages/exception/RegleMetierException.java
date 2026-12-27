package tn.iit.gestionstages.exception;

/** La demande est bien formée, mais contredit une règle de gestion (HTTP 409). */
public class RegleMetierException extends RuntimeException {

	public RegleMetierException(String message) {
		super(message);
	}

}
