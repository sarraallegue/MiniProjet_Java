
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.stream.Stream;

public class NettoyageSequentiel {

    public static void main(String[] args) {

        Path dossierEntree = Paths.get("corpus");
        Path dossierSortie = Paths.get("sortie");

        // Vérifier que le dossier corpus existe
        if (!Files.isDirectory(dossierEntree)) {
            System.out.println("Erreur : dossier corpus introuvable.");
            return;
        }

        try {
            // 1. Lister les fichiers .txt et les trier par nom
            List<Path> fichiers;

            try (Stream<Path> stream = Files.list(dossierEntree)) {
                fichiers = stream
                        .filter(p -> p.getFileName().toString()
                                .toLowerCase().endsWith(".txt"))
                        .sorted()
                        .toList();
            }

            // 2. Créer le dossier sortie si nécessaire
            Files.createDirectories(dossierSortie);

            // 3. Créer le nettoyeur
            Nettoyeur nettoyeur = new Nettoyeur();

            // 4. Initialiser les compteurs
            long totalLignesLues = 0;
            long totalLignesEcrites = 0;
            long totalMotsEcrits = 0;

            // 5. Démarrer la mesure
            long debut = System.nanoTime();

            // 6. Nettoyer les fichiers un par un
            for (Path fichier : fichiers) {

                String nom = fichier.getFileName().toString();

                String nomSortie = nom.substring(
                        0, nom.length() - 4
                ) + ".clean.txt";

                Path sortie = dossierSortie.resolve(nomSortie);

                ResultatNettoyage resultat =
                        nettoyeur.nettoyerFichier(fichier, sortie);

                // Agréger les résultats
                totalLignesLues += resultat.lignesLues();
                totalLignesEcrites += resultat.lignesEcrites();
                totalMotsEcrits += resultat.motsEcrits();
            }

            // 7. Terminer la mesure
            long fin = System.nanoTime();

            long dureeMs = (fin - debut) / 1_000_000;

            // 8. Afficher les résultats
            System.out.println("\n NETTOYAGE SEQUENTIEL");

            System.out.println("Fichiers traités : " + fichiers.size());

            System.out.println("Lignes lues : " + totalLignesLues);

            System.out.println("Lignes écrites : " + totalLignesEcrites);

            System.out.println("Mots écrits : " + totalMotsEcrits);

            System.out.println("Durée : " + dureeMs + " ms");

        } catch (IOException e) {

            System.out.println("Erreur : " + e.getMessage());
            e.printStackTrace();
        }
    }
}
