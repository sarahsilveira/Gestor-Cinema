import java.io.BufferedReader;
import java.io.PrintWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Scanner;

public class GestaoCinema {

    static Scanner sc = new Scanner(System.in);
    static String[][] sexo;
    static int[][] idade;
    static double valorIngresso;
    static int fileiras;
    static int assentosPorFileira;

    public static void main(String[] args) {
        iniciarCinema();
        int opcao;

        do {
            mostrarMenu();
            opcao = sc.nextInt();
            sc.nextLine();

            switch (opcao) {
                case 1:
                    carregarDados();
                    break;
                case 2:
                    consultarAssento();
                    break;
                case 3:
                    fazerReserva();
                    break;
                case 4:
                    liberarReserva();
                    break;
                case 5:
                    mostrarMapa();
                    break;
                case 6:
                    relatorios();
                    break;
                case 7:
                    salvarDados();
                    break;
                case 8:
                    mostrarIntegrantes();
                    break;
                case 9:
                    System.out.println("Encerrando...");
                    break;
                default:
                    System.out.println("Opção inválida!");
            }

        } while (opcao != 9);
    }

    static void iniciarCinema() {
        // Usado o try-catch para proteger a entrada onde deveria ser letras dos números e vice versa
        // o do e o while para repetir até acertar
        
        
        do { 
        System.out.print("Digite o valor do ingresso: ");
        try{
            valorIngresso = Double.parseDouble(sc.nextLine());
            if (valorIngresso <= 0) {
                    System.out.println("O valor do ingresso deve ser positivo.");
                } 
            } catch (NumberFormatException e) {
                System.out.println("Valor inválido. Por favor, use o formato correto (ex: 20.50 ou 20).");
                valorIngresso = -1; 
            }
        } while (valorIngresso <= 0);

        //  Valida a quantidade de fileiras conforme as letras do alfabeto (1 até 26)
        //  Usado nextint pois é um número inteiro na situação
        do {
        System.out.print("Quantidade de fileiras: ");
        try{
        fileiras = sc.nextInt();
        if (fileiras <= 0 || fileiras > 26) {
                    System.out.println("Número de fileiras inválido. Deve ser entre 1 e 26.");
                }
        } catch (NumberFormatException e) {
                System.out.println("Entrada inválida. Por favor, digite um número entre 1 e 26.");
                fileiras = 0; // Força a repetição do loop se a entrada for inválida
            }
        } while (fileiras <= 0 || fileiras > 26);

        do{
        System.out.print("Assentos por fileira: ");
        try{
        assentosPorFileira = sc.nextInt();
        if (assentosPorFileira <= 0) {
                    System.out.println("Número de assentos inválido. Deve ser positivo.");
                }
        } catch (NumberFormatException e) {
                System.out.println("Entrada inválida. Por favor, digite um número.");
                assentosPorFileira = 0; // Força a repetição do loop se a entrada for inválida
            }
        } while (assentosPorFileira <= 0);

        sexo = new String[fileiras][assentosPorFileira];
        idade = new int[fileiras][assentosPorFileira];
    }

    static void mostrarMenu() {
        System.out.println("\n..:MENU CINEMA:..");
        System.out.println("1. Carregar dados");
        System.out.println("2. Consultar situação de um assento");
        System.out.println("3. Fazer reservas de assentos");
        System.out.println("4. Liberar reserva de assentos");
        System.out.println("5. Visualizar mapa do cinema");
        System.out.println("6. Relatórios");
        System.out.println("7. Salvar dados");
        System.out.println("8. Integrantes");
        System.out.println("9. Sair");
        System.out.print("Escolha: ");
    }

    static void carregarDados() {
        System.out.print("Nome do arquivo para carregar: ");
        String nomeArquivo = sc.nextLine();

        try {
            FileReader reader = new FileReader(nomeArquivo);
            BufferedReader buffer = new BufferedReader(reader);
            String linha = buffer.readLine(); // 

            while ((linha = buffer.readLine()) != null) {
                String[] partes = linha.split(",");
                String assento = partes[0];
                String s = partes[1];
                int i = Integer.parseInt(partes[2]);

                int linhaMatriz = letraParaIndice(assento.charAt(0));
                int coluna = Integer.parseInt(assento.substring(1)) - 1;

                sexo[linhaMatriz][coluna] = s;
                idade[linhaMatriz][coluna] = i;
            }

            System.out.println("Dados carregados com sucesso!");
        } catch (IOException e) {
            System.out.println("Erro ao carregar dados. Tente novamente.");
        }
    }
    

    static int letraParaIndice(char letra) {
        // Garante que só letras de A a J sejam aceitas
        if (letra >= 'A' && letra < ('A' + fileiras)) { //Adicionado fileiras para o limite superior
        return letra - 'A';
        }
        return -1; // inválido
    }
    
