

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.event.MouseMotionListener;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.swing.JFrame;
import javax.swing.JPanel;



public class TableauBlanc implements ServiceTableauBlanc{
    JPanel    canevas;
    Color     couleur_courante   = Color.black;
    Color[]   couleurs_possibles = { Color.black, Color.white, Color.blue, Color.green, Color.red, Color.yellow };
    Map<String,ServiceTableauBlanc> interlocuteurs = new HashMap<>();
    boolean dessinEnvoye = false;

    public JPanel CreerPaletteCouleur() { // Pallette des couleurs possibles
        final JPanel p = new JPanel() {
            public void paint(Graphics g) {
                for (int i = 0; i < couleurs_possibles.length; i++) {
                    int dx = (int) ((300.0/couleurs_possibles.length) * i);
                    int tx = (int) ((300.0/couleurs_possibles.length));
                    g.setColor( couleurs_possibles[i] );
                    if ( ! couleur_courante.equals(couleurs_possibles[i]) )
                        g.fillRect(dx, 0, tx, 20);
                    else
                        g.drawRect(dx, 0, tx, 20);
                }
            }
            };

        p.setPreferredSize(new Dimension(300,20));
    
        p.addMouseListener(new MouseListener() {
            public void mousePressed(MouseEvent arg0) { // changer de couleur
                int i = (int) ( (arg0.getX()) / (300./couleurs_possibles.length) );
                couleur_courante = couleurs_possibles[i];
                p.repaint();            
            }
            
            public void mouseReleased(MouseEvent arg0) { }
            public void mouseExited(MouseEvent arg0) { }
            public void mouseEntered(MouseEvent arg0) { }
            public void mouseClicked(MouseEvent arg0) { }
            });
        
        return (p);
    }

    public TableauBlanc() {
        canevas = new JPanel(); // Création de la zone de dessin
        canevas.setPreferredSize(new Dimension(300, 300));
        JPanel palette = CreerPaletteCouleur(); // Création de la zone de couleur (voir plus haut)
        JPanel global = new JPanel(); // Créer un panel global et y poser la palette et le canevas
        global.setLayout(new BorderLayout());
        global.add(canevas, BorderLayout.CENTER);
        global.add(palette, BorderLayout.SOUTH);
        JFrame fenetre = new JFrame(); // Créer une fenêtre avec le panel global
        fenetre.setContentPane(global);
        fenetre.pack();
        fenetre.setVisible(true);
        fenetre.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        canevas.addMouseMotionListener(new MouseMotionListener() { // Gestion des mouvements de souris
            public void mouseDragged(MouseEvent arg0) {
                Dessin d = new Dessin();
                d.x = arg0.getX();
                d.y = arg0.getY();
                d.c = couleur_courante;

                afficherMessage(d);
                partagerMessage(d);
                // Voir la méthode plus haut 
            }

            public void mouseMoved(MouseEvent arg0) {
            }
        });
    }
    
    public void partagerMessage(Dessin d) {
        for (String interlocuteur : interlocuteurs.keySet()) {
            try {
                interlocuteurs.get(interlocuteur).afficherMessage(d);
            } catch (RemoteException e) {
                e.printStackTrace();
                System.out.println("Kick de " + interlocuteur);
                interlocuteurs.remove(interlocuteur);
            }
        }
    }

    public void afficherMessage(Dessin d) { // Dessiner un dessin sur le canevas
        Graphics g = canevas.getGraphics();
        g.setColor(d.c);
        g.fillRect(d.x - 5, d.y - 5, 10, 10);
    }
    
    public void dessiner(String image) throws IOException {
        if (image.endsWith(".gif")) {
            this.dessinerGif(image);
        } else {
            dessinerImage(ImageIO.read(new File(image)));
        }
    }

    public void dessinerImage(BufferedImage image) {

        try {

                int width = image.getWidth();
                int height = image.getHeight();

                for (int y = 0; y < height; y++){
                    for (int x = 0; x < width; x++){
                        int pixel = image.getRGB(x, y);
                        int red = (pixel >> 16) & 0xff;
                        int green = (pixel >> 8) & 0xff;
                        int blue = pixel & 0xff;
                        Color color = new Color(red, green, blue);
                        Dessin d = new Dessin();
                        d.x = x; d.y = y; d.c = color;
                        afficherMessage(d);
                        partagerMessage(d);
                        
                    }
                }

            } catch (Exception e) {
                System.out.println(e.getMessage());
            }
    }

    public void dessinerGif(String fichier) {
    
        // File gif = new File(fichier);

        // ArrayList<BufferedImage> frames = new ArrayList<BufferedImage>();
        // ImageReader ir = new GIFImageReader(new GIFImageReaderSpi());
        // ir.setInput(ImageIO.createImageInputStream(gif));
        // for(int i = 0; i < ir.getNumImages(true); i++) {
        //     frames.add(ir.getRawImageType(i).createBufferedImage(ir.getWidth(i), ir.getHeight(i)));
        // }
    }

    @Override
    public void enregisterClient(ServiceTableauBlanc s, String ip) throws RemoteException {
        this.interlocuteurs.put(ip, s);
    }
    

}