package sn.l2gl.group.daara.model.models;

import lombok.Getter;
import lombok.ToString;

import java.util.Objects;

@ToString
public enum Appreciation {
    MAITRISE_FAIBLE("Maitrise Faible"),
    MAITRISE_MOYENNE("Maitrise Moyenne"),
    MAITRISE_COMPLETE("Maitrise Complète"),
    MAITRISE_EXCELLENTE("Maitrise Excellente");

    @Getter
    private final String appreciation;

    Appreciation(String appreciation) {
        this.appreciation = appreciation;
    }

    public static Appreciation getAPartirDeLaValeur(String nom) {
        for (Appreciation m : Appreciation.values()) {
            if (Objects.equals(m.getAppreciation(), nom)) {
                return m;
            }
        }
        throw new IllegalArgumentException("Aucune mention pour la valeur : " + nom);
    }
}