    static void consultarAssento() {
        System.out.print("Informe o assento (EX: A1): ");
        String assento = sc.nextLine().toUpperCase();
    
        if (assento.length() < 2) {
            System.out.println("Formato inválido.");
            return;
        }
    
        char letra = assento.charAt(0);
        int linha = letraParaIndice(letra);
    
        int coluna;
        try {
            coluna = Integer.parseInt(assento.substring(1)) - 1;
        } catch (NumberFormatException e) {
            System.out.println("Número de assento inválido.");
            return;
        }
    
        if (linha < 0 || linha >= sexo.length || coluna < 0 || coluna >= sexo[0].length) {
            System.out.println("Assento fora dos limites.");
            return;
        }
    
        if (sexo[linha][coluna] == null) {
            System.out.println("Assento liberado.");
        } else {
            double valor = calcularValor(idade[linha][coluna]);
            System.out.println("Reservado - Sexo: " + sexo[linha][coluna]
                             + ", Idade: " + idade[linha][coluna]
                             + ", Valor pago: R$ " + valor);
        }
    }
    
    static void fazerReserva() {
        // Não permite que novas reservas sobrescrevessem reservas existentes e mostra se estão livres
        System.out.print("Informe a fileira (letra A-" + (char)('A' + fileiras - 1) + "): ");
        String inputLinha = sc.nextLine().toUpperCase();
        char linhaLetra;

        if (inputLinha.length() == 1) {
            linhaLetra = inputLinha.charAt(0);
        } else {
            System.out.println("Entrada de fileira inválida. Por favor, digite apenas uma letra.");
            return;
        }

        int linha = letraParaIndice(linhaLetra);

        if (linha < 0) { //letraParaIndice retorna -1 se a letra for inválida ou fora do range de fileiras
            System.out.println("Fileira inválida. Deve ser de A até " + (char) ('A' + fileiras - 1) + ".");
            return;
        }

        System.out.print("Informe o número do assento inicial (1-" + assentosPorFileira + "): ");
        int inicio;
        try {
            inicio = Integer.parseInt(sc.nextLine()) - 1; // Converte para índice 0, lê a linha toda
        } catch (NumberFormatException e) {
            System.out.println("Número de assento inicial inválido. Deve ser um número.");
            return;
        }

        if (inicio < 0 || inicio >= assentosPorFileira) {
            System.out.println("Assento inicial inválido. Fora dos limites da fileira.");
            return;
        }

        System.out.print("Quantidade de assentos: ");
        int n;
        try {
            n = Integer.parseInt(sc.nextLine()); // Lê a linha toda
        } catch (NumberFormatException e) {
            System.out.println("Quantidade inválida. Deve ser um número.");
            return;
        }

        if (n <= 0) {
            System.out.println("A quantidade de assentos deve ser um número positivo.");
            return;
        }

        // Verifica se a quantidade de assentos solicitada ultrapassa os limites da fileira
        if (inicio + n > assentosPorFileira) {
            System.out.println("A quantidade de assentos solicitada ultrapassa os limites da fileira.");
            return;
        }

        //Verifica se os assentos estão disponíveis antes de reservar
        for (int i = 0; i < n; i++) {
            if (sexo[linha][inicio + i] != null) { // Verifica se o assento já está ocupado
                System.out.println("Não é possível fazer a reserva. O assento " + (char) ('A' + linha) + (inicio + i + 1) +
                                   " (ou um dos seguintes solicitados na sequência) já está ocupado.");
                System.out.println("Nenhuma reserva foi feita.");
                return; // Interrompe a tentativa de reserva
            }
        }

        // Se ta disponivel, vem para essa parte: A cada assento a ser reservado, solicitar o sexo e a idade do ocupante
        for (int i = 0; i < n; i++) {
            String assentoAtualStr = "" + (char)('A' + linha) + (inicio + i + 1);
            System.out.print("Sexo do ocupante " + (i + 1) + " para o assento " + assentoAtualStr + " (M/F): ");
            String sexoInput;
            while (true) {
                sexoInput = sc.nextLine().toUpperCase();
                if (sexoInput.equals("M") || sexoInput.equals("F")) {
                    break;
                } else {
                    System.out.print("Entrada inválida. Por favor, digite M ou F para o assento " + assentoAtualStr + ": ");
                }
            }
            sexo[linha][inicio + i] = sexoInput;

            System.out.print("Idade do ocupante " + (i + 1) + " para o assento " + assentoAtualStr + ": ");
            int idadeInput;
            while (true) {
                try {
                    idadeInput = Integer.parseInt(sc.nextLine());
                    if (idadeInput > 0 && idadeInput < 130) { // Validação básica de idade
                        break;
                    } else {
                        System.out.print("Idade inválida. Por favor, digite uma idade válida para o assento " + assentoAtualStr + ": ");
                    }
                } catch (NumberFormatException e) {
                    System.out.print("Entrada inválida para idade. Por favor, digite um número para o assento " + assentoAtualStr + ": ");
                }
            }
            idade[linha][inicio + i] = idadeInput;
        }

        System.out.println("Reserva realizada com sucesso!");
    }

