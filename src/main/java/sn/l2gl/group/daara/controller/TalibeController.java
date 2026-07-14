package sn.l2gl.group.daara.controller;

import sn.l2gl.group.daara.exception.SuppressionImpossibleException;
import sn.l2gl.group.daara.exception.TalibeIntrouvableException;
import sn.l2gl.group.daara.exception.ObjectDejaExistantException;
import sn.l2gl.group.daara.exception.SaisieInvalideException;
import sn.l2gl.group.daara.model.dao.ClasseDao;
import sn.l2gl.group.daara.model.dao.TalibeDao;
import sn.l2gl.group.daara.model.models.Classe;
import sn.l2gl.group.daara.model.models.Talibe;
import sn.l2gl.group.daara.util.CsvExporter;
import sn.l2gl.group.daara.view.TalibeView;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class TalibeController {
    private final TalibeDao dao = new TalibeDao();
    private final ClasseDao classeDao = new ClasseDao();
    private final TalibeView vue;

    private Talibe talibeSelectionne;

    public TalibeController(TalibeView vue) {
        this.vue = vue;

        // Branchement des écouteurs : la vue n'a aucune logique métier
        vue.getBtnAjouter().addActionListener(e -> ajouter());
        vue.getBtnNouveau().addActionListener(e -> reinitialiser());
        vue.getBtnModifier().addActionListener(e -> modifier());
        vue.getBtnSupprimer().addActionListener(e -> supprimer());
        vue.getTableTalibes().getSelectionModel().addListSelectionListener(e -> {if (!e.getValueIsAdjusting()) remplirDepuisSelection();});
        vue.getBoutonChercher().addActionListener(e -> rechercher());
        vue.getBoutonTout().addActionListener(e -> { vue.getChampRecherche1().setText(""); vue.getChampRecherche2().setText(""); rafraichir();});
        vue.getBtnExporter().addActionListener(e -> {
            try {
                exporterCsv();
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(vue,ex.getMessage(),"Erreur!!!",JOptionPane.ERROR_MESSAGE);
            }
        });

        rafraichir();
    }


    private void rechercher() {
        String matricule = vue.getChampRecherche1().getText().trim();
        String nom = vue.getChampRecherche2().getText().trim();

        List<Talibe> talibes;

        try {
            if (nom.isEmpty() && matricule.isEmpty()) talibes = dao.listerTous();
            else if (matricule.isEmpty()) talibes = dao.rechercherParNom(nom);
            else talibes = dao.rechercherParMatricule(matricule);
        }
        catch(TalibeIntrouvableException e){
            JOptionPane.showMessageDialog(vue, e.getMessage(),"Information",JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        vue.afficher(talibes);
    }

    private void remplirDepuisSelection() {
        String matricule = vue.getMatriculeSelectionne();
        if (matricule == null) return;
        Optional<Talibe> talibe = dao.trouver(matricule);

        if (talibe.isPresent()) {
            talibeSelectionne = talibe.get();
            vue.remplir(talibeSelectionne);
        }
    }

    private void ajouter() {

        try{
            String matricule = vue.getChampMatricule().getText().trim();
            if (matricule.isBlank()){
                JOptionPane.showMessageDialog(vue,"Le matricule est obligatoire","Information", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            String nom = vue.getChampNom().getText().trim();
            String prenom = vue.getChampPrenom().getText().trim();

            String dateVue = vue.getChampDateNaissance().getText().trim();
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
            LocalDate date = LocalDate.parse(dateVue, formatter);

            String nomTuteur = vue.getChampNomTuteur().getText().trim();
            String telephone = vue.getChampTelephoneTuteur().getText().trim();
            Classe classe =(Classe)vue.getCbClasse().getSelectedItem();

            dao.inserer(new Talibe(matricule,prenom,nom,date,nomTuteur,telephone,classe,new ArrayList<>()));
            JOptionPane.showMessageDialog(vue, "Talibé ajouter avec succès.");
            reinitialiser();
            rafraichir();
        } catch (DateTimeParseException e) {
            JOptionPane.showMessageDialog(vue, "La date doit être dans le format jj/mm/aaaa", "Erreur!!!", JOptionPane.WARNING_MESSAGE);
        } catch (Exception e){
            JOptionPane.showMessageDialog(vue, e.getMessage(), "Erreur!!!", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void modifier(){
        if(talibeSelectionne == null){
            JOptionPane.showMessageDialog(vue,"Sélectionnez un talibé","Information", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        try{
            String matricule = vue.getChampMatricule().getText().trim();
            String nom = vue.getChampNom().getText().trim();
            String prenom = vue.getChampPrenom().getText().trim();

            String dateVue = vue.getChampDateNaissance().getText().trim();
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
            LocalDate date = LocalDate.parse(dateVue, formatter);

            String nomTuteur = vue.getChampNomTuteur().getText().trim();
            String telephone = vue.getChampTelephoneTuteur().getText().trim();
            Classe classe =(Classe)vue.getCbClasse().getSelectedItem();

            dao.modifier(new Talibe(matricule,prenom,nom,date,nomTuteur,telephone,classe,new ArrayList<>()));
            JOptionPane.showMessageDialog(vue, "Talibé modifier avec succès.");
            reinitialiser();
            rafraichir();

        }catch (DateTimeParseException e) {
            JOptionPane.showMessageDialog(vue, "La date doit être dans le format jj/mm/aaaa", "Erreur!!!", JOptionPane.WARNING_MESSAGE);
        }catch(Exception e) {
            JOptionPane.showMessageDialog(vue, e.getMessage(), "Erreur!!!", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void supprimer() {
        if (talibeSelectionne == null) {
            JOptionPane.showMessageDialog(vue, "Sélectionnez un talibe à supprimer.",
                    "Information", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        String matricule = vue.getChampMatricule().getText().trim();

        int confirmation = JOptionPane.showConfirmDialog(vue,
                "Supprimer le talibe « " + matricule + " » ?",
                "Confirmation", JOptionPane.YES_NO_OPTION);
        if (confirmation != JOptionPane.YES_OPTION) return;

        try {
            dao.supprimer(matricule);
            JOptionPane.showMessageDialog(vue, "Talibé supprimer avec succès.");
            reinitialiser();
            rafraichir();
        } catch (SuppressionImpossibleException | TalibeIntrouvableException ex) {
            JOptionPane.showMessageDialog(vue, ex.getMessage(), "Erreur!!!", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void exporterCsv() throws IOException {
        String[] entetes = new String[]{"Matricule", "Prénom", "Nom", "Date naissance", "Classe"};
        List<String[]> lignes = recupererDonneeTableau();
        JFileChooser fileChooser = new JFileChooser();

        if (lignes.isEmpty()) {
            JOptionPane.showMessageDialog(vue, "Pas de donnée trouvé dans le tableau", "INFORMATION", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int choix = fileChooser.showSaveDialog(vue);
        if (choix == JFileChooser.CANCEL_OPTION) return;

        File fichier = fileChooser.getSelectedFile();

        CsvExporter.exporter(fichier,entetes,lignes);
    }

    private List<String[]> recupererDonneeTableau(){
        DefaultTableModel table = vue.getTableModel();
        List<String[]> donnee = new ArrayList<>();

        for (int ligne = 0; ligne < table.getRowCount(); ligne++) {
            String[] donneeLigne = new String[]{"","","","",""};
            for (int colonne = 0; colonne < table.getColumnCount(); colonne++) {
                String valeur = (String) table.getValueAt(ligne, colonne);
                donneeLigne[colonne] = valeur;
            }
            donnee.add(donneeLigne);
        }
        return donnee;
    }

    private void chargerClasses() {
        List<Classe> classes = classeDao.listerTous();
        vue.chargerClasses(classes);
    }

    /** Recharge la table et les texteShield depuis la base. */
    public void rafraichir() {
        vue.afficher(dao.listerTous());
        chargerClasses();
    }

    private void reinitialiser() {
        vue.reinitialiser();
        talibeSelectionne = null;
    }
}

