package sn.l2gl.group.daara.view;


import lombok.Getter;
import sn.l2gl.group.daara.model.models.Appreciation;
import sn.l2gl.group.daara.model.models.Progression;
import sn.l2gl.group.daara.model.models.Talibe;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Vector;


@Getter
public class ProgressionView extends JPanel {

    //Formulaire
    private final JComboBox<Talibe> comboTalibe = new JComboBox<>();
    private final JTextField champSourate = new JTextField(15);
    private final JComboBox<String> cbAppreciation = new JComboBox<>();
    private final JSpinner spinnerVersets = new JSpinner(new SpinnerNumberModel(0, 0, 10000, 1));
    private final JSpinner spinnerDate = new JSpinner(new SpinnerDateModel());

    private final JButton boutonNouveau = new JButton("Nouveau");
    private final JButton boutonAjouter = new JButton("Ajouter");
    private final JButton boutonModifier = new JButton("Modifier");
    private final JButton boutonSupprimer = new JButton("Supprimer");
    private final JButton boutonExporterCsv = new JButton("Exporter csv");

    //Champ Recherche
    private final JTextField champRechercheParId = new JTextField(20);
    private final JTextField champRechercheParMatriculeTalibe = new JTextField(20);
    private final JButton boutonChercher = new JButton("Rechercher");
    private final JButton boutonTout = new JButton("Tout afficher");

    //JTable
    private JTable tableProgression;
    private DefaultTableModel tableModel;

    public ProgressionView() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        add(creerPanelRecherche(), BorderLayout.NORTH);
        add(creerTable(), BorderLayout.CENTER);
        add(construireFormulaire(), BorderLayout.SOUTH);
    }


    private JPanel construireFormulaire() {
        JPanel saisie = new JPanel(new GridLayout(3, 4, 30, 8));
        saisie.setBorder(BorderFactory.createTitledBorder("Formulaire Progression"));

        Vector<String> items = new Vector<>();
        for(Appreciation value : Appreciation.values()){
            items.add(value.getAppreciation());
        }

        cbAppreciation.setModel(new DefaultComboBoxModel<>(items));
        saisie.add(new JLabel("Talibé : "));
        saisie.add(comboTalibe);

        saisie.add(new JLabel("Appreciation"));
        saisie.add(cbAppreciation);

        saisie.add(new JLabel("Sourate : "));
        saisie.add(champSourate);

        saisie.add(new JLabel("Date : "));
        saisie.add(spinnerDate);

        saisie.add(new JLabel("Versets : "));
        saisie.add(spinnerVersets);

        boutonSupprimer.setBackground(Color.red);
        boutonSupprimer.setForeground(Color.WHITE);
        boutonAjouter.setBackground(Color.green);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));
        actions.add(boutonNouveau);
        actions.add(boutonAjouter);
        actions.add(boutonModifier);
        actions.add(boutonSupprimer);
        actions.add(boutonExporterCsv);

        JPanel bas = new JPanel(new BorderLayout());
        bas.add(saisie, BorderLayout.CENTER);
        bas.add(actions, BorderLayout.SOUTH);
        return bas;
    }

    private JPanel creerPanelRecherche(){
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        panel.setBorder(BorderFactory.createTitledBorder("Recherche par Id"));
        panel.add(new JLabel("Id :"));
        panel.add(champRechercheParId);
        panel.add(new JLabel("Matricule talibé :"));
        panel.add(champRechercheParMatriculeTalibe);
        panel.add(boutonChercher);
        panel.add(boutonTout);
        return panel;
    }


    private JScrollPane creerTable() {
        tableModel = new DefaultTableModel(
                new String[]{"ID", "Talibé", "Sourate", "Versets", "Date","Appreciation"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tableProgression = new JTable(tableModel);
        tableProgression.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        return new JScrollPane(tableProgression);
    }

    /** Remplit la table avec les progressions. */
    public void afficher(List<Progression> progressions) {
        tableModel.setRowCount(0);
        for (Progression p : progressions) {
            String dateStr = p.getDateEvaluation().format(DateTimeFormatter.ofPattern("dd-MM-yyyy"));
            String talibe = p.getTalibe().getPrenom() + " " + p.getTalibe().getNom();
            tableModel.addRow(new Object[]{p.getId().toString(), talibe, p.getSourate(), String.valueOf(p.getNombreVersets()), dateStr,p.getAppreciation().getAppreciation()});
        }
    }

    /** Recharge la combo des talibés. */
    public void rechargerTalibes(List<Talibe> talibes) {
        comboTalibe.removeAllItems();
        for (Talibe t : talibes) {
            comboTalibe.addItem(t);
        }
    }

    /** Remplit le formulaire avec une progression existante. */
    public void remplir(Progression p) {
        selectionnerTalibe(p.getTalibe());
        champSourate.setText(p.getSourate());
        spinnerVersets.setValue(p.getNombreVersets());
        spinnerDate.setValue(java.sql.Date.valueOf(p.getDateEvaluation()));
        cbAppreciation.setSelectedItem(p.getAppreciation().getAppreciation());
    }

    private void selectionnerTalibe(Talibe talibe) {
        for (int i = 0; i < comboTalibe.getItemCount(); i++) {
            if (comboTalibe.getItemAt(i).getMatricule().equals(talibe.getMatricule())) {
                comboTalibe.setSelectedIndex(i);
                return;
            }
        }
    }

    /** Vide le formulaire. */
    public void reinitialiser() {
        comboTalibe.setSelectedIndex(0);
        champSourate.setText("");
        spinnerVersets.setValue(0);
        spinnerDate.setValue(new java.util.Date());
        tableProgression.clearSelection();
    }

    /** ID de la ligne sélectionnée, ou null. */
    public Long getIdSelectionne() {
        int ligne = tableProgression.getSelectedRow();
        return ligne < 0 ? null : Long.valueOf(tableModel.getValueAt(ligne, 0).toString());
    }

    /** Talibé sélectionné. */
    public Talibe getTalibeSelectionne() {
        return (Talibe) comboTalibe.getSelectedItem();
    }
}