    static void liberarReserva() {
        System.out.print("Informe a fileira (letra): ");
        char linhaLetra = sc.next().toUpperCase().charAt(0);
        int linha = letraParaIndice(linhaLetra);

        if (linha < 0 || linha >= sexo.length) {
            System.out.println("Fileira inválida. Deve ser de A até " + (char) ('A' + sexo.length - 1));
            sc.nextLine();
            return;
        }

        System.out.print("Informe o número do assento inicial: ");
        int inicio = sc.nextInt() - 1;

        if (inicio < 0 || inicio >= assentosPorFileira) {
            System.out.println("Assento inicial inválido.");
            sc.nextLine();
            return;
        }

        System.out.print("Quantidade de assentos: ");
        int n = sc.nextInt();
        sc.nextLine();

        if (inicio + n > assentosPorFileira) {
            System.out.println("A quantidade de assentos ultrapassa os limites da fileira.");
            return;
        }

        for (int i = 0; i < n; i++) {
            if (inicio + n > assentosPorFileira) {
                System.out.println("A quantidade de assentos ultrapassa os limites da fileira.");
                return;
            }

            else if (inicio + i < assentosPorFileira) {
                sexo[linha][inicio + i] = null;
                idade[linha][inicio + i] = 0;
            }

        }

        System.out.println("Assentos liberados.");

    }

    static void mostrarMapa() {
        System.out.println("\nMapa do cinema:");
        for (int i = 0; i <= assentosPorFileira; i++) {
            System.out.printf("%02d ", i);
        }
        System.out.println();

        for (int i = 0; i < fileiras; i++) {
            System.out.print((char) ('A' + i) + "  ");
            for (int j = 0; j < assentosPorFileira; j++) {
                System.out.print((sexo[i][j] == null ? "·" : "X") + "  ");
            }
            System.out.println();
        }
    }

    static void relatorios() {
        int total = 0, livres = 0, masculinos = 0, femininos = 0;
        int meiaMenor = 0, meiaIdoso = 0, inteira = 0;
        double totalValor = 0;

        for (int i = 0; i < fileiras; i++) {
            for (int j = 0; j < assentosPorFileira; j++) {
                if (sexo[i][j] != null && idade[i][j] > 0) {
                    int idadeAtual = idade[i][j];
                    double valor = calcularValor(idadeAtual);
                    total++;
                    totalValor += valor;

                    if (sexo[i][j].equalsIgnoreCase("M"))
                        masculinos++;
                    else if (sexo[i][j].equalsIgnoreCase("F"))
                        femininos++;

                    if (idadeAtual <= 17)
                        meiaMenor++;
                    else if (idadeAtual >= 60)
                        meiaIdoso++;
                    else
                        inteira++;

                    String assento = (char) ('A' + i) + String.valueOf(j + 1);
                    System.out.printf("%s - Sexo: %s, Idade: %d, Valor: R$ %.2f\n", assento, sexo[i][j], idadeAtual,
                            valor);
                } else {
                    livres++;
                }
            }
        }

        System.out.println("\n--- Estatísticas ---");
        System.out.println("Total de assentos: " + (total + livres));
        System.out.println("Reservados: " + total);
        System.out.println("Livres: " + livres);
        System.out.println("Homens: " + masculinos + ", Mulheres: " + femininos);

        imprimirBarra("Meia menor", meiaMenor, total, meiaMenor * valorIngresso / 2);
        imprimirBarra("Inteira", inteira, total, inteira * valorIngresso);
        imprimirBarra("Meia idoso", meiaIdoso, total, meiaIdoso * valorIngresso / 2);

        System.out.printf("Total: %d - 100%% |====================| R$ %.2f\n", total, totalValor);
    }

    static double calcularValor(int idade) {
        if (idade <= 17 || idade >= 60)
            return valorIngresso / 2;
        return valorIngresso;
    }

    static void imprimirBarra(String titulo, int qtd, int total, double valor) {
        double percentual = total > 0 ? (qtd * 100.0 / total) : 0;
        int tamanho = (int) (percentual / 5);
        String barra = "=".repeat(tamanho) + "-".repeat(20 - tamanho);
        System.out.printf("%s: %d - %.1f%% |%s| R$ %.2f\n", titulo, qtd, percentual, barra, valor);
    }

    static void salvarDados() {
        System.out.print("Nome do arquivo para salvar: ");
        String nomeArquivo = sc.nextLine();

        try (PrintWriter pw = new PrintWriter(new FileWriter(nomeArquivo))) {
            pw.println("Assento,Sexo,Idade");
            for (int i = 0; i < fileiras; i++) {
                for (int j = 0; j < assentosPorFileira; j++) {
                    if (sexo[i][j] != null) {
                        String assento = (char) ('A' + i) + String.valueOf(j + 1);
                        pw.println(assento + "," + sexo[i][j] + "," + idade[i][j]);
                    }
                }
            }
            System.out.println("Dados salvos com sucesso.");
        } catch (IOException e) {
            System.out.println("Erro ao salvar o arquivo.");
        }
    }

    static void mostrarIntegrantes() {
        System.out.println("..:Integrantes do grupo:..");
        System.out.println("Caynã Oliveira Ribeiro");
        System.out.println("Joana Cristina da Luz ");
        System.out.println("João Pedro Ourique Severo");
        System.out.println("Leandro Dutra Soares");
        System.out.println("Sarah Silveira Campelo");
    }
}