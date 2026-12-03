import java.nio.file.*;
import java.util.*;
import java.util.stream.Stream;

public class NettoyageParRunnable {
    public static void main(String[] args) throws Exception {
        int n = Integer.parseInt(args[0]);
        Path sortie = Paths.get("sortie");
        Files.createDirectories(sortie);
        List<Path> fichiers;
        try (Stream<Path> s = Files.list(Paths.get("corpus"))) {
            fichiers = s.filter(p -> p.toString().endsWith(".txt")).sorted().toList();
        }
        Nettoyeur nettoyeur = new Nettoyeur();

        List<List<Path>> parts = new ArrayList<>();
        for (int i = 0; i < n; i++) parts.add(new ArrayList<>());
        for (int i = 0; i < fichiers.size(); i++) parts.get(i % n).add(fichiers.get(i));

        long t0 = System.nanoTime();
        List<NettoyeurRunnable> taches = new ArrayList<>();
        List<Thread> threads = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            NettoyeurRunnable t = new NettoyeurRunnable(parts.get(i), sortie, nettoyeur);
            taches.add(t);
            Thread th = new Thread(t, "nettoyeur-" + i);
            /*(III/Q4) Réécriture avec lambda
            Thread th = new Thread(() -> taches.get(idx).run(), "nettoyeur-" + idx); // idx doit être final
             */
            threads.add(th);
            th.start();
        }

        for (Thread th : threads) th.join();

        long fich = 0, lues = 0, ecrites = 0, mots = 0;
        for (NettoyeurRunnable t : taches) {
            for (ResultatNettoyage r : t.getResultats()) {
                fich++; lues += r.lignesLues(); ecrites += r.lignesEcrites(); mots += r.motsEcrits();
            }
            t.getErreurs().forEach(e -> System.err.println("ERREUR " + e));
        }
        long ms = (System.nanoTime() - t0) / 1_000_000;
        System.out.printf("%d fichiers, %d lues, %d écrites, %d mots, %d ms%n", fich, lues, ecrites, mots, ms);

        //(III/Q3) Preuve : la tâche s'exécute dans main, sans nouveau thread
       NettoyeurRunnable preuve = new NettoyeurRunnable(fichiers.subList(0, 2), sortie, nettoyeur);
        preuve.run();   // la trace affiche "main -> ..."
    }

}
