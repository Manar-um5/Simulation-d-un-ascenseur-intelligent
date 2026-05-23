import java.util.Random;

public class Immeuble {
    private Etage[] etages = new Etage[5];
    private Ascenseur ascenseur;

    public Immeuble() {
        for (int i = 0; i < 5; i++) etages[i] = new Etage(i);
        ascenseur = new Ascenseur(this);
    }

    public void demarrer() {
        Thread threadAscenseur = new Thread(ascenseur);
        threadAscenseur.setDaemon(true);
        threadAscenseur.start();

        Thread threadPersonnes = new Thread(() -> {
            Random rand = new Random();
            while (true) {
                try {
                    Thread.sleep(rand.nextInt(3000) + 2000);
                    int depart = rand.nextInt(5);
                    int destination;
                    do { destination = rand.nextInt(5); } while (destination == depart);
                    Personne p = new Personne(depart, destination);
                    etages[depart].ajouterPersonne(p);
                    System.out.println("Nouveau: " + p + " attend étage " + depart);
                } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
            }
        });
        threadPersonnes.setDaemon(true);
        threadPersonnes.start();
    }

    public Etage getEtage(int i) { return etages[i]; }
    public Ascenseur getAscenseur() { return ascenseur; }
}