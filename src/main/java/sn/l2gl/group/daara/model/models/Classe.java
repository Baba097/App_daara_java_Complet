package sn.l2gl.group.daara.model.models;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "classes")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor

public class Classe {

    @Id
    @Column(length = 50, unique = true, nullable = false)
    private String code;

    @Column(length = 80)
    private String libelle;

    @Enumerated(EnumType.STRING)
    private Niveau niveau;

    @ManyToOne(optional = false)   // une classe a obligatoirement 1 maître
    @JoinColumn(name = "maitre_matricule")
    private Maitre maitre;

    @OneToMany(mappedBy = "classe")
    private List<Talibe> talibes = new ArrayList<>();

    @Override
    public String toString(){
        return libelle+" ( Code : "+code+")";
    }
}
