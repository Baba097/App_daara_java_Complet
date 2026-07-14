package sn.l2gl.group.daara.view;

import lombok.Getter;
import sn.l2gl.group.daara.model.models.Classe;
import sn.l2gl.group.daara.model.models.Maitre;
import sn.l2gl.group.daara.model.models.Niveau;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

@Getter
public class ClasseView extends JPanel {

    // Formulaire
    private JTextField champCode;
    private JTextField champLibelle;
    private JComboBox<Niveau> cbNiveau;
    private JComboBox<Maitre> cbMaitre;

    // Button
    private JButton btnNouveau;
    private JButton btnAjouter;
    private JButton btnModifier;
    private JButton btnSupprimer;
    private JButton btnExporter;
    private JTable tableClasses;

    // Recherche
    private final JTextField champRecherche = new JTextField(20);
    private final JButton boutonChercher = new JButton("Rechercher");
    private final JButton boutonTout = new JButton("Tout afficher");

    // Table
    private DefaultTableModel tableModel;

    public ClasseView() {
        initialiserVue();
    }

    private void initialiserVue() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel panelFormulaire = creerPanelFormulaire();
        JPanel panelBoutons = creerPanelBoutons();
        JScrollPane scrollPane = creerTable();

        JPanel panelNord = new JPanel(new BorderLayout());

        panelNord.add(panelFormulaire, BorderLayout.CENTER);
        panelNord.add(panelBoutons, BorderLayout.SOUTH);

        add(panelNord, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(creerPanelRecherche(),BorderLayout.SOUTH);
    }

    private JPanel creerPanelFormulaire() {
        JPanel panel = new JPanel(new GridLayout(4, 2, 10, 10));

        JLabel lblCode = new JLabel("Code :");
        JLabel lblLibelle = new JLabel("Libellé classe :");
        JLabel lblNiveau = new JLabel("Niveau :");
        JLabel lblMaitre = new JLabel("Maître :");

        champCode = new JTextField();
        champLibelle = new JTextField();

        cbNiveau = new JComboBox<>(Niveau.values());
        cbMaitre = new JComboBox<>();

        panel.setBorder(BorderFactory.createTitledBorder("Formulaire Classe"));

        panel.add(lblCode);
        panel.add(champCode);

        panel.add(lblLibelle);
        panel.add(champLibelle);

        panel.add(lblNiveau);
        panel.add(cbNiveau);

        panel.add(lblMaitre);
        panel.add(cbMaitre);

        return panel;
    }

    private JPanel creerPanelBoutons() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));

        btnNouveau = new JButton("Nouveau");
        btnAjouter = new JButton("Ajouter");
        btnModifier = new JButton("Modifier");
        btnSupprimer = new JButton("Supprimer");
        btnExporter = new JButton("Exporter(csv)");

        btnSupprimer.setBackground(Color.red);
        btnSupprimer.setForeground(Color.WHITE);
        btnAjouter.setBackground(Color.green);

        panel.add(btnNouveau);
        panel.add(btnAjouter);
        panel.add(btnModifier);
        panel.add(btnSupprimer);
        panel.add(btnExporter);
        panel.add(boutonTout);
        panel.add(boutonChercher);

        return panel;
    }

    private JPanel creerPanelRecherche(){
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        panel.setBorder(BorderFactory.createTitledBorder("Recherche par code"));
        panel.add(new JLabel("Code :"));
        panel.add(champRecherche);
        panel.add(boutonChercher);
        panel.add(boutonTout);
        return panel;
    }

    private JScrollPane creerTable() {
        String[] colonnes = {"Code", "Libellé", "Niveau", "Maître"};
        tableModel = new DefaultTableModel(colonnes, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tableClasses = new JTable(tableModel);
        tableClasses.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        return new JScrollPane(tableClasses);
    }

    public void afficher(List<Classe> classes) {
        tableModel.setRowCount(0);

        for (Classe classe : classes) {
            Object code = classe.getCode();
            Object libelle = classe.getLibelle();

            String niveau = "";
            if (classe.getNiveau() != null) {
                niveau = classe.getNiveau().name();
            }

            String maitre = "";
            if (classe.getMaitre() != null) {
                maitre = classe.getMaitre().toString();
            }

            tableModel.addRow(new Object[]{code, libelle, niveau, maitre});
        }
    }

    public void remplir(Classe classe) {
        if (classe == null) {
            return;
        }

        champCode.setText(classe.getCode() == null ? "" : classe.getCode());
        champLibelle.setText(classe.getLibelle() == null ? "" : classe.getLibelle());

        if (classe.getNiveau() != null) {
            cbNiveau.setSelectedItem(classe.getNiveau());
        }

        if (classe.getMaitre() != null) {
            cbMaitre.setSelectedItem(classe.getMaitre());
        }
        champCode.setEditable(false);
    }


    public void chargerNiveaux(Niveau[] niveaux) {
        cbNiveau.removeAllItems();

        if (niveaux != null) {
            for (Niveau niveau : niveaux) {
                cbNiveau.addItem(niveau);
            }
        }
    }


    public void chargerMaitres(List<Maitre> maitres) {
        cbMaitre.removeAllItems();

        if (maitres != null) {
            for (Maitre maitre : maitres) {
                cbMaitre.addItem(maitre);
            }
        }
    }

    public void reinitialiser() {
        champCode.setText("");
        champCode.setEditable(true);
        champCode.requestFocusInWindow();
        champLibelle.setText("");

        if (cbNiveau.getItemCount() > 0) {
            cbNiveau.setSelectedIndex(0);
        }

        if (cbMaitre.getItemCount() > 0) {
            cbMaitre.setSelectedIndex(0);
        }

        tableClasses.clearSelection();
        btnAjouter.setEnabled(true);
    }
}