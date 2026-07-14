package sn.l2gl.group.daara.model.dao;

import org.hibernate.Session;
import org.hibernate.Transaction;
import sn.l2gl.group.daara.exception.*;
import sn.l2gl.group.daara.model.models.Classe;
import sn.l2gl.group.daara.util.HibernateUtil;
import java.util.List;
import java.util.Optional;


public class ClasseDao implements Dao<Classe, String> {

    /** Ouvre une nouvelle session Hibernate à partir de la SessionFactory. */
    private Session ouvrir() {
        return HibernateUtil.getSessionFactory().openSession();
    }

    private void valider(Classe classe) {
        if (classe == null) {
            throw new SaisieInvalideException("La classe ne peut pas être nulle.");
        }

        if (classe.getCode().isBlank()){
            throw new SaisieInvalideException("La classe doit avoir un code.");
        }

        if (classe.getLibelle().isBlank()) {
            throw new SaisieInvalideException("La classe doit avoir un libelle.");
        }

        if (classe.getMaitre() == null) {
            throw new SaisieInvalideException("La classe doit avoir un maitre.");
        }

        if (classe.getNiveau() == null) {
            throw new SaisieInvalideException("La classe doit avoir un niveau.");
        }
    }


    @Override
    public void inserer(Classe entity) {
        try (Session session = ouvrir()) {
            valider(entity);
            if(trouver(entity.getCode()).isPresent()){
                throw new ObjectDejaExistantException("Ce code existe déjà.");
            }
            Transaction tx = session.beginTransaction(); // démarre la transaction
            session.persist(entity); // enregistre la nouvelle entité dans le contexte de persistance
            tx.commit(); // valide la transaction (écriture effective en base)
        }
    }

    @Override
    public Optional<Classe> trouver(String code) {
        try (Session session = ouvrir()) {
            Classe classe = session.find(Classe.class, code);
            return Optional.ofNullable(classe);
        }
    }


    @Override
    public List<Classe> listerTous() {
        try (Session session = ouvrir()) {

            return session.createQuery(
                            "select distinct c from Classe c " +
                                    "left join fetch c.maitre " +
                                    "order by c.code",
                            Classe.class)
                    .list(); // exécute la requête et renvoie la liste des classes
        }
    }


    @Override
    public Optional<Classe> modifier(Classe entity) {
        try (Session session = ouvrir()) {
            valider(entity);
            Optional<Classe> classe = trouver(entity.getCode());
            if(classe.isEmpty())
                throw new ClasseIntrouvableException("Cette classe n'existe pas");

            entity.setTalibes(classe.get().getTalibes());
            Transaction tx = session.beginTransaction(); // démarre la transaction
            session.merge(entity); // fusionne l'entité détachée et renvoie l'instance gérée
            tx.commit(); // valide la mise à jour en base
            return Optional.of(entity);
        }
    }


    @Override
    public boolean supprimer(String code) {
        try (Session session = ouvrir()) {
            Classe classe = session.find(Classe.class, code); // récupère l'entité à supprimer
            if (classe == null)
                throw new ClasseIntrouvableException(code); // rien à supprimer : la classe n'existe pas

            if(!classe.getTalibes().isEmpty())
                throw new SuppressionImpossibleException("Cette classe contient encore des talibés.");

            Transaction tx = session.beginTransaction(); // démarre la transaction
            session.remove(classe); // marque l'entité pour suppression
            tx.commit(); // valide la suppression en base
            return true;
        }
    }

    public List<Classe> rechercherParCode(String code) {
        try (Session session = ouvrir()) {
            List<Classe> classes = session.createQuery(
                            "from Classe c where lower(c.code) like lower(:code) order by c.code",
                            Classe.class
                    )
                    .setParameter("code", "%" + code + "%") // encadre le terme de % pour une recherche "contient"
                    .list();
            if (classes == null)
                throw new ClasseIntrouvableException(code);
            return classes;
        }
    }

}
