package sn.l2gl.group.daara.model.dao;

import org.hibernate.Session;
import org.hibernate.Transaction;
import sn.l2gl.group.daara.exception.ObjectDejaExistantException;
import sn.l2gl.group.daara.exception.SaisieInvalideException;
import sn.l2gl.group.daara.exception.ProgressionIntrouvableException;
import sn.l2gl.group.daara.model.models.Progression;
import sn.l2gl.group.daara.util.HibernateUtil;
import java.util.List;
import java.util.Optional;

public class ProgressionDao implements Dao<Progression, Long> {

    private Session ouvrir() {
        return HibernateUtil.getSessionFactory().openSession();
    }

    private void valider(Progression progression) {
        if (progression == null) {
            throw new SaisieInvalideException("La progression ne peut pas être nulle.");
        }

        if (progression.getTalibe() == null) {
            throw new SaisieInvalideException("Le talibé est obligatoire.");
        }

        if (progression.getSourate().isBlank()) {
            throw new SaisieInvalideException("La sourate est obligatoire.");
        }
        

        if (progression.getNombreVersets() < 0) {
            throw new SaisieInvalideException("Le nombre de versets doit être supérieur ou égal à 0.");
        }

        if (progression.getDateEvaluation() == null) {
            throw new SaisieInvalideException("La date d'enregistrement est obligatoire.");
        }
    }

    @Override
    public void inserer(Progression entity) {
        try (Session session = ouvrir()) {
            valider(entity);
            Transaction tx = session.beginTransaction(); // démarre la transaction
            session.persist(entity); // enregistre la nouvelle entité dans le contexte de persistance
            tx.commit(); // valide la transaction (écriture effective en base)
        }
    }

    @Override
    public Optional<Progression> trouver(Long id) {
        try (Session session = ouvrir()) {
            Progression progression = session.find(Progression.class, id);
            return Optional.ofNullable(progression);
        }
    }

    @Override
    public List<Progression> listerTous() {
        try (Session session = ouvrir()) {

            return session.createQuery(
                            "select distinct p from Progression p " +
                                    "left join fetch p.talibe " +
                                    "order by p.id",
                            Progression.class)
                    .list(); // exécute la requête et renvoie la liste des Progressions
        }
    }

    @Override
    public Optional<Progression> modifier(Progression entity) {
        try (Session session = ouvrir()) {
            valider(entity);
            if(trouver(entity.getId()).isEmpty())
                throw new ProgressionIntrouvableException("La progression (Id : "+entity.getId()+") n'as pas été trouvé pour cet étudiant");

            Transaction tx = session.beginTransaction(); // démarre la transaction
            Progression progression = session.merge(entity); // fusionne l'entité détachée et renvoie l'instance gérée
            tx.commit(); // valide la mise à jour en base
            return Optional.of(progression);
        }
    }

    @Override
    public boolean supprimer(Long id) {
        try (Session session = ouvrir()) {
            Progression progression = session.find(Progression.class, id); // récupère l'entité à supprimer
            if (progression == null)
                throw new ProgressionIntrouvableException("La progression (Id : "+id+") n'as pas été trouvé pour cet étudiant"); // rien à supprimer : la progression n'existe pas

            Transaction tx = session.beginTransaction(); // démarre la transaction
            session.remove(progression); // marque l'entité pour suppression
            tx.commit(); // valide la suppression en base
            return true;
        }
    }

    public List<Progression> rechercherParId(Long id) {
        try (Session session = ouvrir()) {
            List<Progression> progressions = session.createQuery(
                            "from Progression p where p.id = :id order by p.id",
                            Progression.class
                    )
                    .setParameter("id", id ) // encadre le terme de % pour une recherche "contient"
                    .list();
            if(progressions.isEmpty())
                throw new ProgressionIntrouvableException("La progression (Id : "+id+") n'as pas été trouvé");
            return progressions;
        }
    }

    public List<Progression> rechercherParMatriculeTalibe(String matricule) {
        try (Session session = ouvrir()) {
            List<Progression> progressions = session.createQuery(
                            "from Progression p where lower(p.talibe.matricule) like lower(:matricule) order by p.id",
                            Progression.class
                    )
                    .setParameter("matricule", "%" + matricule + "%") // encadre le terme de % pour une recherche "contient"
                    .list();
            if(progressions.isEmpty())
                throw new ProgressionIntrouvableException("Ce talibé n'as peut être pas de progression");
            return progressions;
        }
    }

}