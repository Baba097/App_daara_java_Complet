package sn.l2gl.group.daara.view;

import sn.l2gl.group.daara.controller.ClasseController;
import sn.l2gl.group.daara.controller.MaitreController;
import sn.l2gl.group.daara.controller.ProgressionController;
import sn.l2gl.group.daara.controller.TalibeController;
import sn.l2gl.group.daara.util.HibernateUtil;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.text.ParseException;

public class AppDaara extends JFrame {

    //Constante des noms de pages
    public static final String PAGE_MAITRE = "maitre";
    public static final String PAGE_CLASSE = "classe";
    public static final String PAGE_TALIBE = "talibé";
    public static final String PAGE_PROGRESSION = "progression";
    public static final String PAGE_APROPOS = "apropos";
    public static final String PAGE_DOCUMENTATION = "documentation";

    //CardLayout, pour afficher les pages
    private JPanel contentPanel;
    private CardLayout cardLayout;

    //Initialisation de la vue (affichées une à la fois comme page centrale)
    private final MaitreView maitreView = new MaitreView();
    private final ClasseView classeView = new ClasseView();
    private final TalibeView talibeView = new TalibeView();
    private final ProgressionView progressionView = new ProgressionView();

    private final JPanel aProposView = new JPanel(new BorderLayout());
    private final JPanel documentationView = new JPanel(new BorderLayout());

    //Initialisation des controllers
    private ProgressionController progressionController = new ProgressionController(progressionView);
    private final ClasseController classeController = new ClasseController(classeView);
    private final MaitreController maitreController = new MaitreController(maitreView);
    private TalibeController talibeController = new TalibeController(talibeView);

    //Initialisation des JMenuItems
    private final JMenuItem itemMaitres = new JMenuItem("Maîtres");
    private final JMenuItem itemClasses = new JMenuItem("Classes");
    private final JMenuItem itemTalibes = new JMenuItem("Talibés");
    private final JMenuItem itemProgressions = new JMenuItem("Progressions");
    private final JMenuItem itemApropos = new JMenuItem("A propos");
    private final JMenuItem itemDocumentation = new JMenuItem("Documentation");
    private final JMenuItem itemRafraichir = new JMenuItem("Rafraichir");
    private final JMenuItem itemQuitter = new JMenuItem("Quitter");

    public AppDaara() throws ParseException {
        initialiserFenetre();
        initialiserMenu();
        initialiserContenu();
    }

