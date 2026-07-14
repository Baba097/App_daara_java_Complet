package sn.l2gl.group.daara.exception;

public class ClasseIntrouvableException extends RuntimeException {

    public ClasseIntrouvableException(String code) {
        super("La classe (code : "+code+") n'as pas été trouvé");
    }
}
