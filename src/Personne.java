public class Personne {
    private static int compteur = 0;
    private int id;
    private int etageDepart;
    private int etageDestination;

    public Personne(int etageDepart, int etageDestination) {
        this.id = ++compteur;
        this.etageDepart = etageDepart;
        this.etageDestination = etageDestination;
    }

    public int getId() { return id; }
    public int getEtageDepart() { return etageDepart; }
    public int getEtageDestination() { return etageDestination; }

    @Override
    public String toString() {
        return "P" + id + "(" + etageDepart + "→" + etageDestination + ")";
    }
}