    private void initialiserFenetre() {
        setTitle("Gestion d'une Daara");
        setSize(1200, 750);
        this.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE); // fermeture gérée manuellement
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
    }

    private void initialiserMenu() {
        JMenuBar menuBar = new JMenuBar();

        JMenu menuFichier = new JMenu("Fichier");
        JMenu menuAffichage = new JMenu("Affichage");
        JMenu menuAide = new JMenu("Aide");

        menuFichier.add(itemRafraichir);
        menuFichier.add(itemQuitter);

        menuAffichage.add(itemMaitres);
        menuAffichage.add(itemClasses);
        menuAffichage.add(itemTalibes);
        menuAffichage.add(itemProgressions);

        menuAide.add(itemApropos);
        menuAide.add(itemDocumentation);


        menuBar.add(menuFichier);
        menuBar.add(menuAffichage);
        menuBar.add(menuAide);

        setJMenuBar(menuBar);

        itemMaitres.addActionListener(e -> afficherPage(PAGE_MAITRE));
        itemClasses.addActionListener(e -> afficherPage(PAGE_CLASSE));
        itemTalibes.addActionListener(e -> afficherPage(PAGE_TALIBE));
        itemProgressions.addActionListener(e -> afficherPage(PAGE_PROGRESSION));
        itemApropos.addActionListener(e -> afficherPage(PAGE_APROPOS));
        itemDocumentation.addActionListener(e -> afficherPage(PAGE_DOCUMENTATION));
        itemRafraichir.addActionListener(e -> rafraichir_tout());
        itemQuitter.addActionListener(e -> quitter(this));
    }

    private void initialiserContenu() {
        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        aProposView.add(creerJScrollPaneTexte(getAproposTexte()));
        documentationView.add(creerJScrollPaneTexte(getDocumentationTexte()));

        contentPanel.add(maitreView, PAGE_MAITRE);
        contentPanel.add(classeView, PAGE_CLASSE);
        contentPanel.add(talibeView, PAGE_TALIBE);
        contentPanel.add(progressionView, PAGE_PROGRESSION);
        contentPanel.add(aProposView, PAGE_APROPOS);
        contentPanel.add(documentationView, PAGE_DOCUMENTATION);

        add(contentPanel, BorderLayout.CENTER);

        afficherPage(PAGE_MAITRE);
    }

    public void afficherPage(String nomPage) {
        cardLayout.show(contentPanel, nomPage);
    }


    // ----- Pages « Aide » ----------------------------------------------------

    private String getDocumentationTexte(){
        return """
                DOCUMENTATION — Gestion d'une Daara
                ===================================
                
                Application de gestion d'une Daara implémentant hibernate (JPA) + Java Swing, architecture MVC.
                
                PAGES
                -----
                • Classe      : créer, modifier et supprimer les classes du Daara gérer par un maitre.
                • Maitre      : Ajouter des maitres avec leur données (Matricule, Numéro de Téléphone).
                • Talibé      : Enregistrer les talibés inscrit dans le Daara dans une classe.
                • Progression : Possibilité d'ajouter une progression à un talibé pour suivre son apprentissage et sa maitrise du saint Coran.
                
                Fonctionnalité pour gérer l'exportation des données dans un fichier csv
                
                RELATIONS
                ---------
                •Classe → 1 Maitre (@ManyToOne)
                •Talibé → 1 Classe (@ManyToOne)
                •Progression → 1 Talibé (@ManyToOne)
                
                MENUS
                -----
                • Fichier   : rafraîchir toutes les données ou quitter l'application.
                • Affichage : changer de page — Classe / Maitre / Talibé / Progression.
                • Aide      : cette documentation et la boîte « À propos ».
                
                Astuce : utilisez le menu « Affichage » pour revenir aux pages de saisie.""";
    }

    private String getAproposTexte() {
        return """
                À PROPOS
                ========
                
                Gestion de Daara
                ----------------
                Cet application est le résultat d'un projet d'examen mettant au défie nos connaissances dans le développement d'application desktop \
                implémentant Java Swing + Hibernate (JPA) avec architecture MVC.
                
                Contexte du Projet :\s
                --------------------
                Une daara (école coranique) souhaite informatiser sa gestion. Elle accueille des talibés répartis dans des classes (halqas),
                chacune encadrée par un maître (serigne). Pour chaque talibé, la daara enregistre la progression dans la mémorisation du Coran
                au fil des évaluations vous devez développer une application de bureau permettant de gérer les maîtres, les classes, les talibés
                 \
                et leur progression, puis d'exporter les listes au format CSV.
                
                Entités imposés au projet : Classe, Maitre, Talibé, Progression
                
                Les Développeurs de l'application :\s
                -----------------------------------
                Mardorché MOULOUNDOU KIMBASSA
                Saïdat MATOUADI NZOUZI
                Khadidiatou NDIAYE
                Oumar VELLE
                
                Pour plus d'information sur l'application, veuillez vous referrer à la documentation""";
    }

    /** Cree un JScrollPane pour du texte en lecture seule. */
    private JScrollPane creerJScrollPaneTexte(String texte) {
        JTextArea zoneTexte = new JTextArea(texte);
        zoneTexte.setEditable(false);
        zoneTexte.setLineWrap(true);
        zoneTexte.setWrapStyleWord(true);
        zoneTexte.setMargin(new Insets(12, 12, 12, 12));
        zoneTexte.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        zoneTexte.setCaretPosition(0);
        return new JScrollPane(zoneTexte);
    }

    private void rafraichir_tout(){
        classeController.rafraichir();
        maitreController.rafraichir();
        talibeController.rafraichir();
        progressionController.rafraichir();
    }

    //Quitter l'application
    private void quitter(JFrame fenetre) {
        int confirmation = JOptionPane.showConfirmDialog(fenetre,
                "Quitter l'application ?", "Confirmation", JOptionPane.YES_NO_OPTION);
        if (confirmation != JOptionPane.YES_OPTION) return;
        HibernateUtil.shutdown();
        fenetre.dispose();
        System.exit(0);
    }

    /** Lance l'application sur l'Event Dispatch Thread. */
    public static void lancer() {
        SwingUtilities.invokeLater(() -> {
            AppDaara app;
            try {
                app = new AppDaara();
            } catch (ParseException e) {
                throw new RuntimeException(e);
            }

            // WindowListener — confirmer avant fermeture
            AppDaara finalApp = app;
            finalApp.setVisible(true);
            app.addWindowListener(new WindowAdapter() {
                @Override
                public void windowClosing(WindowEvent e) {
                    finalApp.quitter(finalApp);
                }
            });
        });
    }
}