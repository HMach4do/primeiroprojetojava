import java.util.*;

public class Palpitao {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        Random sorteio = new Random();

        // Inicialização dos jogadores
        System.out.print("Informe o nome do Jogador 1: ");
        Jogador jogador1 = new Jogador(scanner.nextLine());
        System.out.print("Informe o nome do Jogador 2: ");
        Jogador jogador2 = new Jogador(scanner.nextLine());

        // Inicialização dos times
        int numeroDeTimes = 0;
        while (numeroDeTimes != 4 && numeroDeTimes != 8) {
            numeroDeTimes = lerNumero(scanner, "Escolha o número de times para compor o campeonato (4 ou 8): ", 4, 8);
        }

        List<Time> times = new ArrayList<>();
        for (int i = 1; i <= numeroDeTimes; i++) {
            System.out.print("Informe o nome do time " + i + ": ");
            times.add(new Time(scanner.nextLine()));
        }

        // Criação das partidas: todos contra todos
        List<Partida> partidas = new ArrayList<>();
        for (int i = 0; i < times.size(); i++) {
            for (int j = i + 1; j < times.size(); j++) {
                partidas.add(new Partida(times.get(i), times.get(j)));
            }
        }

        // Em cada partida: os dois palpitam, o jogo acontece e os pontos são somados
        for (Partida partida : partidas) {
            System.out.println();
            int[] aposta1 = lerPalpite(scanner, jogador1, partida);
            int[] aposta2 = lerPalpite(scanner, jogador2, partida);

            partida.jogar(sorteio.nextInt(5), sorteio.nextInt(5));
            System.out.println("Resultado: " + partida.time1.nome + " " + partida.golsTime1
                    + " X " + partida.golsTime2 + " " + partida.time2.nome);

            pontuar(jogador1, aposta1, partida);
            pontuar(jogador2, aposta2, partida);
        }

        // Exibição dos resultados
        System.out.println();
        System.out.println("Número de partidas: " + partidas.size());

        // Classificação por pontos e, no empate, por saldo de gols
        times.sort((t1, t2) -> t1.pontos != t2.pontos ? t2.pontos - t1.pontos : t2.saldoDeGols - t1.saldoDeGols);
        System.out.println("Classificação final dos times:");
        for (Time time : times) {
            System.out.println(time.nome + ": " + time.pontos + " pontos, Saldo de gols: " + time.saldoDeGols);
        }

        System.out.println("Times classificados para a Libertadores: " + times.get(0).nome + ", " + times.get(1).nome);
        System.out.println("Times classificados para a Sul-americana: " + times.get(2).nome + ", " + times.get(3).nome);
        if (times.size() > 4) {
            int ultimo = times.size() - 1;
            System.out.println("Times rebaixados: " + times.get(ultimo - 1).nome + ", " + times.get(ultimo).nome);
        }

        System.out.println("Pontuação final dos jogadores:");
        System.out.println(jogador1.nome + ": " + jogador1.pontuacao + " pontos");
        System.out.println(jogador2.nome + ": " + jogador2.pontuacao + " pontos");
        if (jogador1.pontuacao == jogador2.pontuacao) {
            System.out.println("Empate!");
        } else {
            System.out.println("Vencedor: " + (jogador1.pontuacao > jogador2.pontuacao ? jogador1.nome : jogador2.nome));
        }

        scanner.close();
    }

    // Pede o time vencedor e as fichas. Devolve os dois valores.
    static int[] lerPalpite(Scanner scanner, Jogador jogador, Partida partida) {
        System.out.println("Palpite de " + jogador.nome + " (" + jogador.fichas + " fichas):");
        System.out.println("1 - " + partida.time1.nome + " X 2 - " + partida.time2.nome);
        int palpite = lerNumero(scanner, "Informe o palpite do time vencedor (1 ou 2): ", 1, 2);
        int fichas = lerNumero(scanner, "Informe o número de fichas: ", 0, jogador.fichas);
        jogador.fichas -= fichas;
        return new int[]{palpite, fichas};
    }

    // Soma fichas x saldo de gols do time escolhido. Se ele perder, o jogador perde pontos.
    static void pontuar(Jogador jogador, int[] aposta, Partida partida) {
        int saldo = partida.golsTime1 - partida.golsTime2;
        jogador.pontuacao += aposta[1] * (aposta[0] == 1 ? saldo : -saldo);
    }

    // Repete a pergunta até receber um número dentro do limite.
    static int lerNumero(Scanner scanner, String pergunta, int minimo, int maximo) {
        while (true) {
            System.out.print(pergunta);
            try {
                int numero = Integer.parseInt(scanner.nextLine().trim());
                if (numero >= minimo && numero <= maximo) {
                    return numero;
                }
            } catch (NumberFormatException e) {
                // cai no aviso abaixo
            }
            System.out.println("Digite um número de " + minimo + " a " + maximo + ".");
        }
    }
}

class Time {
    String nome;
    int pontos;
    int saldoDeGols;

    public Time(String nome) {
        this.nome = nome;
        this.pontos = 0;
        this.saldoDeGols = 0;
    }
}

class Jogador {
    String nome;
    int fichas;
    int pontuacao;

    public Jogador(String nome) {
        this.nome = nome;
        this.fichas = 50;
        this.pontuacao = 0;
    }
}

class Partida {
    Time time1;
    Time time2;
    int golsTime1;
    int golsTime2;

    public Partida(Time time1, Time time2) {
        this.time1 = time1;
        this.time2 = time2;
    }

    public void jogar(int golsTime1, int golsTime2) {
        this.golsTime1 = golsTime1;
        this.golsTime2 = golsTime2;
        if (golsTime1 > golsTime2) {
            time1.pontos += 3;
        } else if (golsTime2 > golsTime1) {
            time2.pontos += 3;
        } else {
            time1.pontos += 1;
            time2.pontos += 1;
        }
        time1.saldoDeGols += (golsTime1 - golsTime2);
        time2.saldoDeGols += (golsTime2 - golsTime1);
    }
}
