package sn.l2gl.group.daara.controller;

import sn.l2gl.group.daara.exception.MaitreIntrouvableException;
import sn.l2gl.group.daara.exception.ObjectDejaExistantException;
import sn.l2gl.group.daara.exception.SaisieInvalideException;
import sn.l2gl.group.daara.exception.SuppressionImpossibleException;
import sn.l2gl.group.daara.model.dao.MaitreDao;
import sn.l2gl.group.daara.model.models.Maitre;
import sn.l2gl.group.daara.util.CsvExporter;
import sn.l2gl.group.daara.view.MaitreView;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class MaitreController {
    private final MaitreDao dao;
    private final MaitreView vue;
    private Maitre maitreSelectionne;

    public MaitreController(MaitreView vue){
        this.vue = vue;
        this.dao = new MaitreDao();

        // Branchement des écouteurs : la vue n'a aucune logique métier
        vue.getBtnAjouter().addActionListener(e -> ajouter());
        vue.getBtnNouveau().addActionListener(e -> reinitialiser());
        vue.getBtnModifier().addActionListener(e -> modifier());
        vue.getBtnSupprimer().addActionListener(e -> supprimer());
        vue.getTableMaitre().getSelectionModel().addListSelectionListener(e -> {if (!e.getValueIsAdjusting()) remplirDepuisSelection();});
        vue.getBtnChercher().addActionListener(e -> rechercher());
        vue.getBtnToutAfficher().addActionListener(e -> {
            vue.getChampRechercheParMatricule().setText("");
            vue.getChampRechercheParNom().setText("");
            rafraichir();
        });
        vue.getChampTelephone().addKeyListener(new KeyAdapter() {
            @Override
            public void keyTyped(KeyEvent e) {controleSaisieTelephone(e);}});
        vue.getBtnExporterCsv().addActionListener(e -> {
            try {
                exporterCsv();
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(vue,ex.getMessage(),"Erreur!!!",JOptionPane.ERROR_MESSAGE);
            }
        });
        rafraichir();
    }

    private void controleSaisieTelephone(KeyEvent e){
        char c = e.getKeyChar();
        if (!Character.isDigit(c)) {
            e.consume();
        }
    }

    private void ajouter() {
        String matricule = vue.getChampMatricule().getText().trim();
        String nom = vue.getChampNomComplet().getText().trim();
        String telephone = vue.getChampTelephone().getText().trim();

        try{
            dao.inserer(new Maitre(matricule, nom, telephone,new ArrayList<>()));
            JOptionPane.showMessageDialog(vue,"Maitre "+nom+" ajouté avec succès");
            reinitialiser();
            rafraichir();
        }catch(SaisieInvalideException | ObjectDejaExistantException e){
            JOptionPane.showMessageDialog(vue,e.getMessage(),"Erreur!!!",JOptionPane.WARNING_MESSAGE);
        }
    }

    private void exporterCsv() throws IOException {
        String[] entetes = new String[]{"Matricule","Nom complet","Numéro téléphone"};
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
            String[] donneeLigne = new String[]{"","",""};
            for (int colonne = 0; colonne < table.getColumnCount(); colonne++) {
                String valeur = (String) table.getValueAt(ligne, colonne);
                donneeLigne[colonne] = valeur;
            }
            donnee.add(donneeLigne);
        }
        return donnee;
    }

    private void modifier(){
        if (maitreSelectionne == null) {JOptionPane.showMessageDialog(vue,"Sélectionnez une maitre","Information", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        String matricule = vue.getChampMatricule().getText().trim();
        String nom = vue.getChampNomComplet().getText().trim();
        String telephone = vue.getChampTelephone().getText().trim();

        try{
            dao.modifier(new Maitre(matricule,nom,telephone,new ArrayList<>()));
            JOptionPane.showMessageDialog(vue,"Maitre "+nom+" modifié avec succès");
            reinitialiser();
            rafraichir();
        }catch(SaisieInvalideException | MaitreIntrouvableException e){
            JOptionPane.showMessageDialog(vue,e.getMessage(),"Erreur!!!",JOptionPane.WARNING_MESSAGE);
        }
    }

    private void supprimer() {
        if (maitreSelectionne == null) {
            JOptionPane.showMessageDialog(vue, "Sélectionnez un maitre à supprimer.", "Information", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        String matricule = vue.getChampMatricule().getText().trim();

        int confirmation = JOptionPane.showConfirmDialog(vue,
                "Voulez vous supprimer le maitre « " + matricule + " » ?",
                "Confirmation", JOptionPane.YES_NO_OPTION);
        if (confirmation != JOptionPane.YES_OPTION) return;

        try {
            dao.supprimer(matricule);
            JOptionPane.showMessageDialog(vue,"Le maitre matricule "+matricule+" a été supprimer avec succès");
            reinitialiser();
            rafraichir();
        } catch (SuppressionImpossibleException | MaitreIntrouvableException ex) {
            JOptionPane.showMessageDialog(vue,
                    ex.getMessage(),
                    "Erreur!!!", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void rechercher() {
        String matricule = vue.getChampRechercheParMatricule().getText().trim();
        String nom = vue.getChampRechercheParNom().getText().trim();

        List<Maitre> maitres;

        try {
            if (nom.isBlank() && matricule.isBlank()) maitres = dao.listerTous();
            else if (matricule.isBlank()) maitres = dao.rechercherParNom(nom);
            else maitres = dao.rechercherParMatricule(matricule);
        }
        catch(MaitreIntrouvableException e){
            JOptionPane.showMessageDialog(vue, e.getMessage(),"Information",JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        vue.afficher(maitres);
    }

    private void remplirDepuisSelection() {
        String matricule = vue.getMatriculeSelectionne();
        if (matricule == null || matricule.isBlank()) return;
        Optional<Maitre> maitre = dao.trouver(matricule);
        if (maitre.isPresent()){
            maitreSelectionne = maitre.get();
            vue.remplir(maitreSelectionne);
        }
    }

    /** Recharge la table et les texteShield depuis la base. */
    public void rafraichir() {vue.afficher(dao.listerTous());}

    private void reinitialiser() {
        vue.reinitialiser();
        maitreSelectionne = null;
    }
}
