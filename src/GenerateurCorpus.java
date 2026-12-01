import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Random;

public class GenerateurCorpus {

    private static final String[] MOTS = {
        "le", "la", "les", "de", "des", "du", "et", "ou", "à", "en", "est", "sont", "que", "qui",
        "données", "analyse", "big", "spark", "hadoop", "cluster", "fichier", "texte", "traitement",
        "parallèle", "thread", "processus", "mémoire", "réseau", "serveur", "requête", "résultat",
        "performance", "système", "modèle", "apprentissage", "statistique", "échantillon",
        "corrélation", "variable", "capteur", "flux", "lot", "partition", "été", "où", "l'école"
    };

    private static final String[] SEPARATEURS = {
        " ", " ", " ", " ", ", ", ", ", ". ", " ; ", " ! ", " (", ") ", " - "
    };

    public static void main(String[] args) throws IOException {
        int nbFichiers = args.length > 0 ? Integer.parseInt(args[0]) : 100;
        int lignesMoyennes = args.length > 1 ? Integer.parseInt(args[1]) : 10_000;
        Path dossier = Paths.get(args.length > 2 ? args[2] : "corpus");
        Files.createDirectories(dossier);

        Random alea = new Random(42); // graine fixe : corpus reproductible
        long totalLignes = 0;
        for (int i = 0; i < nbFichiers; i++) {
            // tailles très inégales : de 0,25 à 1,75 fois la moyenne
            int nbLignes = (int) (lignesMoyennes * (0.25 + 1.5 * alea.nextDouble()));
            Path fichier = dossier.resolve(String.format("texte_%04d.txt", i));
            try (BufferedWriter w = Files.newBufferedWriter(fichier, StandardCharsets.UTF_8)) {
                for (int l = 0; l < nbLignes; l++) {
                    w.write(ligne(alea));
                    w.write('\n');
                }
            }
            totalLignes += nbLignes;
        }
        System.out.println(nbFichiers + " fichiers, " + totalLignes + " lignes -> " + dossier.toAbsolutePath());
    }

    private static String ligne(Random r) {
        if (r.nextInt(10) == 0) {
            // lignes vides ou presque
            return r.nextBoolean() ? "" : " ";
        }
        StringBuilder sb = new StringBuilder();
        boolean balise = r.nextInt(8) == 0;
        if (balise) {
            sb.append("<p>");
        }
        int nbMots = 5 + r.nextInt(15);
        for (int k = 0; k < nbMots; k++) {
            String mot = MOTS[r.nextInt(MOTS.length)];
            switch (r.nextInt(6)) {
                case 0 -> mot = mot.toUpperCase();
                case 1 -> mot = Character.toUpperCase(mot.charAt(0)) + mot.substring(1);
                default -> { }
            }
            sb.append(mot);
            int bruit = r.nextInt(30);
            if (bruit == 0) {
                sb.append(" https://exemple.org/page").append(r.nextInt(1000));
            } else if (bruit == 1) {
                sb.append(" contact").append(r.nextInt(100)).append("@exemple.org");
            } else if (bruit == 2) {
                sb.append(' ').append(r.nextInt(100_000));
            }
            sb.append(SEPARATEURS[r.nextInt(SEPARATEURS.length)]);
        }
        if (balise) {
            sb.append("</p>");
        }
        return sb.toString();
    }
}