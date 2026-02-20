import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Scanner;

public class Main {
    
    private static List<Evento> listaEventos = new ArrayList<>();
    private static final String NOME_ARQUIVO = "events.data";

    public static void main(String[] args) {
        carregarDados(); 
        Scanner scanner = new Scanner(System.in);
        int opcao = 0;

        do {
            System.out.println("\n=== SISTEMA ZENYX DE GESTÃO DE EVENTOS ===");
            System.out.println("1. Cadastrar Novo Evento");
            System.out.println("2. Listar Eventos (Ordenados por Data)");
            System.out.println("3. Participar de um Evento");
            System.out.println("4. Sair e Salvar");
            System.out.print("Escolha uma opção: ");
            
            try {
                opcao = Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                opcao = 0;
            }

            switch (opcao) {
                case 1: cadastrarEvento(scanner); break;
                case 2: listarEventos(); break;
                case 3: participarEvento(scanner); break;
                case 4: 
                    salvarDados(); 
                    System.out.println("Dados salvos com sucesso. Encerrando...");
                    break;
                default: System.out.println("Opção inválida. Tente novamente.");
            }
        } while (opcao != 4);
    }

    private static void cadastrarEvento(Scanner scanner) {
        System.out.println("\n--- NOVO EVENTO ---");
        System.out.print("Nome do Evento: ");
        String nome = scanner.nextLine();
        
        System.out.print("Endereço: ");
        String endereco = scanner.nextLine();
        
        System.out.print("Categoria: ");
        String cat = scanner.nextLine();
        
        System.out.print("Data e Hora (dd/MM/yyyy HH:mm): ");
        String dataTexto = scanner.nextLine();
        
        System.out.print("Descrição: ");
        String desc = scanner.nextLine();

        try {
            DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
            LocalDateTime data = LocalDateTime.parse(dataTexto, fmt);
            
            listaEventos.add(new Evento(nome, endereco, cat, data, desc));
            System.out.println("✅ Evento cadastrado com sucesso!");
        } catch (Exception e) {
            System.out.println("❌ Erro na data! Use exatamente o formato: 30/12/2023 15:30");
        }
    }

    private static void listarEventos() {
        if (listaEventos.isEmpty()) {
            System.out.println("Nenhum evento cadastrado.");
            return;
        }
        Collections.sort(listaEventos);
        
        System.out.println("\n--- LISTA DE EVENTOS AGENDADOS ---");
        for (int i = 0; i < listaEventos.size(); i++) {
            System.out.println("[" + (i + 1) + "] " + listaEventos.get(i));
        }
    }

    private static void participarEvento(Scanner scanner) {
        listarEventos();
        if (listaEventos.isEmpty()) return;

        System.out.print("Digite o NÚMERO do evento que deseja participar: ");
        try {
            int index = Integer.parseInt(scanner.nextLine()) - 1;

            if (index >= 0 && index < listaEventos.size()) {
                System.out.println("\n--- INSCRIÇÃO DE PARTICIPANTE ---");
                
                System.out.print("Nome: ");
                String nome = scanner.nextLine();
                
                System.out.print("Email: ");
                String email = scanner.nextLine();
                
                System.out.print("Cidade: ");
                String cidade = scanner.nextLine();

                System.out.print("Bairro: ");
                String bairro = scanner.nextLine();

                System.out.print("Altura (ex: 1.75): ");
                double altura = 0.0;
                try {
                    altura = Double.parseDouble(scanner.nextLine());
                } catch (Exception e) {
                    System.out.println("Altura inválida, assumindo 0.0");
                }

                Usuario user = new Usuario(nome, email, cidade, bairro, altura);
                listaEventos.get(index).adicionarParticipante(user);
                System.out.println("✅ Inscrição confirmada no evento!");
            } else {
                System.out.println("Evento inválido.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Número inválido.");
        }
    }

    private static void salvarDados() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(NOME_ARQUIVO))) {
            oos.writeObject(listaEventos);
        } catch (IOException e) {
            System.out.println("Erro ao salvar: " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    private static void carregarDados() {
        File arquivo = new File(NOME_ARQUIVO);
        if (!arquivo.exists()) return;

        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(arquivo))) {
            listaEventos = (List<Evento>) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            listaEventos = new ArrayList<>();
        }
    }
}

class Usuario implements Serializable {
    private static final long serialVersionUID = 1L;
    private String nome;
    private String email;
    private String cidade;
    private String bairro;
    private double altura;

    public Usuario(String nome, String email, String cidade, String bairro, double altura) {
        this.nome = nome;
        this.email = email;
        this.cidade = cidade;
        this.bairro = bairro;
        this.altura = altura;
    }

    @Override
    public String toString() {
        return "Nome: " + nome + " | Cidade: " + cidade + " | Bairro: " + bairro;
    }
}

class Evento implements Serializable, Comparable<Evento> {
    private static final long serialVersionUID = 1L;
    private String nome;
    private String endereco;
    private String categoria;
    private LocalDateTime horario;
    private String descricao;
    private List<Usuario> participantes;

    public Evento(String nome, String endereco, String categoria, LocalDateTime horario, String descricao) {
        this.nome = nome;
        this.endereco = endereco;
        this.categoria = categoria;
        this.horario = horario;
        this.descricao = descricao;
        this.participantes = new ArrayList<>();
    }

    public void adicionarParticipante(Usuario u) {
        this.participantes.add(u);
    }

    public LocalDateTime getHorario() {
        return horario;
    }

    @Override
    public int compareTo(Evento outro) {
        return this.horario.compareTo(outro.getHorario());
    }

    @Override
    public String toString() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        return "Evento: " + nome + " | Data: " + horario.format(fmt) + 
               "\n   Local: " + endereco + " | Inscritos: " + participantes.size();
    }
}
