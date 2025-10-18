import java.io.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class GerenciadorEventosConsole {

    enum TipoEvento {
        FESTA, SHOW, ESPORTE, CULTURAL, OUTRO
    }

    static class EventoInfo implements Serializable {
        private static final long serialVersionUID = 1L;

        private String titulo;
        private String local;
        private TipoEvento tipo;
        private LocalDateTime horario;
        private String detalhes;
        private List<String> participantes = new ArrayList<>();

        public EventoInfo(String titulo, String local, TipoEvento tipo, LocalDateTime horario, String detalhes) {
            this.titulo = titulo;
            this.local = local;
            this.tipo = tipo;
            this.horario = horario;
            this.detalhes = detalhes;
        }

        public void adicionarParticipante(String nomeUsuario) {
            if (!participantes.contains(nomeUsuario)) participantes.add(nomeUsuario);
        }

        public void removerParticipante(String nomeUsuario) {
            participantes.remove(nomeUsuario);
        }

        public boolean ocorrendoAgora() {
            LocalDateTime agora = LocalDateTime.now();
            return !agora.isBefore(horario) && agora.isBefore(horario.plusHours(2));
        }

        public boolean jaPassou() {
            return LocalDateTime.now().isAfter(horario.plusHours(2));
        }

        public List<String> getParticipantes() { return participantes; }
        public LocalDateTime getHorario() { return horario; }

        @Override
        public String toString() {
            DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
            return String.format("%s | %s | %s | %s | %s | participantes: %d",
                    titulo,
                    tipo.name(),
                    horario.format(fmt),
                    local,
                    detalhes,
                    Integer.valueOf(participantes.size())
            );
        }
    }

    static class UsuarioInfo {
        private String nome;
        private String email;
        private String cidade;

        public UsuarioInfo(String nome, String email, String cidade) {
            this.nome = nome;
            this.email = email;
            this.cidade = cidade;
        }

        public String getNome() { return nome; }
        public String getCidade() { return cidade; }
    }

    private static final String ARQUIVO = "meus_eventos.data";
    private static List<EventoInfo> listaEventos = new ArrayList<>();
    private static UsuarioInfo usuarioAtual;
    private static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        carregarEventos();
        System.out.println("=== Bem-vindo ao Gerenciador de Eventos ===");
        registrarUsuario();
        menu();
        salvarEventos();
    }

    private static void registrarUsuario() {
        System.out.print("Seu nome: ");
        String nome = scanner.nextLine();
        System.out.print("Seu email: ");
        String email = scanner.nextLine();
        System.out.print("Sua cidade: ");
        String cidade = scanner.nextLine();

        usuarioAtual = new UsuarioInfo(nome, email, cidade);
        System.out.println("Cadastro de usuário realizado com sucesso!\n");
    }

    private static void menu() {
        int opcao;
        do {
            System.out.println("\n=== MENU ===");
            System.out.println("1. Adicionar evento");
            System.out.println("2. Ver eventos");
            System.out.println("3. Confirmar presença");
            System.out.println("4. Meus eventos");
            System.out.println("5. Cancelar presença");
            System.out.println("0. Sair");
            System.out.print("Escolha: ");
            opcao = Integer.parseInt(scanner.nextLine());

            switch (opcao) {
                case 1 -> adicionarEvento();
                case 2 -> listarEventos();
                case 3 -> confirmarPresenca();
                case 4 -> listarMeusEventos();
                case 5 -> cancelarPresenca();
                case 0 -> System.out.println("Saindo...");
                default -> System.out.println("Opção inválida!");
            }
        } while (opcao != 0);
    }

    private static void adicionarEvento() {
        System.out.println("\n=== Adicionar Evento ===");
        System.out.print("Título: ");
        String titulo = scanner.nextLine();
        System.out.print("Local: ");
        String local = scanner.nextLine();

        System.out.println("Tipos de evento: ");
        for (TipoEvento t : TipoEvento.values()) System.out.println("- " + t);
        System.out.print("Escolha o tipo: ");
        TipoEvento tipo = TipoEvento.valueOf(scanner.nextLine().toUpperCase());

        System.out.print("Data e hora (dd/MM/yyyy HH:mm) ou apenas dd/MM/yyyy: ");
        String dataStr = scanner.nextLine();
        LocalDateTime horario;
        if (dataStr.length() == 10) {
            LocalDate date = LocalDate.parse(dataStr, DateTimeFormatter.ofPattern("dd/MM/yyyy"));
            horario = date.atTime(20, 0);
        } else {
            horario = LocalDateTime.parse(dataStr, DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
        }

        System.out.print("Descrição: ");
        String detalhes = scanner.nextLine();

        listaEventos.add(new EventoInfo(titulo, local, tipo, horario, detalhes));
        System.out.println("Evento adicionado com sucesso!");
    }

    private static void listarEventos() {
        System.out.println("\n=== Eventos Disponíveis ===");
        if (listaEventos.isEmpty()) {
            System.out.println("Nenhum evento cadastrado.");
            return;
        }

        listaEventos.sort(Comparator.comparing(EventoInfo::getHorario));
        for (int i = 0; i < listaEventos.size(); i++) {
            EventoInfo e = listaEventos.get(i);
            String status = e.ocorrendoAgora() ? "⏳ (ocorrendo agora)" :
                    e.jaPassou() ? "✅ (já ocorreu)" : "";
            System.out.println("[" + i + "] " + e + " " + status);
        }
    }

    private static void confirmarPresenca() {
        listarEventos();
        System.out.print("\nEscolha o evento para confirmar presença: ");
        int idx = Integer.parseInt(scanner.nextLine());
        if (idx >= 0 && idx < listaEventos.size()) {
            listaEventos.get(idx).adicionarParticipante(usuarioAtual.getNome());
            System.out.println("Presença confirmada!");
        } else {
            System.out.println("Evento inválido!");
        }
    }

    private static void listarMeusEventos() {
        System.out.println("\n=== Meus Eventos ===");
        for (EventoInfo e : listaEventos) {
            if (e.getParticipantes().contains(usuarioAtual.getNome())) System.out.println(e);
        }
    }

    private static void cancelarPresenca() {
        List<EventoInfo> meus = new ArrayList<>();
        for (EventoInfo e : listaEventos) {
            if (e.getParticipantes().contains(usuarioAtual.getNome())) meus.add(e);
        }

        if (meus.isEmpty()) {
            System.out.println("Você não está participando de nenhum evento.");
            return;
        }

        for (int i = 0; i < meus.size(); i++) System.out.println("[" + i + "] " + meus.get(i));
        System.out.print("Escolha o evento para cancelar presença: ");
        int idx = Integer.parseInt(scanner.nextLine());
        if (idx >= 0 && idx < meus.size()) {
            meus.get(idx).removerParticipante(usuarioAtual.getNome());
            System.out.println("Presença cancelada!");
        } else {
            System.out.println("Número inválido!");
        }
    }

    private static void salvarEventos() {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(ARQUIVO))) {
            out.writeObject(listaEventos);
        } catch (IOException e) {
            System.err.println("Erro ao salvar eventos: " + e.getMessage());
        }
    }

    private static void carregarEventos() {
        File f = new File(ARQUIVO);
        if (!f.exists()) return;
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(f))) {
            listaEventos = (List<EventoInfo>) in.readObject();
        } catch (Exception e) {
            System.err.println("Erro ao carregar eventos: " + e.getMessage());
        }
    }
}