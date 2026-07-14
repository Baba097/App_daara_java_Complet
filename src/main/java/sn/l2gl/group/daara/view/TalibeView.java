package sn.l2gl.group.daara.view;

import lombok.Getter;
import sn.l2gl.group.daara.model.models.Classe;
import sn.l2gl.group.daara.model.models.Talibe;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.text.MaskFormatter;
import java.awt.*;
import java.text.ParseException;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Getter
public class TalibeView extends JPanel {

    private JTextField champMatricule;
    private JTextField champPrenom;
    private JTextField champNom;
    private JTextField champDateNaissance;
    private JTextField champNomTuteur;
    private final MaskFormatter masque = new MaskFormatter("## ### ## ##");
    private final JFormattedTextField champTelephoneTuteur = new JFormattedTextField(masque);
    private JComboBox<Classe> cbClasse;

    private JButton btnNouveau;
    private JButton btnAjouter;
    private JButton btnModifier;
    private JButton btnSupprimer;
    private JButton btnExporter;

    private JTable tableTalibes;
    private DefaultTableModel tableModel;

    private final JTextField champRecherche1 = new JTextField(20);
    private final JTextField champRecherche2 = new JTextField(20);
    private final JButton boutonChercher = new JButton("Rechercher");
    private final JButton boutonTout = new JButton("Tout afficher");

    public TalibeView() throws ParseException {
        initialiserVue();
    }

    private void initialiserVue() {
        setLayout(new BorderLayout(10,10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel panelNord = new JPanel(new BorderLayout());

        panelNord.add(creerFormulaire(), BorderLayout.CENTER);
        panelNord.add(creerBoutons(), BorderLayout.SOUTH);

        add(panelNord, BorderLayout.NORTH);
        add(creerTable(), BorderLayout.CENTER);
        add(construireRecherche(), BorderLayout.SOUTH);

    }

    private JPanel creerFormulaire() {
        JPanel panel = new JPanel(new GridLayout(7,2,10,10));
        panel.setBorder(BorderFactory.createTitledBorder("Formulaire Talibé"));

        champMatricule = new JTextField();
        champPrenom = new JTextField();
        champNom = new JTextField();
        champDateNaissance = new JTextField();
        champNomTuteur = new JTextField();
        cbClasse = new JComboBox<>();

        panel.add(new JLabel("Matricule"));
        panel.add(champMatricule);

        panel.add(new JLabel("Prénom"));
        panel.add(champPrenom);

        panel.add(new JLabel("Nom"));
        panel.add(champNom);

        panel.add(new JLabel("Date naissance (jj/mm/aaaa)"));
        panel.add(champDateNaissance);

        panel.add(new JLabel("Nom du tuteur"));
        panel.add(champNomTuteur);

        panel.add(new JLabel("Téléphone tuteur"));
        panel.add(champTelephoneTuteur);

        panel.add(new JLabel("Classe"));
        panel.add(cbClasse);

        return panel;
    }

    private JPanel creerBoutons() {

        JPanel panel = new JPanel(new FlowLayout());

        btnNouveau = new JButton("Nouveau");
        btnAjouter = new JButton("Ajouter");
        btnModifier = new JButton("Modifier");
        btnSupprimer = new JButton("Supprimer");
        btnExporter = new JButton("Exporter(csv)");

        btnAjouter.setBackground(Color.GREEN);
        btnSupprimer.setBackground(Color.RED);
        btnSupprimer.setForeground(Color.WHITE);

        panel.add(btnNouveau);
        panel.add(btnAjouter);
        panel.add(btnModifier);
        panel.add(btnSupprimer);
        panel.add(btnExporter);

        return panel;

    }

    private JPanel construireRecherche() {

        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panel.setBorder(
                BorderFactory.createTitledBorder("Recherche par Matricule")
        );

        panel.add(new JLabel("Matricule"));
        panel.add(champRecherche1);
        panel.add(new JLabel("Nom"));
        panel.add(champRecherche2);
        panel.add(boutonChercher);
        panel.add(boutonTout);
        return panel;
    }

    private JScrollPane creerTable() {

        String[] colonnes = {"Matricule", "Prénom", "Nom", "Date naissance", "Classe"};

        tableModel = new DefaultTableModel(colonnes,0){
            @Override
            public boolean isCellEditable(int row,int column){
                return false;
            }
        };
        tableTalibes = new JTable(tableModel);
        tableTalibes.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );
        return new JScrollPane(tableTalibes);
    }

    public void afficher(List<Talibe> talibes){
        tableModel.setRowCount(0);
        for(Talibe talibe : talibes){
            tableModel.addRow(new Object[]{
                    talibe.getMatricule(),
                    talibe.getPrenom(),
                    talibe.getNom(),
                    talibe.getDateNaissance().toString(),
                    talibe.getClasse().toString()
            });
        }
    }

    public void remplir(Talibe talibe){
        if(talibe == null){return;}

        champMatricule.setText(talibe.getMatricule());
        champMatricule.setEditable(false);
        champPrenom.setText(talibe.getPrenom());
        champNom.setText(talibe.getNom());
        champDateNaissance.setText(talibe.getDateNaissance() == null ? "" : talibe.getDateNaissance().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
        champNomTuteur.setText(talibe.getNomTuteur());
        champTelephoneTuteur.setText(talibe.getTelephoneTuteur());
        cbClasse.setSelectedItem(talibe.getClasse());
    }

    public String getMatriculeSelectionne() {
        int ligne = tableTalibes.getSelectedRow();
        return ligne < 0 ? null : String.valueOf(tableModel.getValueAt(ligne, 0));
    }

    public void reinitialiser(){

        champMatricule.setText("");
        champMatricule.setEditable(true);
        champPrenom.setText("");
        champNom.setText("");
        champDateNaissance.setText("");
        champNomTuteur.setText("");
        champTelephoneTuteur.setText("");
        tableTalibes.clearSelection();
        if(cbClasse.getItemCount()>0){cbClasse.setSelectedIndex(0);}
    }

    public void chargerClasses(List<Classe> classes){
        cbClasse.removeAllItems();
        if(classes != null){
            for(Classe classe : classes){
                cbClasse.addItem(classe);
            }
        }
    }

}