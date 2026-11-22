package com.assurance.service;

import com.assurance.model.Contrat;
import com.assurance.model.Garantie;
import com.assurance.model.Sinistre;
import com.assurance.model.Utilisateur;
import com.assurance.repository.ContratRepository;
import com.assurance.repository.SinistreRepository;
import com.assurance.repository.UtilisateurRepository;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

@Service
public class AiService {

    private final ContratRepository contratRepository;
    private final SinistreRepository sinistreRepository;
    private final UtilisateurRepository utilisateurRepository;

    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    public AiService(ContratRepository contratRepository,
                     SinistreRepository sinistreRepository,
                     UtilisateurRepository utilisateurRepository) {
        this.contratRepository = contratRepository;
        this.sinistreRepository = sinistreRepository;
        this.utilisateurRepository = utilisateurRepository;
    }

    public Utilisateur trouverUtilisateurParEmail(String email) {
        return utilisateurRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Utilisateur introuvable : " + email));
    }

    public String poserQuestion(Utilisateur client, String question) {
        if (question == null || question.trim().isEmpty()) {
            return "Veuillez saisir une question.";
        }

        String contexteClient = construireContexteClient(client);
        String promptComplet =
                "Tu es l'assistant virtuel officiel d'une compagnie d'assurance. "
              + "Réponds en français de manière claire, polie et structurée (en texte simple, sans markdown complexe). "
              + "Appuie-toi en priorité sur les données réelles du client ci-dessous pour répondre aux questions sur ses contrats, garanties et sinistres. "
              + "Pour les questions générales (comment déclarer un sinistre, pièces justificatives à fournir, différence entre deux garanties), donne des explications précises.\n\n"
              + contexteClient
              + "\nQuestion du client : " + question.trim();

        String apiKey = chargerApiKey();
        if (apiKey == null || apiKey.isBlank()) {
            return genererReponseSecours(client, question,
                    "(Clé API Gemini non configurée dans ai.properties — réponse automatique hors-ligne)");
        }

        List<String> modeles = listerModelesDisponibles(apiKey);
        int lastStatus = 0;
        String lastError = "";

        for (String model : modeles) {
            try {
                String url = "https://generativelanguage.googleapis.com/v1beta/" + model + ":generateContent";
                String jsonBody = "{\"contents\":[{\"parts\":[{\"text\":" + jsonEscape(promptComplet) + "}]}]}";

                HttpRequest request = HttpRequest.newBuilder()
                        .uri(URI.create(url))
                        .header("Content-Type", "application/json")
                        .header("X-goog-api-key", apiKey)
                        .timeout(Duration.ofSeconds(25))
                        .POST(HttpRequest.BodyPublishers.ofString(jsonBody, StandardCharsets.UTF_8))
                        .build();

                HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
                lastStatus = response.statusCode();

                if (lastStatus == 200) {
                    String reponseExtraite = extraireTexteGemini(response.body());
                    if (reponseExtraite != null && !reponseExtraite.isBlank()) {
                        return reponseExtraite;
                    }
                }
            } catch (Exception e) {
                lastError = e.getMessage();
            }
        }

        String motif = (lastStatus != 0)
                ? "(Service Gemini surchargé : HTTP " + lastStatus + ")"
                : "(Impossible de joindre l'API Gemini : " + lastError + ")";
        return genererReponseSecours(client, question, motif);
    }

