package com.gladyson.contacorrente;

import com.gladyson.contacorrente.model.Movimentacao;
import com.gladyson.contacorrente.service.ContaService;

import java.math.BigDecimal;
import java.util.List;
import java.util.Scanner;

public class Main {

    private static final Scanner scanner = new Scanner(System.in);
    private static final ContaService service = new ContaService();

    public static void main(String[] args) {
        boolean executando = true;

        while (executando) {
            exibirMenu();
            String opcao = scanner.nextLine().trim();

            try {
                if (opcao.equals("1")) {
                    abrirConta();
                } else if (opcao.equals("2")) {
                    depositar();
                } else if (opcao.equals("3")) {
                    sacar();
                } else if (opcao.equals("4")) {
                    consultarSaldo();
                } else if (opcao.equals("5")) {
                    transferir();
                } else if (opcao.equals("6")) {
                    extrato();
                } else if (opcao.equals("0")) {
                    executando = false;
                    System.out.println("Encerrando...");
                } else {
                    System.out.println("Opcao invalida.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Erro: valor informado nao e um numero valido.");
            } catch (RuntimeException e) {
                System.out.println("Erro: " + e.getMessage());
            }
        }
    }

    private static void exibirMenu() {
        System.out.println();
        System.out.println("===== CONTA CORRENTE =====");
        System.out.println("1 - Abrir conta");
        System.out.println("2 - Depositar");
        System.out.println("3 - Sacar");
        System.out.println("4 - Consultar saldo");
        System.out.println("5 - Transferir");
        System.out.println("6 - Extrato");
        System.out.println("0 - Sair");
        System.out.print("Opcao: ");
    }

    private static void abrirConta() {
        System.out.print("Numero da conta: ");
        String numero = scanner.nextLine().trim();
        System.out.print("Titular: ");
        String titular = scanner.nextLine().trim();

        service.abrirConta(numero, titular);
        System.out.println("Conta aberta com sucesso.");
    }

    private static void depositar() {
        System.out.print("Numero da conta: ");
        String numero = scanner.nextLine().trim();
        BigDecimal valor = lerValor("Valor do deposito: ");

        service.depositar(numero, valor);
        System.out.println("Deposito realizado com sucesso.");
    }

    private static void sacar() {
        System.out.print("Numero da conta: ");
        String numero = scanner.nextLine().trim();
        BigDecimal valor = lerValor("Valor do saque: ");

        service.sacar(numero, valor);
        System.out.println("Saque realizado com sucesso.");
    }

    private static void consultarSaldo() {
        System.out.print("Numero da conta: ");
        String numero = scanner.nextLine().trim();

        BigDecimal saldo = service.consultarSaldo(numero);
        System.out.println("Saldo atual: R$ " + saldo);
    }

    private static void transferir() {
        System.out.print("Conta de origem: ");
        String origem = scanner.nextLine().trim();
        System.out.print("Conta de destino: ");
        String destino = scanner.nextLine().trim();
        BigDecimal valor = lerValor("Valor da transferencia: ");

        service.transferir(origem, destino, valor);
        System.out.println("Transferencia realizada com sucesso.");
    }

    private static void extrato() {
        System.out.print("Numero da conta: ");
        String numero = scanner.nextLine().trim();

        List<Movimentacao> movimentacoes = service.extrato(numero);

        if (movimentacoes.isEmpty()) {
            System.out.println("Nenhuma movimentacao encontrada.");
            return;
        }

        System.out.println();
        System.out.println("===== EXTRATO =====");
        for (Movimentacao movimentacao : movimentacoes) {
            System.out.println(
                    movimentacao.getDataHora()
                            + " | " + movimentacao.getTipo()
                            + " | R$ " + movimentacao.getValor()
            );
        }
    }

    private static BigDecimal lerValor(String rotulo) {
        System.out.print(rotulo);
        String entrada = scanner.nextLine().trim().replace(",", ".");
        return new BigDecimal(entrada);
    }
}