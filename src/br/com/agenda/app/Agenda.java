package br.com.agenda.app;

import java.io.File;
import java.sql.SQLException;
import java.util.List;
import java.util.NoSuchElementException;

import com.itextpdf.text.DocumentException;

import br.com.agenda.dao.ContatoDAO;
import br.com.agenda.model.Contato;
import br.com.agenda.relatorio.RelatorioPdf;
import br.com.agenda.util.Console;

/** Tela de console da agenda */
public class Agenda {

    private final Console console = new Console();
    private final ContatoDAO dao = new ContatoDAO();
    private final RelatorioPdf relatorio = new RelatorioPdf();

    public static void main(String[] args) {
        new Agenda().executar();
    }

    private void executar() {
        try {
            int opcao;
            do {
                mostrarMenu();
                opcao = console.lerInteiro("Opção: ");
                try {
                    tratarOpcao(opcao);
                } catch (SQLException e) {
                    System.out.println("\nErro no banco de dados: " + e.getMessage());
                } catch (DocumentException | java.io.IOException e) {
                    System.out.println("\nErro ao gerar o PDF: " + e.getMessage());
                } catch (NoSuchElementException e) {
                    throw e; 
                } catch (RuntimeException e) {
                    System.out.println("\nErro inesperado: " + e.getMessage());
                }
            } while (opcao != 0);
        } catch (NoSuchElementException e) {
            
        } finally {
            console.fechar();
        }
        System.out.println("Programa encerrado.");
    }

    private void mostrarMenu() {
        System.out.println("\n====================================");
        System.out.println("          AGENDA DE CONTATOS");
        System.out.println("====================================");
        System.out.println("1. Cadastrar contato");
        System.out.println("2. Consultar contato");
        System.out.println("3. Listar todos os contatos");
        System.out.println("4. Editar contato");
        System.out.println("5. Apagar contato");
        System.out.println("6. Relatório de contatos em PDF");
        System.out.println("0. Sair");
        System.out.println("====================================");
    }

    private void tratarOpcao(int opcao) throws SQLException, DocumentException, java.io.IOException {
        switch (opcao) {
            case 1 -> cadastrar();
            case 2 -> consultar();
            case 3 -> listarTodos();
            case 4 -> editar();
            case 5 -> apagar();
            case 6 -> gerarPdf();
            case 0 -> { }
            default -> System.out.println("\nOpção inválida! Escolha um número do menu.");
        }
    }

    // ---------------------------------------------------------------- opções

    private void cadastrar() throws SQLException {
        System.out.println("\n--- Cadastrar contato ---");
        String nome = console.lerNome("Nome", null);
        String email = console.lerEmail("Email", null);
        String tel1 = console.lerTelefone("Telefone 1", null);
        String tel2 = console.lerTelefone("Telefone 2", null);

        Contato contato = new Contato(nome, email, tel1, tel2);
        dao.inserir(contato);
        System.out.println("Contato cadastrado com sucesso! (id " + contato.getId() + ")");
    }

    private void consultar() throws SQLException {
        System.out.println("\n--- Consultar contato ---");
        String termo = console.lerTexto("Digite nome, email ou telefone para busca: ");
        List<Contato> encontrados = dao.buscar(termo);

        if (encontrados.isEmpty()) {
            System.out.println("Nenhum contato encontrado.");
        } else {
            mostrarLista(encontrados);
        }
    }

    private void listarTodos() throws SQLException {
        System.out.println("\n--- Todos os contatos ---");
        List<Contato> todos = dao.listarTodos();

        if (todos.isEmpty()) {
            System.out.println("A agenda está vazia.");
        } else {
            mostrarLista(todos);
        }
    }

    private void editar() throws SQLException {
        System.out.println("\n--- Editar contato ---");
        Contato contato = escolherContato("editar");
        if (contato == null) {
            return;
        }

        System.out.println("\nDeixe em branco (ENTER) para manter o valor atual.");
        contato.setNome(console.lerNome("Novo nome", contato.getNome()));
        contato.setEmail(console.lerEmail("Novo email", contato.getEmail()));
        contato.setTelefone1(console.lerTelefone("Novo telefone 1", contato.getTelefone1()));
        contato.setTelefone2(console.lerTelefone("Novo telefone 2", contato.getTelefone2()));

        if (dao.atualizar(contato)) {
            System.out.println("Contato atualizado com sucesso!");
        } else {
            System.out.println("Não foi possível atualizar: o contato não existe mais.");
        }
    }

    private void apagar() throws SQLException {
        System.out.println("\n--- Apagar contato ---");
        Contato contato = escolherContato("apagar");
        if (contato == null) {
            return;
        }

        if (!console.confirmar("Apagar \"" + contato.getNome() + "\"?")) {
            System.out.println("Operação cancelada.");
            return;
        }
        if (dao.excluir(contato.getId())) {
            System.out.println("Contato excluído com sucesso!");
        } else {
            System.out.println("Não foi possível excluir: o contato não existe mais.");
        }
    }

    private void gerarPdf() throws SQLException, DocumentException, java.io.IOException {
        System.out.println("\n--- Relatório em PDF ---");
        List<Contato> todos = dao.listarTodos();

        if (todos.isEmpty()) {
            System.out.println("A agenda está vazia; não há o que gerar.");
            return;
        }
        File arquivo = relatorio.gerar(todos);
        System.out.println("PDF gerado em: " + arquivo.getAbsolutePath());
    }

    // --------------------------------------------------------------- apoio

    /**
     * Busca por um termo, mostra os resultados com id e pede para o usuário
     * escolher um deles. Devolve null se nada foi encontrado ou se cancelou (id 0).
     */
    private Contato escolherContato(String acao) throws SQLException {
        String termo = console.lerTexto("Digite nome, email ou telefone do contato a " + acao + ": ");
        List<Contato> encontrados = dao.buscar(termo);

        if (encontrados.isEmpty()) {
            System.out.println("Nenhum contato encontrado.");
            return null;
        }
        mostrarLista(encontrados);

        while (true) {
            int id = console.lerInteiro("\nDigite o id do contato a " + acao + " (0 para cancelar): ");
            if (id == 0) {
                System.out.println("Operação cancelada.");
                return null;
            }
            for (Contato c : encontrados) {
                if (c.getId() == id) {
                    return c;
                }
            }
            System.out.println("Esse id não está na lista acima.");
        }
    }

    private void mostrarLista(List<Contato> contatos) {
        System.out.println();
        for (Contato c : contatos) {
            System.out.println("ID: " + c.getId());
            System.out.println("  Nome:       " + c.getNome());
            System.out.println("  Email:      " + vazioComoTraco(c.getEmail()));
            System.out.println("  Telefone 1: " + vazioComoTraco(c.getTelefone1()));
            System.out.println("  Telefone 2: " + vazioComoTraco(c.getTelefone2()));
            System.out.println("------------------------------------");
        }
        System.out.println(contatos.size() + " contato(s).");
    }

    private String vazioComoTraco(String texto) {
        return (texto == null || texto.isBlank()) ? "-" : texto;
    }
}
