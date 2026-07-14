package sn.l2gl.group.daara.model.models;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "talibes")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor

public class Talibe {

    @Id
    @Column(length = 200, unique = true, nullable = false)
    private String matricule;      // clé saisie, ex : "T0001"

    private String prenom;
    private String nom;
    private LocalDate dateNaissance;
    private String nomTuteur;
    private String telephoneTuteur;

    @ManyToOne(optional = false)   // un talibé appartient obligatoirement à 1 classe
    @JoinColumn(name = "classe_code")
    private Classe classe;

    @OneToMany(
            mappedBy = "talibe",
            cascade = CascadeType.REMOVE,
            orphanRemoval = true
    )
    private List<Progression> progressions;

    @Override
    public String toString(){
        return prenom+" "+nom+" ( Matricule : "+matricule+")";
    }
}