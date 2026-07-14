package sn.l2gl.group.daara.view;

import lombok.Getter;
import sn.l2gl.group.daara.model.models.Maitre;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.text.MaskFormatter;
import java.awt.*;
import java.text.ParseException;
import java.util.List;

@Getter
public class MaitreView extends JPanel {

    //Formulaire
    private final JLabel labelMatricule = new JLabel("Matricule :");
    private final JLabel labelNomComplet = new JLabel("Nom Complet:");
    private final JLabel labelTelephone = new JLabel("Numéro de Téléphone:");
    private final JTextField champMatricule = new JTextField(20);
    private final JTextField champNomComplet = new JTextField(20);
    private final MaskFormatter masque = new MaskFormatter("## ### ## ##");
    private final JFormattedTextField champTelephone = new JFormattedTextField(masque);
    private final JButton btnNouveau = new JButton("Nouveau");
    private final JButton btnAjouter = new JButton("Ajouter");
    private final JButton btnModifier = new JButton("Modifier");
    private final JButton btnSupprimer = new JButton("Supprimer");
    private final JButton btnExporterCsv = new JButton("Exporter csv");

    //Champ Recherche
    private final JTextField champRechercheParMatricule = new JTextField(20);
    private final JTextField champRechercheParNom = new JTextField(20);
    private final JButton btnChercher = new JButton("Rechercher");
    private final JButton btnToutAfficher = new JButton("Tout afficher");

    //Table
    private DefaultTableModel tableModel;
    private JTable tableMaitre;

    public MaitreView() throws ParseException {
        initialiserVue();
    }

    private void initialiserVue(){
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel panelSud = new JPanel(new BorderLayout());
        panelSud.add(creerPanelFormulaire(), BorderLayout.CENTER);
        panelSud.add(creerPanelBoutonFormulaire(), BorderLayout.SOUTH);

        add(creerPanelRecherche(), BorderLayout.NORTH);
        add(creerTable(), BorderLayout.CENTER);
        add(panelSud, BorderLayout.SOUTH);
    }

    private JPanel creerPanelFormulaire(){
        JPanel panel = new JPanel(new GridLayout(3, 2, 10, 10));;

        panel.setBorder(BorderFactory.createTitledBorder("Formulaire Maitre"));

        panel.add(labelMatricule);
        panel.add(champMatricule);

        panel.add(labelNomComplet);
        panel.add(champNomComplet);

        panel.add(labelTelephone);
        panel.add(champTelephone);

        return panel;
    }

    private JPanel creerPanelBoutonFormulaire() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));

        btnSupprimer.setBackground(Color.red);
        btnSupprimer.setForeground(Color.WHITE);
        btnAjouter.setBackground(Color.green);

        panel.add(btnNouveau);
        panel.add(btnAjouter);
        panel.add(btnModifier);
        panel.add(btnSupprimer);
        panel.add(btnExporterCsv);

        return panel;
    }

    private JPanel creerPanelRecherche(){
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        panel.setBorder(BorderFactory.createTitledBorder("Recherche par Matricule ou par Nom"));
        panel.add(new JLabel("Matricule :"));
        panel.add(champRechercheParMatricule);
        panel.add(new JLabel("Nom Complet :"));
        panel.add(champRechercheParNom);
        panel.add(btnChercher);
        panel.add(btnToutAfficher);
        return panel;
    }

    private JScrollPane creerTable() {
        String[] colonnes = {"Matricule", "Nom Complet", "Numéro de Téléphone"};
        tableModel = new DefaultTableModel(colonnes, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tableMaitre = new JTable(tableModel);
        tableMaitre.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        return new JScrollPane(tableMaitre);
    }

    public void afficher(List<Maitre> maitres) {
        tableModel.setRowCount(0);

        for (Maitre maitre : maitres) {
            Object matricule = maitre.getMatricule();
            Object nomComplet = maitre.getNomComplet();
            Object telephone = maitre.getTelephone();

            tableModel.addRow(new Object[]{matricule,nomComplet,telephone});
        }
    }

    public void remplir(Maitre maitre) {
        if (maitre == null) {
            return;
        }

        champMatricule.setText(maitre.getMatricule() == null ? "" : maitre.getMatricule());
        champNomComplet.setText(maitre.getNomComplet() == null ? "" : maitre.getNomComplet());
        champTelephone.setText(maitre.getTelephone() == null ? "" : maitre.getTelephone());
        champMatricule.setEditable(false);
    }

    public String getMatriculeSelectionne() {
        int ligne = tableMaitre.getSelectedRow();
        return ligne < 0 ? null : String.valueOf(tableModel.getValueAt(ligne, 0));
    }

    public void reinitialiser() {
        champMatricule.setText("");
        champMatricule.setEditable(true);
        champMatricule.requestFocusInWindow();
        champNomComplet.setText("");
        champTelephone.setText("");
        tableMaitre.clearSelection();
        champMatricule.requestFocusInWindow();
    }
}