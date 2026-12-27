package tn.iit.gestionstages.controller.web;

import java.io.IOException;
import java.net.CookieManager;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.http.HttpResponse;
import java.net.http.HttpResponse.BodyHandlers;
import java.nio.charset.StandardCharsets;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Client HTTP qui garde les cookies et suit les redirections, comme un navigateur. */
class Navigateur {

	private static final Pattern JETON = Pattern.compile("name=\"_csrf\" value=\"([^\"]+)\"");

	private final HttpClient client = HttpClient.newBuilder()
		.cookieHandler(new CookieManager())
		.followRedirects(HttpClient.Redirect.NORMAL)
		.build();

	private final String racine;

	Navigateur(int port) {
		this.racine = "http://localhost:" + port;
	}

	HttpResponse<String> ouvrir(String url) throws IOException, InterruptedException {
		return client.send(requete(url).build(), BodyHandlers.ofString());
	}

	/** @return la page affichée après la connexion et ses redirections */
	HttpResponse<String> connecter(String email, String motDePasse) throws IOException, InterruptedException {
		Matcher jeton = JETON.matcher(ouvrir("/connexion").body());
		if (!jeton.find()) {
			throw new IllegalStateException("Le formulaire de connexion n'a pas de jeton CSRF.");
		}
		String corps = "email=" + encoder(email) + "&motDePasse=" + encoder(motDePasse) + "&_csrf="
				+ encoder(jeton.group(1));
		return client.send(requete("/connexion")
			.header("Content-Type", "application/x-www-form-urlencoded")
			.POST(BodyPublishers.ofString(corps))
			.build(), BodyHandlers.ofString());
	}

	// Sans cet en-tête, que tout navigateur envoie, Spring Boot décrirait les erreurs en JSON.
	private HttpRequest.Builder requete(String url) {
		return HttpRequest.newBuilder(URI.create(racine + url)).header("Accept", "text/html,*/*;q=0.8");
	}

	private static String encoder(String valeur) {
		return URLEncoder.encode(valeur, StandardCharsets.UTF_8);
	}

}
