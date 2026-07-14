package sn.l2gl.group.daara.model.models;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "maitres")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor

public class Maitre {
    @Id
    @Column(length = 200, unique = true, nullable = false)
    private String matricule;     // clé saisie, ex: "M001"

    @Column(length = 200)
    private String nomComplet;

    @Column(length = 15)
    private String telephone;

    @OneToMany(mappedBy = "maitre")
    private List<Classe> classes = new ArrayList<>();

    @Override
    public String toString(){
        return nomComplet+"( Matricule : "+matricule+")";
    }
}