import javax.swing.*;
import java.awt.*;
import java.util.*;
import java.util.List;
import java.awt.*;
import java.util.*;

public class SimulationGUI extends JFrame {
    private Immeuble immeuble;
    private SimPanel panel;

    public SimulationGUI() {
        immeuble = new Immeuble();
        panel = new SimPanel(immeuble);
        setTitle("Ascenseur Intelligent");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(820, 620);
        add(panel);
        setLocationRelativeTo(null);
        setVisible(true);
        immeuble.demarrer();
        new javax.swing.Timer(100, e -> panel.repaint()).start();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(SimulationGUI::new);
    }
}

class SimPanel extends JPanel {
    private Immeuble immeuble;
    private static final int NB_ETAGES = 5;
    private static final int H = 100;
    private static final int MARGIN = 20;

    public SimPanel(Immeuble immeuble) {
        this.immeuble = immeuble;
        setBackground(new Color(240, 220, 180)); // fond beige comme l'image
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        Ascenseur asc = immeuble.getAscenseur();

        // ── Colonne gauche : étages + files d'attente ──
        for (int i = 0; i < NB_ETAGES; i++) {
            int etage = NB_ETAGES - 1 - i;
            int y = MARGIN + i * H;

            // Fond étage
            g2.setColor(new Color(200, 180, 140));
            g2.fillRect(MARGIN, y, 430, H - 4);
            g2.setColor(new Color(150, 120, 80));
            g2.drawRect(MARGIN, y, 430, H - 4);

            // Label étage
            g2.setColor(new Color(60, 60, 180));
            g2.setFont(new Font("Arial", Font.BOLD, 13));
            g2.fillRoundRect(MARGIN + 4, y + 30, 75, 28, 8, 8);
            g2.setColor(Color.WHITE);
            g2.drawString("Étage " + etage, MARGIN + 8, y + 49);

            // Flèches direction par étage
            dessinerFlechesEtage(g2, etage, MARGIN + 85, y + 20);

            // Personnes en attente
            Queue<Personne> file = immeuble.getEtage(etage).getFileAttente();
            int x = MARGIN + 130;
            for (Personne p : file) {
                dessinerPersonne(g2, p, x, y + 28);
                x += 35;
                if (x > MARGIN + 420) break; // limite d'affichage
            }
        }

        // ── Cabine ascenseur (colonne centrale) ──
        int iAff = NB_ETAGES - 1 - asc.getEtageActuel();
        int yAsc = MARGIN + iAff * H;

        // Porte/fond cabine
        g2.setColor(new Color(100, 120, 160));
        g2.fillRect(460, MARGIN, 120, NB_ETAGES * H - 4);
        g2.setColor(new Color(80, 100, 140));
        g2.drawRect(460, MARGIN, 120, NB_ETAGES * H - 4);

        // Cabine
        g2.setColor(new Color(160, 190, 230));
        g2.fillRoundRect(465, yAsc + 5, 110, H - 10, 12, 12);
        g2.setColor(Color.WHITE);
        g2.setStroke(new BasicStroke(2));
        g2.drawRoundRect(465, yAsc + 5, 110, H - 10, 12, 12);

        // Flèche direction dans la cabine
        String fleche = asc.getDirection() == 1 ? "▲" : "▼";
        Color couleurFleche = asc.getDirection() == 1 ? new Color(255, 220, 0) : new Color(255, 100, 100);
        g2.setFont(new Font("Arial", Font.BOLD, 20));
        g2.setColor(couleurFleche);
        g2.drawString(fleche, 510, yAsc + 28);

        // Passagers dans la cabine
        List<Personne> passagers = asc.getPassagers();
        int xP = 472;
        for (Personne p : passagers) {
            dessinerPersonne(g2, p, xP, yAsc + 38);
            xP += 28;
        }

        // ── Panneau info (colonne droite) ──
        dessinerPanneau(g2, asc, passagers);

        // ── Barre de statut ──
        g2.setColor(new Color(50, 50, 50));
        g2.fillRect(0, getHeight() - 28, getWidth(), 28);
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("Arial", Font.PLAIN, 12));
        g2.drawString("Cabine: " + passagers.size() + "/4  |  " +
            (asc.getDirection() == 1 ? "↑ Montée" : "↓ Descente") +
            "  |  Étage actuel: " + asc.getEtageActuel(), 15, getHeight() - 10);
    }

    private void dessinerFlechesEtage(Graphics2D g2, int etage, int x, int y) {
        // Vérifie s'il y a des gens qui montent ou descendent
        boolean montent = false, descendent = false;
        for (Personne p : immeuble.getEtage(etage).getFileAttente()) {
            if (p.getEtageDestination() > etage) montent = true;
            if (p.getEtageDestination() < etage) descendent = true;
        }

        // Flèche montée
        g2.setColor(montent ? new Color(0, 200, 0) : new Color(150, 150, 150));
        g2.setFont(new Font("Arial", Font.BOLD, 18));
        g2.drawString("▲", x, y + 18);

        // Flèche descente
        g2.setColor(descendent ? new Color(220, 50, 50) : new Color(150, 150, 150));
        g2.drawString("▼", x, y + 38);
    }

    private void dessinerPanneau(Graphics2D g2, Ascenseur asc, List<Personne> passagers) {
        int px = 600, py = MARGIN;
        int pw = 190, ph = NB_ETAGES * H - 4;

        // Fond panneau
        g2.setColor(new Color(40, 40, 60));
        g2.fillRoundRect(px, py, pw, ph, 15, 15);
        g2.setColor(new Color(100, 100, 150));
        g2.setStroke(new BasicStroke(2));
        g2.drawRoundRect(px, py, pw, ph, 15, 15);

        // Titre Destination
        g2.setColor(new Color(255, 200, 0));
        g2.setFont(new Font("Arial", Font.BOLD, 13));
        g2.drawString("Destinations :", px + 10, py + 30);

        // Destinations des passagers
        g2.setColor(new Color(255, 180, 0));
        g2.setFont(new Font("Arial", Font.BOLD, 22));
        int xD = px + 15;
        for (Personne p : passagers) {
            g2.drawString("" + p.getEtageDestination(), xD, py + 60);
            xD += 35;
        }

        // Séparateur
        g2.setColor(new Color(100, 100, 150));
        g2.drawLine(px + 10, py + 75, px + pw - 10, py + 75);

        // Direction
        g2.setColor(new Color(100, 220, 255));
        g2.setFont(new Font("Arial", Font.BOLD, 13));
        g2.drawString("Direction :", px + 10, py + 100);

        String dirTxt = asc.getDirection() == 1 ? "▲ Montée" : "▼ Descente";
        Color dirColor = asc.getDirection() == 1 ? new Color(0, 255, 100) : new Color(255, 100, 100);
        g2.setColor(dirColor);
        g2.setFont(new Font("Arial", Font.BOLD, 16));
        g2.drawString(dirTxt, px + 10, py + 125);

        // Séparateur
        g2.setColor(new Color(100, 100, 150));
        g2.drawLine(px + 10, py + 140, px + pw - 10, py + 140);

        // Étage actuel
        g2.setColor(new Color(100, 220, 255));
        g2.setFont(new Font("Arial", Font.BOLD, 13));
        g2.drawString("Étage actuel :", px + 10, py + 165);
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("Arial", Font.BOLD, 36));
        g2.drawString("" + asc.getEtageActuel(), px + pw/2 - 12, py + 210);

        // Séparateur
        g2.setColor(new Color(100, 100, 150));
        g2.drawLine(px + 10, py + 225, px + pw - 10, py + 225);

        // Capacité
        g2.setColor(new Color(100, 220, 255));
        g2.setFont(new Font("Arial", Font.BOLD, 13));
        g2.drawString("Capacité :", px + 10, py + 250);

        // Indicateurs passagers (carrés)
        for (int i = 0; i < 4; i++) {
            if (i < passagers.size()) {
                g2.setColor(new Color(0, 200, 100));
            } else {
                g2.setColor(new Color(80, 80, 100));
            }
            g2.fillRoundRect(px + 15 + i * 38, py + 260, 30, 30, 6, 6);
            if (i < passagers.size()) {
                g2.setColor(Color.BLACK);
                g2.setFont(new Font("Arial", Font.BOLD, 12));
                g2.drawString("" + passagers.get(i).getEtageDestination(), px + 24 + i * 38, py + 280);
            }
        }
    }

    private void dessinerPersonne(Graphics2D g2, Personne p, int x, int y) {
        Color[] couleurs = {Color.RED, new Color(0,180,0), Color.ORANGE, Color.MAGENTA,
                            Color.CYAN, Color.PINK, Color.YELLOW, new Color(150,100,255)};
        // Corps
        g2.setColor(couleurs[p.getId() % couleurs.length]);
        g2.fillOval(x, y, 26, 26);
        // Contour
        g2.setColor(Color.BLACK);
        g2.setStroke(new BasicStroke(1));
        g2.drawOval(x, y, 26, 26);
        // Numéro destination
        g2.setColor(Color.BLACK);
        g2.setFont(new Font("Arial", Font.BOLD, 11));
        g2.drawString("" + p.getEtageDestination(), x + 8, y + 17);
    }
}