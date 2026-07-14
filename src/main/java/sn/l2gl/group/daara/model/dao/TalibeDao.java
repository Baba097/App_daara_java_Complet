package sn.l2gl.group.daara.model.dao;

import org.hibernate.Session;
import org.hibernate.Transaction;
import sn.l2gl.group.daara.exception.ObjectDejaExistantException;
import sn.l2gl.group.daara.exception.TalibeIntrouvableException;
import sn.l2gl.group.daara.exception.SaisieInvalideException;
import sn.l2gl.group.daara.model.models.Talibe;
import sn.l2gl.group.daara.util.HibernateUtil;

import java.util.List;
import java.util.Optional;

public class TalibeDao implements Dao<Talibe, String> {
    /** Ouvre une nouvelle session Hibernate à partir de la SessionFactory. */
   private Session ouvrir() {
        return HibernateUtil.getSessionFactory().openSession();
    }

    private void valider(Talibe talibe) {
        if (talibe == null) {
            throw new SaisieInvalideException("Le talibé ne peut pas être nulle.");
        }

        if (talibe.getNom().isBlank() || talibe.getPrenom().isBlank()) {
            throw new SaisieInvalideException("Le nom et le prénom du talibé est obligatoire.");
        }

        if (talibe.getNomTuteur().isBlank() || talibe.getTelephoneTuteur().isBlank()) {
            throw new SaisieInvalideException("Le nom et le téléphone du tuteur du talibé est obligatoire.");
        }

        if (talibe.getClasse() == null) {
            throw new SaisieInvalideException("Le talibé doit avoir une classe.");
        }
    }

    @Override
    public void inserer(Talibe entity) {
        try (Session session = ouvrir()) {
            valider(entity);
            if (trouver(entity.getMatricule()).isPresent())
                throw new ObjectDejaExistantException("Ce matricule existe déja");

            Transaction tx = session.beginTransaction(); // démarre la transaction
            session.persist(entity); // enregistre la nouvelle entité dans le contexte de persistance
            tx.commit(); // valide la transaction (écriture effective en base)
        }
    }

    @Override
    public Optional<Talibe> trouver(String matricule) {
        try (Session session = ouvrir()) {
            Talibe talibe = session.find(Talibe.class, matricule);
            return Optional.ofNullable(talibe);
        }
    }

    @Override
    public List<Talibe> listerTous() {
        try (Session session = ouvrir()) {

            return session.createQuery(
                            "select distinct t from Talibe t " +
                                    "left join fetch t.classe " +
                                    "order by t.matricule",
                            Talibe.class)
                    .list(); // exécute la requête et renvoie la liste des talibes
        }
    }

    @Override
    public Optional<Talibe> modifier(Talibe entity) {
        try (Session session = ouvrir()) {
            valider(entity);
            Optional<Talibe> talibe = trouver(entity.getMatricule());
            if(talibe.isEmpty())
                throw new TalibeIntrouvableException(entity.getMatricule());

            entity.setProgressions(talibe.get().getProgressions());
            Transaction tx = session.beginTransaction(); // démarre la transaction
            session.merge(entity); // fusionne l'entité détachée et renvoie l'instance gérée
            tx.commit(); // valide la mise à jour en base
            return Optional.of(entity);
        }
    }

    @Override
    public boolean supprimer(String matricule) {
        try (Session session = ouvrir()) {
            Talibe talibe = session.find(Talibe.class, matricule); // récupère l'entité à supprimer
            if (talibe == null)
                throw new TalibeIntrouvableException(matricule); // rien à supprimer : le talibe n'existe pas

            Transaction tx = session.beginTransaction(); // démarre la transaction
            session.remove(talibe); // marque l'entité pour suppression
            tx.commit(); // valide la suppression en base
            return true;
        }
    }


    public List<Talibe> rechercherParMatricule(String matricule) {
        try (Session session = ouvrir()) {
            List<Talibe> talibes = session.createQuery(
                            "from Talibe c where lower(c.matricule) like lower(:matricule) order by c.matricule",
                            Talibe.class
                    )
                    .setParameter("matricule", "%" + matricule + "%") // encadre le terme de % pour une recherche "contient"
                    .list();
            if(talibes.isEmpty())
                throw new TalibeIntrouvableException("Le talibe (Matricule : "+matricule+") n'as pas été trouvé");
            return talibes;
        }
    }

    public List<Talibe> rechercherParNom(String nom) {
        try (Session session = ouvrir()) {
            List<Talibe> talibes =  session.createQuery(
                            "from Talibe m where lower(m.nom) like lower(:nom) order by m.nom",
                            Talibe.class
                    )
                    .setParameter("nom", "%" + nom + "%") // encadre le terme de % pour une recherche "contient"
                    .list();
            if(talibes == null || talibes.isEmpty())
                throw new TalibeIntrouvableException("Aucun talibé n'as pas été trouvé");
            return talibes;
        }
    }
}
