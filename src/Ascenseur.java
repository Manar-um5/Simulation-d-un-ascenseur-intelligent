import java.util.*;

public class Ascenseur implements Runnable {
    private int etageActuel = 0;
    private int direction = 1;
    private List<Personne> passagers = new ArrayList<>();
    private final int CAPACITE_MAX = 4;
    private Immeuble immeuble;

    public Ascenseur(Immeuble immeuble) { this.immeuble = immeuble; }

    @Override
    public void run() {
        while (true) {
            try {
                debarquerPersonnes();
                // Changer direction aux extrêmes AVANT d'embarquer
                if (etageActuel >= 4) direction = -1;
                if (etageActuel <= 0) direction = 1;
                embarquerPersonnes();
                Thread.sleep(1000);
                deplacer();
            } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
        }
    }

    private void deplacer() {
        if (passagers.isEmpty() && !yaPersonneDansDirection()) {
            direction = -direction;
        }
        etageActuel += direction;
        etageActuel = Math.max(0, Math.min(4, etageActuel));
    }

    private boolean yaPersonneDansDirection() {
        for (int i = 0; i < 5; i++) {
            for (Personne p : immeuble.getEtage(i).getFileAttente()) {
                int dir = p.getEtageDestination() > p.getEtageDepart() ? 1 : -1;
                if (dir == direction) return true;
            }
        }
        return false;
    }

    private void embarquerPersonnes() {
        Etage etage = immeuble.getEtage(etageActuel);
        List<Personne> copieFile = new ArrayList<>(etage.getFileAttente());
        List<Personne> aEmbarquer = new ArrayList<>();

        for (Personne p : copieFile) {
            if (passagers.size() + aEmbarquer.size() >= CAPACITE_MAX) break;
            int dir = p.getEtageDestination() > etageActuel ? 1 : -1;
            if (dir == direction) {
                aEmbarquer.add(p);
            }
        }

        for (Personne p : aEmbarquer) {
            etage.retirerPersonneSpecifique(p);
            passagers.add(p);
            System.out.println("Monte: " + p + " à étage " + etageActuel);
        }
    }

    private void debarquerPersonnes() {
        List<Personne> aDescendre = new ArrayList<>();
        for (Personne p : passagers) {
            if (p.getEtageDestination() == etageActuel) {
                aDescendre.add(p);
            }
        }
        for (Personne p : aDescendre) {
            passagers.remove(p);
            System.out.println("Descend: " + p + " à étage " + etageActuel);
        }
    }

    public int getEtageActuel() { return etageActuel; }
    public int getDirection() { return direction; }
    public List<Personne> getPassagers() { return new ArrayList<>(passagers); }
}