    private List<String> listerModelesDisponibles(String apiKey) {
        List<String> result = new ArrayList<>();
        try {
            HttpRequest req = HttpRequest.newBuilder()
                    .uri(URI.create("https://generativelanguage.googleapis.com/v1beta/models"))
                    .header("X-goog-api-key", apiKey)
                    .timeout(Duration.ofSeconds(10))
                    .GET()
                    .build();

            HttpResponse<String> resp = httpClient.send(req, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            if (resp.statusCode() == 200) {
                String body = resp.body();
                int pos = 0;
                while ((pos = body.indexOf("\"name\":", pos)) != -1) {
                    int q1 = body.indexOf('"', pos + 7);
                    int q2 = body.indexOf('"', q1 + 1);
                    if (q1 == -1 || q2 == -1) break;
                    String fullName = body.substring(q1 + 1, q2);
                    int nextModel = body.indexOf("\"name\":", q2);
                    String chunk = (nextModel != -1) ? body.substring(q2, nextModel) : body.substring(q2);

                    if (chunk.contains("generateContent")
                            && (fullName.contains("flash") || fullName.contains("gemma-3"))
                            && !fullName.contains("image")
                            && !fullName.contains("tts")
                            && !fullName.contains("audio")) {
                        if (fullName.contains("lite") || fullName.contains("gemma-3")) {
                            result.add(0, fullName);
                        } else {
                            result.add(fullName);
                        }
                    }
                    pos = q2 + 1;
                }
            }
        } catch (Exception ignored) {
        }
        if (result.isEmpty()) {
            result.add("models/gemini-flash-latest");
        }
        return result;
    }

    private String construireContexteClient(Utilisateur client) {
        StringBuilder sb = new StringBuilder();
        sb.append("=== DOSSIER DU CLIENT CONNECTÉ ===\n");
        sb.append("Nom : ").append(client.getPrenom()).append(" ").append(client.getNom())
          .append(" (").append(client.getEmail()).append(")\n\n");

        List<Contrat> contrats = contratRepository.findByClientIdWithDetails(client.getId());
        sb.append("CONTRATS DU CLIENT (").append(contrats.size()).append(") :\n");
        if (contrats.isEmpty()) {
            sb.append("- Aucun contrat enregistré.\n");
        } else {
            for (Contrat c : contrats) {
                String formule = (c.getTypeAssurance() != null) ? c.getTypeAssurance().getNom() : "Inconnue";
                sb.append("- Contrat ").append(c.getNumeroContrat())
                  .append(" | Formule : ").append(formule)
                  .append(" | Statut : ").append(c.getStatut())
                  .append(" | Du ").append(c.getDateDebut()).append(" au ").append(c.getDateFin())
                  .append(" | Prime : ").append(String.format("%.2f €", c.getPrime()))
                  .append("\n  Garanties incluses : ");
                if (c.getGaranties() == null || c.getGaranties().isEmpty()) {
                    sb.append("Aucune");
                } else {
                    for (int i = 0; i < c.getGaranties().size(); i++) {
                        Garantie g = c.getGaranties().get(i);
                        if (i > 0) sb.append(", ");
                        sb.append(g.getNom()).append(" (plafond ").append(String.format("%.0f €", g.getMontantPlafond())).append(")");
                    }
                }
                sb.append("\n");
            }
        }

        List<Sinistre> sinistres = sinistreRepository.findByClientIdAvecDetails(client.getId());
        sb.append("\nSINISTRES DU CLIENT (").append(sinistres.size()).append(") :\n");
        if (sinistres.isEmpty()) {
            sb.append("- Aucun sinistre déclaré.\n");
        } else {
            for (Sinistre s : sinistres) {
                sb.append("- Sinistre ").append(s.getNumeroSinistre())
                  .append(" | Type : ").append(s.getTypeSinistre())
                  .append(" | Statut : ").append(s.getStatut())
                  .append(" | Déclaré le : ").append(s.getDateDeclaration())
                  .append(" | Contrat : ").append(s.getContrat() != null ? s.getContrat().getNumeroContrat() : "-")
                  .append(" | Montant estimé : ").append(s.getMontantEstime() != null ? s.getMontantEstime() + " €" : "N/A")
                  .append(" | Indemnisation : ").append(s.getMontantIndemnisation() != null ? s.getMontantIndemnisation() + " €" : "En attente");
                if (s.getCommentaireAgent() != null && !s.getCommentaireAgent().isBlank()) {
                    sb.append(" | Note agent : ").append(s.getCommentaireAgent());
                }
                sb.append("\n");
            }
        }
        return sb.toString();
    }

    private String genererReponseSecours(Utilisateur client, String question, String info) {
        String q = question.toLowerCase();
        StringBuilder sb = new StringBuilder();
        if (q.contains("contrat") || q.contains("garantie")) {
            List<Contrat> contrats = contratRepository.findByClientIdWithDetails(client.getId());
            sb.append("Voici le récapitulatif de vos contrats et garanties :\n");
            for (Contrat c : contrats) {
                sb.append("• ").append(c.getNumeroContrat()).append(" (").append(c.getTypeAssurance().getNom())
                  .append(" - ").append(c.getStatut()).append(") : ");
                for (Garantie g : c.getGaranties()) {
                    sb.append(g.getNom()).append(", ");
                }
                sb.append("\n");
            }
        } else if (q.contains("sinistre") && (q.contains("où") || q.contains("ou") || q.contains("dernier") || q.contains("état") || q.contains("etat"))) {
            List<Sinistre> sinistres = sinistreRepository.findByClientIdAvecDetails(client.getId());
            if (sinistres.isEmpty()) {
                sb.append("Vous n'avez aucun sinistre déclaré à ce jour.");
            } else {
                Sinistre dernier = sinistres.get(0);
                sb.append("Votre dernier sinistre ").append(dernier.getNumeroSinistre())
                  .append(" (").append(dernier.getTypeSinistre()).append(") est actuellement au statut : ")
                  .append(dernier.getStatut()).append(".");
            }
        } else {
            sb.append("Pour déclarer un sinistre, rendez-vous dans votre espace client > Mes sinistres, "
                    + "indiquez le contrat concerné, la date, la description et joignez vos justificatifs "
                    + "(constat amiable, dépôt de plainte, factures ou photos).");
        }
        sb.append("\n\n").append(info);
        return sb.toString();
    }

    private String chargerApiKey() {
        try (InputStream is = getClass().getClassLoader().getResourceAsStream("ai.properties")) {
            if (is != null) {
                Properties props = new Properties();
                props.load(is);
                String fileKey = props.getProperty("gemini.api.key");
                if (fileKey != null && !fileKey.isBlank()) {
                    return fileKey.trim();
                }
            }
        } catch (Exception ignored) {
        }
        String envKey = System.getenv("GEMINI_API_KEY");
        if (envKey != null && !envKey.isBlank()) {
            return envKey.trim();
        }
        return null;
    }

    private String jsonEscape(String s) {
        StringBuilder sb = new StringBuilder("\"");
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            switch (c) {
                case '"' -> sb.append("\\\"");
                case '\\' -> sb.append("\\\\");
                case '\b' -> sb.append("\\b");
                case '\f' -> sb.append("\\f");
                case '\n' -> sb.append("\\n");
                case '\r' -> sb.append("\\r");
                case '\t' -> sb.append("\\t");
                default -> {
                    if (c < 0x20) {
                        sb.append(String.format("\\u%04x", (int) c));
                    } else {
                        sb.append(c);
                    }
                }
            }
        }
        sb.append("\"");
        return sb.toString();
    }

    private String extraireTexteGemini(String json) {
        int idx = json.indexOf("\"text\"");
        if (idx == -1) return null;
        int colon = json.indexOf(':', idx);
        int startQuote = json.indexOf('"', colon + 1);
        if (startQuote == -1) return null;

        StringBuilder out = new StringBuilder();
        boolean escape = false;
        for (int i = startQuote + 1; i < json.length(); i++) {
            char c = json.charAt(i);
            if (escape) {
                switch (c) {
                    case 'n' -> out.append('\n');
                    case 'r' -> out.append('\r');
                    case 't' -> out.append('\t');
                    case '"' -> out.append('"');
                    case '\\' -> out.append('\\');
                    case 'u' -> {
                        if (i + 4 < json.length()) {
                            String hex = json.substring(i + 1, i + 5);
                            out.append((char) Integer.parseInt(hex, 16));
                            i += 4;
                        }
                    }
                    default -> out.append(c);
                }
                escape = false;
            } else if (c == '\\') {
                escape = true;
            } else if (c == '"') {
                break;
            } else {
                out.append(c);
            }
        }
        return out.toString();
    }
}