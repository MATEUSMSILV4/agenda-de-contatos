package br.com.agenda.util;

import java.util.regex.Pattern;

/** Regras simples de validação dos dados digitados. */

public final class Validador {

    private static final Pattern EMAIL = Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");
    private static final Pattern TELEFONE = Pattern.compile("^[0-9()+\\-\\s]{8,20}$");

    private Validador() {
    }

    public static boolean emailValido(String email) {
        return EMAIL.matcher(email).matches();
    }

    public static boolean telefoneValido(String telefone) {
        return TELEFONE.matcher(telefone).matches();
    }
}
