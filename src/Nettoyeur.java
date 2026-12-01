
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;

public class Nettoyeur {

    // Expressions régulières compilées une seule fois
    private static final Pattern BALISE_HTML =
            Pattern.compile("<[^>]*>");

    private static final Pattern URL =
            Pattern.compile("https?://\\S+", Pattern.CASE_INSENSITIVE);

    private static final Pattern EMAIL =
            Pattern.compile("[\\w.%+-]+@[\\w.-]+\\.[A-Za-z]{2,}");

    private static final Pattern CARACTERES_SPECIAUX =
            Pattern.compile("[^\\p{L}\\p{N}]+");

    private static final Pattern ESPACES_MULTIPLES =
            Pattern.compile("\\s+");

    // Liste des mots vides à supprimer
    private static final Set<String> MOTS_VIDES = Set.of(
            "le", "la", "les", "l",
            "un", "une", "des", "du", "de", "d",
            "et", "ou", "à", "au", "aux",
            "en", "dans", "sur", "par", "pour", "avec",
            "ce", "ces", "se", "sa", "son", "ses",
            "est", "sont", "que", "qui"
    );

    // Nettoyage d'une seule ligne
    public String nettoyerLigne(String ligne) {

        // Étape 1 : remplacer les balises HTML par un espace
        ligne = BALISE_HTML.matcher(ligne).replaceAll(" ");

        // Étape 2 : remplacer les URL par un espace
        ligne = URL.matcher(ligne).replaceAll(" ");

        // Étape 2 : remplacer les adresses e-mail par un espace
        ligne = EMAIL.matcher(ligne).replaceAll(" ");

        // Étape 3 : convertir le texte en minuscules
        ligne = ligne.toLowerCase(Locale.ROOT);

        // Étape 4 : remplacer les caractères non alphanumériques
        ligne = CARACTERES_SPECIAUX.matcher(ligne).replaceAll(" ");

        // Étape 5 : réduire les espaces et supprimer les espaces externes
        ligne = ESPACES_MULTIPLES.matcher(ligne).replaceAll(" ").trim();

        // Étape 6 : supprimer les mots vides
        StringBuilder resultat = new StringBuilder();

        String[] mots = ligne.split(" ");

        for (String mot : mots) {

            if (!MOTS_VIDES.contains(mot)) {

                if (resultat.length() > 0) {
                    resultat.append(" ");
                }

                resultat.append(mot);
            }
        }

        return resultat.toString();
    }

    // Nettoyage d'un fichier complet
    public ResultatNettoyage nettoyerFichier(
            Path entree,
            Path sortie
    ) throws IOException {

        long debut = System.nanoTime();

        long lignesLues = 0;
        long lignesEcrites = 0;
        long motsEcrits = 0;

        // Créer le dossier de sortie si nécessaire
        Path dossierSortie = sortie.getParent();

        if (dossierSortie != null) {
            Files.createDirectories(dossierSortie);
        }

        // Lecture et écriture en UTF-8
        try (
            BufferedReader lecteur = Files.newBufferedReader(
                    entree, StandardCharsets.UTF_8);

            BufferedWriter redacteur = Files.newBufferedWriter(
                    sortie,
                    StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.TRUNCATE_EXISTING,
                    StandardOpenOption.WRITE)
        ) {

            String ligne;

            while ((ligne = lecteur.readLine()) != null) {

                lignesLues++;

                // Nettoyer la ligne
                String ligneNettoyee = nettoyerLigne(ligne);

                // Étape 7 : ne pas écrire les lignes vides
                if (!ligneNettoyee.isEmpty()) {

                    redacteur.write(ligneNettoyee);
                    redacteur.newLine();

                    lignesEcrites++;

                    motsEcrits += ligneNettoyee.split(" ").length;
                }
            }
        }

        long fin = System.nanoTime();

        long dureeMs = (fin - debut) / 1_000_000;

        // Retourner les statistiques du fichier
        return new ResultatNettoyage(
                entree.getFileName().toString(),
                lignesLues,
                lignesEcrites,
                motsEcrits,
                dureeMs
        );
    }
}
