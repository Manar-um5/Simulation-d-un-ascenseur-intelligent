import java.util.LinkedList;
import java.util.Queue;

public class Etage {
    private int numero;
    private Queue<Personne> fileAttente = new LinkedList<>();

    public Etage(int numero) { this.numero = numero; }

    public synchronized void ajouterPersonne(Personne p) { fileAttente.add(p); }
    public synchronized Personne retirerPersonne() { return fileAttente.poll(); }
    public synchronized Queue<Personne> getFileAttente() { return new LinkedList<>(fileAttente); }
    public synchronized void retirerPersonneSpecifique(Personne p) { fileAttente.remove(p); }
    public synchronized int getNombrePersonnes() { return fileAttente.size(); }
    public int getNumero() { return numero; }
}