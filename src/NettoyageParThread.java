
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

public class NettoyageParThread {

    public static void main(String[] args) {

        // Vérifier le nombre de threads passé en argument
        if (args.length != 1) {
            System.out.println("Utilisation : java NettoyageParThread <nbThreads>");
            return;
        }

        int nbThreads;

        try {
            nbThreads = Integer.parseInt(args[0]);

            if (nbThreads <= 0) {
                System.out.println("Erreur : le nombre de threads doit être positif.");
                return;
            }

        } catch (NumberFormatException e) {
            System.out.println("Erreur : veuillez saisir un nombre entier.");
            return;
        }

        Path dossierEntree = Paths.get("corpus");
        Path dossierSortie = Paths.get("sortie");

        if (!Files.isDirectory(dossierEntree)) {
            System.out.println("Erreur : dossier corpus introuvable.");
            return;
        }

        try {

            // Récupérer et trier les fichiers .txt
            List<Path> fichiers;

            try (Stream<Path> stream = Files.list(dossierEntree)) {
                fichiers = stream
                        .filter(p -> p.getFileName().toString()
                                .toLowerCase().endsWith(".txt"))
                        .sorted()
                        .toList();
            }

            Files.createDirectories(dossierSortie);

            // Début de la mesure avant la création des threads
            long debut = System.nanoTime();

            // Répartir les fichiers entre les threads
            // Chaque thread possède sa propre liste de fichiers
            List<List<Path>> repartition = new ArrayList<>();

            for (int i = 0; i < nbThreads; i++) {
                repartition.add(new ArrayList<>());
            }

            // Répartition round-robin :
            // le fichier i est affecté au thread i modulo nbThreads
            for (int i = 0; i < fichiers.size(); i++) {
                int indiceThread = i % nbThreads;
                repartition.get(indiceThread).add(fichiers.get(i));
            }

            // Créer une seule instance de Nettoyeur partagée
            Nettoyeur nettoyeur = new Nettoyeur();

            // Créer les threads
            List<NettoyeurThread> threads = new ArrayList<>();

            for (int i = 0; i < nbThreads; i++) {

                NettoyeurThread thread = new NettoyeurThread(
                        "nettoyeur-" + i,
                        repartition.get(i),
                        dossierSortie,
                        nettoyeur
                );

                threads.add(thread);
            }

            // Démarrer les threads
            for (NettoyeurThread thread : threads) {
                thread.start();
            }

            // Attendre la fin de tous les threads
            for (NettoyeurThread thread : threads) {
                thread.join();
            }

            // Agréger les résultats après les join()
            long totalLignesLues = 0;
            long totalLignesEcrites = 0;
            long totalMotsEcrits = 0;
            int totalFichiersTraites = 0;

            List<String> erreursGlobales = new ArrayList<>();

            for (NettoyeurThread thread : threads) {

                for (ResultatNettoyage resultat : thread.getResultats()) {

                    totalFichiersTraites++;

                    totalLignesLues += resultat.lignesLues();
                    totalLignesEcrites += resultat.lignesEcrites();
                    totalMotsEcrits += resultat.motsEcrits();
                }

                erreursGlobales.addAll(thread.getErreurs());
            }

            // Afficher les totaux
            System.out.println("\n===== NETTOYAGE AVEC EXTENDS THREAD =====");
            System.out.println("Nombre de threads : " + nbThreads);
            System.out.println("Fichiers traités : " + totalFichiersTraites);
            System.out.println("Lignes lues : " + totalLignesLues);
            System.out.println("Lignes écrites : " + totalLignesEcrites);
            System.out.println("Mots écrits : " + totalMotsEcrits);

            // Afficher les erreurs éventuelles
            if (erreursGlobales.isEmpty()) {
                System.out.println("Erreurs : aucune");
            } else {
                System.out.println("Erreurs rencontrées :");

                for (String erreur : erreursGlobales) {
                    System.out.println("- " + erreur);
                }
            }

            // Fin de la mesure après l'affichage des totaux
            long fin = System.nanoTime();
            long dureeMs = (fin - debut) / 1_000_000;

            System.out.println("Durée : " + dureeMs + " ms");

        } catch (IOException e) {

            System.out.println("Erreur d'entrée/sortie : " + e.getMessage());

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();
            System.out.println("Le thread principal a été interrompu.");
        }
    }
}
