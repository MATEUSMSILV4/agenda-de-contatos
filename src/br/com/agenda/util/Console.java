package br.com.agenda.util;

import java.util.Scanner;

/** Leitura segura do teclado: repete a pergunta até a resposta ser válida. */
public class Console {

    /** Digitar isto num campo opcional apaga o valor atual. */
    private static final String LIMPAR = "-";

    private final Scanner scanner = new Scanner(System.in);

    public String lerTexto(String mensagem) {
        System.out.print(mensagem);
        return scanner.nextLine().trim();
    }

    public int lerInteiro(String mensagem) {
        while (true) {
            String texto = lerTexto(mensagem);
            try {
                return Integer.parseInt(texto);
            } catch (NumberFormatException e) {
                System.out.println("Digite apenas números.");
            }
        }
    }

    public boolean confirmar(String mensagem) {
        while (true) {
            String resposta = lerTexto(mensagem + " (s/n): ").toLowerCase();
            if (resposta.equals("s")) {
                return true;
            }
            if (resposta.equals("n")) {
                return false;
            }
            System.out.println("Responda com s ou n.");
        }
    }

    /**
     * Lê o nome (obrigatório).
     * 
     * Se "atual" não for null (edição), ENTER vazio mantém o valor atual.
     */
    public String lerNome(String mensagem, String atual) {
        while (true) {
            String texto = lerTexto(mensagem + sufixo(atual, false));
            if (texto.isEmpty() && atual != null) {
                return atual;
            }
            if (!texto.isEmpty() && texto.length() <= 100) {
                return texto;
            }
            System.out.println("O nome é obrigatório (máximo 100 caracteres).");
        }
    }

    /** Lê o email (opcional). Na edição: ENTER mantém, "-" apaga. */
    
    public String lerEmail(String mensagem, String atual) {
        while (true) {
            String texto = lerTexto(mensagem + sufixo(atual, true));
            if (texto.isEmpty()) {
                return atual;
            }
            if (texto.equals(LIMPAR) && atual != null) {
                return null;
            }
            if (texto.length() <= 100 && Validador.emailValido(texto)) {
                return texto;
            }
            System.out.println("Email inválido. Exemplo: nome@dominio.com");
        }
    }

    /** Lê um telefone (opcional). Na edição: ENTER mantém, "-" apaga. */
    
    public String lerTelefone(String mensagem, String atual) {
        while (true) {
            String texto = lerTexto(mensagem + sufixo(atual, true));
            if (texto.isEmpty()) {
                return atual;
            }
            if (texto.equals(LIMPAR) && atual != null) {
                return null;
            }
            if (Validador.telefoneValido(texto)) {
                return texto;
            }
            System.out.println("Telefone inválido. Use de 8 a 20 caracteres: números, espaço, ( ) + -");
        }
    }

    private String sufixo(String atual, boolean opcional) {
        if (atual == null) {
            return opcional ? " (opcional, ENTER para pular): " : ": ";
        }
        String dica = opcional ? "ENTER mantém, - apaga" : "ENTER mantém";
        return " [" + atual + "] (" + dica + "): ";
    }

    public void fechar() {
        scanner.close();
    }
}
