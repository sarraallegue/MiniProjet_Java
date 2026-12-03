import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Stream;

public class NettoyageParPool {
    public static void main(String[] args) throws Exception {
        int n = Integer.parseInt(args[0]);
        Path sortie = Paths.get("sortie");
        Files.createDirectories(sortie);
        List<Path> fichiers;
        try (Stream<Path> s = Files.list(Paths.get("corpus"))) {
            fichiers = s.filter(p -> p.toString().endsWith(".txt")).sorted().toList();
        }
        Nettoyeur nettoyeur = new Nettoyeur();

        long t0 = System.nanoTime();
        ExecutorService pool = Executors.newFixedThreadPool(n);
        long fich = 0, lues = 0, ecrites = 0, mots = 0;
        List<String> erreurs = new ArrayList<>();
        try {
            List<Future<ResultatNettoyage>> futurs = new ArrayList<>();
            List<Path> soumis = new ArrayList<>();
            for (Path in : fichiers) {
                Path out = sortie.resolve(in.getFileName().toString().replace(".txt", ".clean.txt"));
                futurs.add(pool.submit(new TacheNettoyage(in, out, nettoyeur)));
                soumis.add(in);
            }
            for (int i = 0; i < futurs.size(); i++) {
                try {
                    ResultatNettoyage r = futurs.get(i).get();
                    fich++; lues += r.lignesLues(); ecrites += r.lignesEcrites(); mots += r.motsEcrits();
                } catch (ExecutionException e) {
                    erreurs.add(soumis.get(i).getFileName() + " : " + e.getCause());
                }
            }
        } finally {
            pool.shutdown();
            if (!pool.awaitTermination(1, TimeUnit.MINUTES)) pool.shutdownNow();
        }
        /*Q7/ Alternative avec invokeAll :
        ExecutorService pool = Executors.newFixedThreadPool(n);
try {
    List<Callable<ResultatNettoyage>> taches = new ArrayList<>();
    for (Path in : fichiers) {
        Path out = sortie.resolve(in.getFileName().toString().replace(".txt", ".clean.txt"));
        taches.add(new TacheNettoyage(in, out, nettoyeur));
    }

    // Bloque jusqu'à ce que TOUTES les tâches soient terminées
    List<Future<ResultatNettoyage>> futurs = pool.invokeAll(taches);

    for (int i = 0; i < futurs.size(); i++) {
        try {
            ResultatNettoyage r = futurs.get(i).get();   // ne bloque plus : tout est fini
            fich++; lues += r.lignesLues(); ecrites += r.lignesEcrites(); mots += r.motsEcrits();
        } catch (ExecutionException e) {
            erreurs.add(fichiers.get(i).getFileName() + " : " + e.getCause());
        }
    }
} finally {
    pool.shutdown();
    if (!pool.awaitTermination(1, TimeUnit.MINUTES)) pool.shutdownNow();
}
         */
        long ms = (System.nanoTime() - t0) / 1_000_000;
        System.out.printf("%d fichiers, %d lues, %d écrites, %d mots, %d ms%n", fich, lues, ecrites, mots, ms);
        erreurs.forEach(e -> System.err.println("ERREUR " + e));
    }
}
