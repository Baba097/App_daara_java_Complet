package sn.l2gl.group.daara.model.dao;

import org.hibernate.Session;
import org.hibernate.Transaction;
import sn.l2gl.group.daara.exception.MaitreIntrouvableException;
import sn.l2gl.group.daara.exception.ObjectDejaExistantException;
import sn.l2gl.group.daara.exception.SaisieInvalideException;
import sn.l2gl.group.daara.exception.SuppressionImpossibleException;
import sn.l2gl.group.daara.model.models.Maitre;
import sn.l2gl.group.daara.util.HibernateUtil;

import java.util.List;
import java.util.Optional;

public class MaitreDao implements Dao<Maitre, String>{
    /** Ouvre une nouvelle session Hibernate à partir de la SessionFactory. */
    private Session ouvrir() {
        return HibernateUtil.getSessionFactory().openSession();
    }

    private void valider(Maitre maitre) {
        if (maitre == null) {
            throw new SaisieInvalideException("Le maitre ne peut pas être nulle.");
        }

        if(maitre.getMatricule().isBlank()){
            throw new SaisieInvalideException("Le Matricule est obligatoire.");
        }


        if (maitre.getNomComplet().isBlank()) {
            throw new SaisieInvalideException("Le nom du maitre est obligatoire.");
        }

        if (maitre.getTelephone().isBlank()) {
            throw new SaisieInvalideException("Le numéro de téléphone est obligatoire.");
        }
    }

    @Override
    public void inserer(Maitre entity) {
        try (Session session = ouvrir()) {
            valider(entity);
            if(trouver(entity.getMatricule()).isPresent())
                throw new ObjectDejaExistantException("Ce matricule existe déjà.");

            Transaction tx = session.beginTransaction(); // démarre la transaction
            session.persist(entity); // enregistre la nouvelle entité dans le contexte de persistance
            tx.commit(); // valide la transaction (écriture effective en base)
        }
    }

    @Override
    public Optional<Maitre> trouver(String matricule) {
        try (Session session = ouvrir()) {
            Maitre maitre = session.find(Maitre.class, matricule);
            return Optional.ofNullable(maitre);
        }
    }

    @Override
    public List<Maitre> listerTous() {
        try (Session session = ouvrir()) {
            return session.createQuery(
                            "SELECT DISTINCT m FROM Maitre m " +
                                      "ORDER BY m.matricule", Maitre.class)
                    .list(); // exécute la requête et renvoie la liste des maitres
        }
    }

    @Override
    public Optional<Maitre> modifier(Maitre entity) {
        try (Session session = ouvrir()) {
            valider(entity);
            Optional<Maitre> maitre = trouver(entity.getMatricule());
            if(maitre.isEmpty())
                throw new MaitreIntrouvableException(entity.getMatricule());

            entity.setClasses(maitre.get().getClasses());
            Transaction tx = session.beginTransaction(); // démarre la transaction
            session.merge(entity); // fusionne l'entité détachée et renvoie l'instance gérée
            tx.commit(); // valide la mise à jour en base
            return Optional.of(entity);
        }
    }

    @Override
    public boolean supprimer(String matricule) {
        try (Session session = ouvrir()) {
            Maitre maitre = session.find(Maitre.class, matricule); // récupère l'entité à supprimer
            if (maitre == null)
                throw new MaitreIntrouvableException("Ce maitre n'existe pas"); // rien à supprimer : le maitre n'existe pas

            if (!maitre.getClasses().isEmpty())
                throw new SuppressionImpossibleException("Impossible de supprimer ce maître car il encadre une ou plusieurs classes.");

            Transaction tx = session.beginTransaction(); // démarre la transaction
            session.remove(maitre); // marque l'entité pour suppression
            tx.commit(); // valide la suppression en base
            return true;
        }
    }

    public List<Maitre> rechercherParMatricule(String matricule) {
        try (Session session = ouvrir()) {
            List<Maitre> maitres = session.createQuery(
                            "from Maitre c where lower(c.matricule) like lower(:matricule) order by c.matricule",
                            Maitre.class
                    )
                    .setParameter("matricule", "%" + matricule + "%") // encadre le terme de % pour une recherche "contient"
                    .list();
            if(maitres == null || maitres.isEmpty())
                throw new MaitreIntrouvableException("Le maitre (Matricule : "+matricule+") n'as pas été trouvé");
            return maitres;
        }
    }

    public List<Maitre> rechercherParNom(String nomComplet) {
        try (Session session = ouvrir()) {
            List<Maitre> maitres =  session.createQuery(
                            "from Maitre m where lower(m.nomComplet) like lower(:nomComplet) order by m.nomComplet",
                            Maitre.class
                    )
                    .setParameter("nomComplet", "%" + nomComplet + "%") // encadre le terme de % pour une recherche "contient"
                    .list();
            if(maitres == null || maitres.isEmpty())
                throw new MaitreIntrouvableException("Aucun maitre n'as pas été trouvé");
            return maitres;
        }
    }
}
