package sn.l2gl.group.daara.controller;

import sn.l2gl.group.daara.exception.ObjectDejaExistantException;
import sn.l2gl.group.daara.exception.ProgressionIntrouvableException;
import sn.l2gl.group.daara.exception.SaisieInvalideException;
import sn.l2gl.group.daara.model.dao.ProgressionDao;
import sn.l2gl.group.daara.model.dao.TalibeDao;
import sn.l2gl.group.daara.model.models.Appreciation;
import sn.l2gl.group.daara.model.models.Progression;
import sn.l2gl.group.daara.model.models.Talibe;
import sn.l2gl.group.daara.util.CsvExporter;
import sn.l2gl.group.daara.view.ProgressionView;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.event.ActionEvent;
import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;


public class ProgressionController {

    private final ProgressionDao progressionDao = new ProgressionDao();
    private final TalibeDao talibeDao = new TalibeDao();
    private final ProgressionView vue;
    private Progression progressionSelectionne;

    public ProgressionController(ProgressionView vue) {
        this.vue = vue;

        // Branchement des écouteurs
        vue.getBoutonChercher().addActionListener(e -> rechercher());
        vue.getBoutonTout().addActionListener(e -> {
            vue.getChampRechercheParId().setText("");
            vue.getChampRechercheParMatriculeTalibe().setText("");
            rafraichir();
        });
        vue.getBoutonNouveau().addActionListener(e -> reinitialiser());
        vue.getBoutonAjouter().addActionListener(this::enregistrer);
        vue.getBoutonModifier().addActionListener(this::enregistrer);
        vue.getBoutonSupprimer().addActionListener(e -> supprimer());
        vue.getTableProgression().getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) remplirDepuisSelection();
        });
        vue.getBoutonExporterCsv().addActionListener(e -> {
            try {
                exporterCsv();
            } catch (IOException ex) {
                throw new RuntimeException(ex);
            }
        });

        rafraichir();
    }

    /** Recharge la table et la combo des talibés. */
    public void rafraichir() {
        vue.rechargerTalibes(talibeDao.listerTous());
        vue.afficher(progressionDao.listerTous());
    }

    private void rechercher() {
        try {
            long id;
            String idVue = vue.getChampRechercheParId().getText().trim();
            if (idVue.isBlank()){
                id = 0L;
            }else id = Long.parseLong(idVue);

            String matricule = vue.getChampRechercheParMatriculeTalibe().getText().trim();
            if (id >= 1L) {
                vue.afficher(progressionDao.rechercherParId(id));
            } else if(!matricule.isBlank()){
                vue.afficher(progressionDao.rechercherParMatriculeTalibe(matricule));
            }else {
                JOptionPane.showMessageDialog(vue,"Information saisie incorrect","Erreur!!!",JOptionPane.ERROR_MESSAGE);
                rafraichir();
            }

        }catch (NumberFormatException e){
            JOptionPane.showMessageDialog(vue,"Mauvais Id saisie","Erreur!!!",JOptionPane.ERROR_MESSAGE);
        }catch (ProgressionIntrouvableException e){
            JOptionPane.showMessageDialog(vue,e.getMessage(),"Erreur!!!",JOptionPane.ERROR_MESSAGE);

        }
    }

    private void remplirDepuisSelection() {
        Long id = vue.getIdSelectionne();
        if (id == null) return;
        progressionDao.trouver(id).ifPresent(p -> {
            progressionSelectionne = p;
            vue.remplir(p);
        });
    }

    private void enregistrer(ActionEvent e) {
        String src = ((JButton) e.getSource()).getText();
        try {
            Talibe talibe = vue.getTalibeSelectionne();
            String sourate = vue.getChampSourate().getText().trim();
            int verset = (Integer)vue.getSpinnerVersets().getValue();
            String appreciation = (String)vue.getCbAppreciation().getSelectedItem();
            Date dateSelectionnee = (Date) vue.getSpinnerDate().getValue();

            LocalDate date = dateSelectionnee.toInstant()
                    .atZone(ZoneId.systemDefault())
                    .toLocalDate();

            Progression progression = (progressionSelectionne == null) ? new Progression() : progressionSelectionne;
            progression.setTalibe(talibe);
            progression.setSourate(sourate);
            progression.setNombreVersets(verset);
            progression.setAppreciation(Appreciation.getAPartirDeLaValeur(appreciation));
            progression.setDateEvaluation(date);

            if (progressionSelectionne == null && Objects.equals(src, "Ajouter")) {
                progressionDao.inserer(progression);
                JOptionPane.showMessageDialog(vue, "Progression ajouter avec succès");
            } else if (progressionSelectionne != null && Objects.equals(src, "Modifier")){
                progressionDao.modifier(progression);
                JOptionPane.showMessageDialog(vue, "Progression modifier avec succès");
            }else if(progressionSelectionne == null && Objects.equals(src, "Modifier")) {
                JOptionPane.showMessageDialog(vue, "Action Impossible, vous devez sélectionner une progression avant de modifier");
            }else
                JOptionPane.showMessageDialog(vue, "Action Impossible, cette progression existe déja");

            reinitialiser();
            rafraichir();
        }
        catch(SaisieInvalideException | ObjectDejaExistantException | ProgressionIntrouvableException ex){
            JOptionPane.showMessageDialog(vue, ex.getMessage(), "Erreur", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void supprimer() {
        if (progressionSelectionne == null) {
            JOptionPane.showMessageDialog(vue, "Sélectionnez une progression à supprimer.",
                    "Information", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        Long id = vue.getIdSelectionne();

        int confirmation = JOptionPane.showConfirmDialog(vue,
                "Supprimer cette progression ?", "Confirmation", JOptionPane.YES_NO_OPTION);
        if (confirmation != JOptionPane.YES_OPTION) return;

        try {
            progressionDao.supprimer(id);
            JOptionPane.showMessageDialog(vue, "Progression supprimer avec succès");

            reinitialiser();
            rafraichir();
        }catch (Exception e){
            JOptionPane.showMessageDialog(vue, e.getMessage(), "Information", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void exporterCsv() throws IOException {
        String[] entetes = new String[]{"Id","Talibé","Sourate","Versets","Date","Appreciation"};
        List<String[]> lignes = recupererDonneeTableau();
        JFileChooser fileChooser = new JFileChooser();

        if (lignes.isEmpty()) {
            JOptionPane.showMessageDialog(vue, "Pas de donnée trouvé dans le tableau", "INFORMATION", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int choix = fileChooser.showSaveDialog(vue);

        if (choix == JFileChooser.CANCEL_OPTION)
            return;
        File fichier = fileChooser.getSelectedFile();

        CsvExporter.exporter(fichier,entetes,lignes);
    }

    private List<String[]> recupererDonneeTableau(){
        DefaultTableModel table = vue.getTableModel();
        List<String[]> donnee = new ArrayList<>();

        for (int ligne = 0; ligne < table.getRowCount(); ligne++) {
            String[] donneeLigne = new String[]{"","","","","",""};
            for (int colonne = 0; colonne < table.getColumnCount(); colonne++) {
                String valeur = (String) table.getValueAt(ligne, colonne);
                donneeLigne[colonne] = valeur;
            }
            donnee.add(donneeLigne);
        }
        return donnee;
    }

    private void reinitialiser() {
        vue.reinitialiser();
        progressionSelectionne = null;
    }
}