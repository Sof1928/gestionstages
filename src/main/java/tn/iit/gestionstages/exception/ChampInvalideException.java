package tn.iit.gestionstages.exception;

/** Règle liée à un champ précis : le formulaire peut afficher le message à côté de ce champ. */
public class ChampInvalideException extends RegleMetierException {

	private final String champ;

	public ChampInvalideException(String champ, String message) {
		super(message);
		this.champ = champ;
	}

	public String getChamp() {
		return champ;
	}

}
