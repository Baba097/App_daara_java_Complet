package sn.l2gl.group.daara.controller;

import sn.l2gl.group.daara.exception.ClasseIntrouvableException;
import sn.l2gl.group.daara.exception.ObjectDejaExistantException;
import sn.l2gl.group.daara.exception.SaisieInvalideException;
import sn.l2gl.group.daara.exception.SuppressionImpossibleException;
import sn.l2gl.group.daara.model.dao.ClasseDao;
import sn.l2gl.group.daara.model.dao.MaitreDao;
import sn.l2gl.group.daara.model.models.Classe;
import sn.l2gl.group.daara.model.models.Maitre;
import sn.l2gl.group.daara.model.models.Niveau;
import sn.l2gl.group.daara.util.CsvExporter;
import sn.l2gl.group.daara.view.ClasseView;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ClasseController {

    private final ClasseView vue;
    private final ClasseDao dao;
    private final MaitreDao maitreDao;

    private Classe classeSelectionne;

    public ClasseController(ClasseView vue) {
        this.vue = vue;
        this.dao = new ClasseDao();
        this.maitreDao = new MaitreDao();

        initialiser();
        ajouterListeners();
    }


    private void initialiser() {
        chargerNiveaux();
        chargerMaitres();
        rafraichir();
        reinitialiser();
    }


    private void chargerNiveaux() {
        vue.chargerNiveaux(Niveau.values());
    }

    private void chargerMaitres() {
        List<Maitre> maitres = maitreDao.listerTous();
        vue.chargerMaitres(maitres);
    }


    private void ajouterListeners() {
        vue.getBtnNouveau().addActionListener(e -> reinitialiser());
        vue.getBtnAjouter().addActionListener(e -> ajouter());
        vue.getBtnModifier().addActionListener(e -> modifier());
        vue.getBtnSupprimer().addActionListener(e -> supprimer());
        vue.getBoutonChercher().addActionListener(e -> rechercher());
        vue.getBoutonTout().addActionListener(e -> { vue.getChampRecherche().setText(""); rafraichir(); });
        vue.getBtnExporter().addActionListener(e -> {
            try {
                exporterCsv();
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(vue,ex.getMessage(),"Erreur!!!",JOptionPane.ERROR_MESSAGE);
            }
        });
        vue.getTableClasses().getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                chargerSelection();
            }
        });
    }


    private void ajouter() {
        String code = vue.getChampCode().getText().trim();
        String libelle = vue.getChampLibelle().getText().trim();
        Niveau niveau = (Niveau) vue.getCbNiveau().getSelectedItem();
        Maitre maitre = (Maitre) vue.getCbMaitre().getSelectedItem();

        try {
            dao.inserer(new Classe(code,libelle, niveau, maitre,new ArrayList<>()));
            JOptionPane.showMessageDialog(vue, "Classe ajoutée avec succès.");
            rafraichir();
            reinitialiser();

        } catch (SaisieInvalideException | ObjectDejaExistantException e) {
            JOptionPane.showMessageDialog(vue, e.getMessage(), "Erreur!!!", JOptionPane.WARNING_MESSAGE);
        }
    }


    private void modifier() {
        if (classeSelectionne == null) {
            JOptionPane.showMessageDialog(vue,"Sélectionnez une classe","Information", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        String code = vue.getChampCode().getText().trim();
        String libelle = vue.getChampLibelle().getText().trim();
        Niveau niveau = (Niveau) vue.getCbNiveau().getSelectedItem();
        Maitre maitre = (Maitre) vue.getCbMaitre().getSelectedItem();

        try {
            dao.modifier(new Classe(code,libelle,niveau,maitre,new ArrayList<>()));
            JOptionPane.showMessageDialog(vue, "Classe modifiée avec succès.");

            rafraichir();
            reinitialiser();
        } catch (SaisieInvalideException | ClasseIntrouvableException e) {
            JOptionPane.showMessageDialog(vue, e.getMessage(), "Erreur!!!", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void supprimer() {
        if (classeSelectionne == null) {
            JOptionPane.showMessageDialog(vue, "Sélectionnez une classe à supprimer.","Erreur!!!",JOptionPane.WARNING_MESSAGE);
            return;
        }
        String code = vue.getChampCode().getText().trim();

        int choix = JOptionPane.showConfirmDialog(vue, "Voulez-vous supprimer cette classe ?", "Confirmation", JOptionPane.YES_NO_OPTION);
        if (choix != JOptionPane.YES_OPTION) return;

        try {
            dao.supprimer(code);
            JOptionPane.showMessageDialog(vue, "Classe supprimée avec succès.");

            rafraichir();
            reinitialiser();
        } catch (ClasseIntrouvableException | SuppressionImpossibleException e) {
            JOptionPane.showMessageDialog(vue, e.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }}


    private void chargerSelection() {
        int ligne = vue.getTableClasses().getSelectedRow();

        if (ligne == -1) return;

        String code = vue.getTableClasses().getValueAt(ligne, 0).toString();

        Optional<Classe> classe = dao.trouver(code);
        if (classe.isPresent()) {
            classeSelectionne = classe.get();
            vue.remplir(classeSelectionne);
        }
    }


    private void rechercher() {
        String code = vue.getChampRecherche().getText().trim();
        if (code.isBlank()) {
            rafraichir();
            return;
        }
        try {
            List<Classe> resultat = dao.rechercherParCode(code);
            vue.afficher(resultat);
        }catch(Exception e){
            JOptionPane.showMessageDialog(vue,e.getMessage());
        }
    }


    private void exporterCsv() throws IOException {
        String[] entetes = new String[]{"Code","libelle","Niveau","Maitre"};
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
            String[] donneeLigne = new String[]{"","","",""};
            for (int colonne = 0; colonne < table.getColumnCount(); colonne++) {
                String valeur = (String) table.getValueAt(ligne, colonne);
                donneeLigne[colonne] = valeur;
            }
            donnee.add(donneeLigne);
        }
        return donnee;
    }

    /** Recharge la table et les texteShield depuis la base. */
    public void rafraichir() {vue.afficher(dao.listerTous());}

    public void reinitialiser(){
        vue.reinitialiser();
        classeSelectionne = null;
    }
}