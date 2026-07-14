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
@Table(name = "progressions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor

public class Progression {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;               // clé auto-générée

    @ManyToOne(optional = false)   // une progression concerne obligatoirement 1 talibé
    @JoinColumn(name = "talibe_matricule")
    private Talibe talibe;

    private String sourate;
    private int nombreVersets;     // doit être ≥ 0
    private LocalDate dateEvaluation;

    @Enumerated(EnumType.STRING)
    private Appreciation appreciation;
}