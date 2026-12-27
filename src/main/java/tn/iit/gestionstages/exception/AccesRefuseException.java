package tn.iit.gestionstages.exception;

import org.springframework.security.access.AccessDeniedException;

/**
 * La ressource existe, mais appartient à quelqu'un d'autre (HTTP 403). Hérite de l'exception de Spring Security : un
 * refus par propriétaire suit donc le même chemin qu'un refus par rôle.
 */
public class AccesRefuseException extends AccessDeniedException {

	public AccesRefuseException(String message) {
		super(message);
	}

}
