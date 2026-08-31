package org.example.serviceTest;

import com.gladyson.contacorrente.dao.ContaDAO;
import com.gladyson.contacorrente.dao.MovimentacaoDAO;
import com.gladyson.contacorrente.exception.ContaNaoEncontradaException;
import com.gladyson.contacorrente.exception.SaldoInsuficienteException;
import com.gladyson.contacorrente.exception.ValorInvalidoException;
import com.gladyson.contacorrente.infra.ConnectionFactory;
import com.gladyson.contacorrente.model.Conta;
import com.gladyson.contacorrente.model.Movimentacao;
import com.gladyson.contacorrente.service.ContaService;
import org.junit.Before;
import org.junit.Test;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.List;

import static org.junit.Assert.*;

public class ContaServiceTest {

    @Before
    public void limparBanco() throws SQLException {
        Connection conexao = null;
        PreparedStatement stmtMovimentacao = null;
        PreparedStatement stmtConta = null;

        try {
            conexao = ConnectionFactory.getConnection();

            stmtMovimentacao = conexao.prepareStatement(
                    "DELETE FROM movimentacao"
            );
            stmtMovimentacao.executeUpdate();

            stmtConta = conexao.prepareStatement(
                    "DELETE FROM conta"
            );
            stmtConta.executeUpdate();

        } finally {
            if (stmtMovimentacao != null) {
                stmtMovimentacao.close();
            }

            if (stmtConta != null) {
                stmtConta.close();
            }

            if (conexao != null) {
                conexao.close();
            }
        }
    }

    @Test
    public void deveAbrirConta() throws SQLException {

        ContaService service = new ContaService();

        service.abrirConta("12345", "Gladyson");

        Connection conexao = null;

        try {
            conexao = ConnectionFactory.getConnection();

            ContaDAO contaDAO = new ContaDAO(conexao);

            Conta conta = contaDAO.buscarPorNumero("12345");

            assertNotNull(conta);

            assertEquals("12345", conta.getNumero());
            assertEquals("Gladyson", conta.getTitular());
            assertEquals(
                    0,
                    conta.getSaldo().compareTo(BigDecimal.ZERO)
            );

        } finally {
            if (conexao != null) {
                conexao.close();
            }
        }
    }


    @Test
    public void deveDepositar() throws SQLException {

        ContaService service = new ContaService();

        service.abrirConta("12345", "Gladyson");

        service.depositar(
                "12345",
                new BigDecimal("500.00")
        );

        Connection conexao = null;

        try {
            conexao = ConnectionFactory.getConnection();

            ContaDAO contaDAO = new ContaDAO(conexao);
            MovimentacaoDAO movimentacaoDAO =
                    new MovimentacaoDAO(conexao);


            Conta conta = contaDAO.buscarPorNumero("12345");

            assertNotNull(conta);


            assertEquals(
                    0,
                    conta.getSaldo().compareTo(
                            new BigDecimal("500.00")
                    )
            );


            List<Movimentacao> movimentacoes =
                    movimentacaoDAO.listarPorConta(conta.getId());


            assertEquals(1, movimentacoes.size());

            Movimentacao movimentacao =
                    movimentacoes.get(0);

            assertEquals(
                    "DEPOSITO",
                    movimentacao.getTipo()
            );

            assertEquals(
                    0,
                    movimentacao.getValor().compareTo(
                            new BigDecimal("500.00")
                    )
            );


            assertEquals(
                    conta.getId(),
                    movimentacao.getContaId()
            );

        } finally {
            if (conexao != null) {
                conexao.close();
            }
        }
    }

    @Test
    public void deveAcumularDoisDepositos() throws SQLException {

        ContaService service = new ContaService();

        service.abrirConta("12345", "Gladyson");


        service.depositar(
                "12345",
                new BigDecimal("500.00")
        );


        service.depositar(
                "12345",
                new BigDecimal("300.00")
        );


        BigDecimal saldo =
                service.consultarSaldo("12345");

        assertEquals(
                0,
                saldo.compareTo(
                        new BigDecimal("800.00")
                )
        );
    }

    @Test
    public void deveRecusarDepositoComValorZero()
            throws SQLException {

        ContaService service = new ContaService();

        service.abrirConta("12345", "Gladyson");

        try {

            service.depositar(
                    "12345",
                    BigDecimal.ZERO
            );

            fail("Era esperado ValorInvalidoException");

        } catch (ValorInvalidoException e) {

            assertEquals(
                    "O valor do depósito deve ser maior que zero",
                    e.getMessage()
            );
        }

        assertEquals(
                0,
                service.consultarSaldo("12345")
                        .compareTo(BigDecimal.ZERO)
        );
    }

    @Test
    public void deveRecusarDepositoComValorNegativo()
            throws SQLException {

        ContaService service = new ContaService();

        service.abrirConta("12345", "Gladyson");

        try {

            service.depositar(
                    "12345",
                    new BigDecimal("-100.00")
            );

            fail("Era esperado ValorInvalidoException");

        } catch (ValorInvalidoException e) {

            assertEquals(
                    "O valor do depósito deve ser maior que zero",
                    e.getMessage()
            );
        }


        assertEquals(
                0,
                service.consultarSaldo("12345")
                        .compareTo(BigDecimal.ZERO)
        );
    }

    @Test
    public void deveRecusarDepositoEmContaInexistente()
            throws SQLException {

        ContaService service = new ContaService();

        try {

            service.depositar(
                    "99999",
                    new BigDecimal("100.00")
            );

            fail("Era esperado ContaNaoEncontradaException");

        } catch (ContaNaoEncontradaException e) {

            assertEquals(
                    "Conta não encontrada: 99999",
                    e.getMessage()
            );
        }
    }


    @Test
    public void deveSacar() throws SQLException {

        ContaService service = new ContaService();


        service.abrirConta("12345", "Gladyson");


        service.depositar(
                "12345",
                new BigDecimal("500.00")
        );

        service.sacar(
                "12345",
                new BigDecimal("200.00")
        );

        Connection conexao = null;

        try {
            conexao = ConnectionFactory.getConnection();

            ContaDAO contaDAO = new ContaDAO(conexao);
            MovimentacaoDAO movimentacaoDAO =
                    new MovimentacaoDAO(conexao);

            Conta conta = contaDAO.buscarPorNumero("12345");

            assertNotNull(conta);


            assertEquals(
                    0,
                    conta.getSaldo().compareTo(
                            new BigDecimal("300.00")
                    )
            );


            List<Movimentacao> movimentacoes =
                    movimentacaoDAO.listarPorConta(conta.getId());


            assertEquals(2, movimentacoes.size());


            Movimentacao saque = null;

            for (Movimentacao movimentacao : movimentacoes) {

                if ("SAQUE".equals(movimentacao.getTipo())) {
                    saque = movimentacao;
                    break;
                }
            }

            assertNotNull(saque);

            assertEquals(
                    0,
                    saque.getValor().compareTo(
                            new BigDecimal("200.00")
                    )
            );


            assertEquals(
                    conta.getId(),
                    saque.getContaId()
            );

        } finally {
            if (conexao != null) {
                conexao.close();
            }
        }
    }

    @Test
    public void deveRecusarSaqueComSaldoInsuficiente()
            throws SQLException {

        ContaService service = new ContaService();

        service.abrirConta("12345", "Gladyson");


        service.depositar(
                "12345",
                new BigDecimal("100.00")
        );

        try {

            service.sacar(
                    "12345",
                    new BigDecimal("200.00")
            );

            fail("Era esperado SaldoInsuficienteException");

        } catch (SaldoInsuficienteException e) {

            assertEquals(
                    "Saldo insuficiente para realizar o saque",
                    e.getMessage()
            );
        }

        assertEquals(
                0,
                service.consultarSaldo("12345")
                        .compareTo(new BigDecimal("100.00"))
        );
    }

    @Test
    public void deveRecusarSaqueDeContaInexistente()
            throws SQLException {

        ContaService service = new ContaService();

        try {

            service.sacar(
                    "99999",
                    new BigDecimal("100.00")
            );

            fail("Era esperado ContaNaoEncontradaException");

        } catch (ContaNaoEncontradaException e) {

            assertEquals(
                    "Conta não encontrada: 99999",
                    e.getMessage()
            );
        }
    }

    @Test
    public void deveRecusarSaqueComValorZero()
            throws SQLException {

        ContaService service = new ContaService();

        service.abrirConta("12345", "Gladyson");

        try {

            service.sacar(
                    "12345",
                    BigDecimal.ZERO
            );

            fail("Era esperado ValorInvalidoException");

        } catch (ValorInvalidoException e) {

            assertEquals(
                    "O valor do saque deve ser maior que zero",
                    e.getMessage()
            );
        }


        assertEquals(
                0,
                service.consultarSaldo("12345")
                        .compareTo(BigDecimal.ZERO)
        );
    }

    @Test
    public void deveRecusarSaqueComValorNegativo()
            throws SQLException {

        ContaService service = new ContaService();

        service.abrirConta("12345", "Gladyson");

        try {

            service.sacar(
                    "12345",
                    new BigDecimal("-50.00")
            );

            fail("Era esperado ValorInvalidoException");

        } catch (ValorInvalidoException e) {

            assertEquals(
                    "O valor do saque deve ser maior que zero",
                    e.getMessage()
            );
        }

        assertEquals(
                0,
                service.consultarSaldo("12345")
                        .compareTo(BigDecimal.ZERO)
        );
    }


    @Test
    public void deveConsultarSaldo() throws SQLException {

        ContaService service = new ContaService();


        service.abrirConta("12345", "Gladyson");


        service.depositar(
                "12345",
                new BigDecimal("500.00")
        );

        BigDecimal saldo = service.consultarSaldo("12345");

        assertEquals(
                0,
                saldo.compareTo(
                        new BigDecimal("500.00")
                )
        );
    }

    @Test
    public void deveConsultarSaldoDeContaNova()
            throws SQLException {

        ContaService service = new ContaService();

        service.abrirConta("12345", "Gladyson");

        BigDecimal saldo = service.consultarSaldo("12345");

        assertEquals(
                0,
                saldo.compareTo(BigDecimal.ZERO)
        );
    }

    @Test
    public void deveConsultarSaldoDepoisDeSaque()
            throws SQLException {

        ContaService service = new ContaService();

        service.abrirConta("12345", "Gladyson");

        service.depositar(
                "12345",
                new BigDecimal("500.00")
        );

        service.sacar(
                "12345",
                new BigDecimal("200.00")
        );

        BigDecimal saldo = service.consultarSaldo("12345");

        assertEquals(
                0,
                saldo.compareTo(
                        new BigDecimal("300.00")
                )
        );
    }

    @Test
    public void deveRecusarConsultaDeSaldoDeContaInexistente()
            throws SQLException {

        ContaService service = new ContaService();

        try {
            service.consultarSaldo("99999");

            fail("Era esperado ContaNaoEncontradaException");

        } catch (ContaNaoEncontradaException e) {

            assertEquals(
                    "Conta não encontrada: 99999",
                    e.getMessage()
            );
        }
    }

    @Test
    public void deveTransferir() throws SQLException {

        ContaService service = new ContaService();

        service.abrirConta(
                "12345",
                "Gladyson"
        );

        service.abrirConta(
                "67890",
                "Joao"
        );

        service.depositar(
                "12345",
                new BigDecimal("500.00")
        );

        service.transferir(
                "12345",
                "67890",
                new BigDecimal("200.00")
        );

        BigDecimal saldoOrigem =
                service.consultarSaldo("12345");

        BigDecimal saldoDestino =
                service.consultarSaldo("67890");

        assertEquals(
                0,
                saldoOrigem.compareTo(
                        new BigDecimal("300.00")
                )
        );

        assertEquals(
                0,
                saldoDestino.compareTo(
                        new BigDecimal("200.00")
                )
        );
    }


    @Test
    public void deveRegistrarMovimentacoesDaTransferencia()
            throws SQLException {

        ContaService service = new ContaService();

        service.abrirConta(
                "12345",
                "Gladyson"
        );

        service.abrirConta(
                "67890",
                "Joao"
        );

        service.depositar(
                "12345",
                new BigDecimal("500.00")
        );

        service.transferir(
                "12345",
                "67890",
                new BigDecimal("200.00")
        );

        Connection conexao = null;

        try {

            conexao = ConnectionFactory.getConnection();

            ContaDAO contaDAO =
                    new ContaDAO(conexao);

            MovimentacaoDAO movimentacaoDAO =
                    new MovimentacaoDAO(conexao);

            Conta origem =
                    contaDAO.buscarPorNumero("12345");

            Conta destino =
                    contaDAO.buscarPorNumero("67890");

            assertNotNull(origem);
            assertNotNull(destino);

            List<Movimentacao> movimentacoesOrigem =
                    movimentacaoDAO.listarPorConta(
                            origem.getId()
                    );

            List<Movimentacao> movimentacoesDestino =
                    movimentacaoDAO.listarPorConta(
                            destino.getId()
                    );


            assertEquals(
                    2,
                    movimentacoesOrigem.size()
            );

            assertEquals(
                    1,
                    movimentacoesDestino.size()
            );

            Movimentacao transferenciaEnviada = null;

            for (Movimentacao movimentacao :
                    movimentacoesOrigem) {

                if ("TRANSFERENCIA_ENVIADA"
                        .equals(movimentacao.getTipo())) {

                    transferenciaEnviada = movimentacao;
                    break;
                }
            }

            assertNotNull(transferenciaEnviada);

            assertEquals(
                    0,
                    transferenciaEnviada
                            .getValor()
                            .compareTo(
                                    new BigDecimal("200.00")
                            )
            );

            assertEquals(
                    destino.getId(),
                    transferenciaEnviada
                            .getContaDestinoId()
            );

            Movimentacao transferenciaRecebida = null;

            for (Movimentacao movimentacao :
                    movimentacoesDestino) {

                if ("TRANSFERENCIA_RECEBIDA"
                        .equals(movimentacao.getTipo())) {

                    transferenciaRecebida = movimentacao;
                    break;
                }
            }

            assertNotNull(transferenciaRecebida);

            assertEquals(
                    0,
                    transferenciaRecebida
                            .getValor()
                            .compareTo(
                                    new BigDecimal("200.00")
                            )
            );

            assertEquals(
                    origem.getId(),
                    transferenciaRecebida
                            .getContaDestinoId()
            );

        } finally {

            if (conexao != null) {
                conexao.close();
            }
        }
    }


    @Test
    public void deveRecusarTransferenciaComSaldoInsuficiente()
            throws SQLException {

        ContaService service = new ContaService();

        service.abrirConta(
                "12345",
                "Gladyson"
        );

        service.abrirConta(
                "67890",
                "Joao"
        );

        service.depositar(
                "12345",
                new BigDecimal("100.00")
        );

        try {

            service.transferir(
                    "12345",
                    "67890",
                    new BigDecimal("200.00")
            );

            fail(
                    "Era esperado SaldoInsuficienteException"
            );

        } catch (SaldoInsuficienteException e) {

            assertEquals(
                    "Saldo insuficiente para realizar a transferência",
                    e.getMessage()
            );
        }

        assertEquals(
                0,
                service.consultarSaldo("12345")
                        .compareTo(
                                new BigDecimal("100.00")
                        )
        );

        assertEquals(
                0,
                service.consultarSaldo("67890")
                        .compareTo(
                                BigDecimal.ZERO
                        )
        );
    }


    @Test
    public void deveRecusarTransferenciaParaMesmaConta()
            throws SQLException {

        ContaService service = new ContaService();

        service.abrirConta(
                "12345",
                "Gladyson"
        );

        try {

            service.transferir(
                    "12345",
                    "12345",
                    new BigDecimal("100.00")
            );

            fail(
                    "Era esperado IllegalArgumentException"
            );

        } catch (IllegalArgumentException e) {

            assertEquals(
                    "A conta de origem e destino não podem ser iguais",
                    e.getMessage()
            );
        }
    }


    @Test
    public void deveRecusarTransferenciaComValorZero()
            throws SQLException {

        ContaService service = new ContaService();

        service.abrirConta(
                "12345",
                "Gladyson"
        );

        service.abrirConta(
                "67890",
                "Joao"
        );

        try {

            service.transferir(
                    "12345",
                    "67890",
                    BigDecimal.ZERO
            );

            fail(
                    "Era esperado ValorInvalidoException"
            );

        } catch (ValorInvalidoException e) {

            assertEquals(
                    "O valor da transferência deve ser maior que zero",
                    e.getMessage()
            );
        }
    }


    @Test
    public void deveRecusarTransferenciaComValorNegativo()
            throws SQLException {

        ContaService service = new ContaService();

        service.abrirConta(
                "12345",
                "Gladyson"
        );

        service.abrirConta(
                "67890",
                "Joao"
        );

        try {

            service.transferir(
                    "12345",
                    "67890",
                    new BigDecimal("-100.00")
            );

            fail(
                    "Era esperado ValorInvalidoException"
            );

        } catch (ValorInvalidoException e) {

            assertEquals(
                    "O valor da transferência deve ser maior que zero",
                    e.getMessage()
            );
        }
    }


    @Test
    public void deveRecusarTransferenciaComOrigemInexistente()
            throws SQLException {

        ContaService service = new ContaService();


        service.abrirConta(
                "67890",
                "Joao"
        );

        try {

            service.transferir(
                    "99999",
                    "67890",
                    new BigDecimal("100.00")
            );

            fail(
                    "Era esperado ContaNaoEncontradaException"
            );

        } catch (ContaNaoEncontradaException e) {

            assertEquals(
                    "Conta de origem não encontrada: 99999",
                    e.getMessage()
            );
        }
    }


    @Test
    public void deveRecusarTransferenciaComDestinoInexistente()
            throws SQLException {

        ContaService service = new ContaService();


        service.abrirConta(
                "12345",
                "Gladyson"
        );

        service.depositar(
                "12345",
                new BigDecimal("500.00")
        );

        try {

            service.transferir(
                    "12345",
                    "99999",
                    new BigDecimal("100.00")
            );

            fail(
                    "Era esperado ContaNaoEncontradaException"
            );

        } catch (ContaNaoEncontradaException e) {

            assertEquals(
                    "Conta de destino não encontrada: 99999",
                    e.getMessage()
            );
        }
    }


    @Test
    public void deveConsultarExtratoDeContaNova()
            throws SQLException {

        ContaService service = new ContaService();

        service.abrirConta(
                "12345",
                "Gladyson"
        );

        List<Movimentacao> movimentacoes =
                service.extrato("12345");

        assertEquals(
                0,
                movimentacoes.size()
        );
    }


    @Test
    public void deveConsultarExtratoDepoisDeDeposito()
            throws SQLException {

        ContaService service = new ContaService();

        service.abrirConta(
                "12345",
                "Gladyson"
        );

        service.depositar(
                "12345",
                new BigDecimal("500.00")
        );

        List<Movimentacao> movimentacoes =
                service.extrato("12345");

        assertEquals(
                1,
                movimentacoes.size()
        );

        Movimentacao movimentacao =
                movimentacoes.get(0);

        assertEquals(
                "DEPOSITO",
                movimentacao.getTipo()
        );

        assertEquals(
                0,
                movimentacao.getValor()
                        .compareTo(
                                new BigDecimal("500.00")
                        )
        );
    }


    @Test
    public void deveConsultarExtratoDepoisDeDepositoESaque()
            throws SQLException {

        ContaService service = new ContaService();

        service.abrirConta(
                "12345",
                "Gladyson"
        );


        service.depositar(
                "12345",
                new BigDecimal("500.00")
        );


        service.sacar(
                "12345",
                new BigDecimal("200.00")
        );

        List<Movimentacao> movimentacoes =
                service.extrato("12345");

        assertEquals(
                2,
                movimentacoes.size()
        );

        Movimentacao deposito = null;

        Movimentacao saque = null;

        for (Movimentacao movimentacao :
                movimentacoes) {

            if ("DEPOSITO".equals(
                    movimentacao.getTipo())) {

                deposito = movimentacao;
            }

            if ("SAQUE".equals(
                    movimentacao.getTipo())) {

                saque = movimentacao;
            }
        }

        assertNotNull(deposito);
        assertNotNull(saque);

        assertEquals(
                0,
                deposito.getValor()
                        .compareTo(
                                new BigDecimal("500.00")
                        )
        );

        assertEquals(
                0,
                saque.getValor()
                        .compareTo(
                                new BigDecimal("200.00")
                        )
        );
    }


    @Test
    public void deveConsultarExtratoDepoisDeTransferencia()
            throws SQLException {

        ContaService service = new ContaService();

        // Cria as contas
        service.abrirConta(
                "12345",
                "Gladyson"
        );

        service.abrirConta(
                "67890",
                "Joao"
        );

        service.depositar(
                "12345",
                new BigDecimal("500.00")
        );

        service.transferir(
                "12345",
                "67890",
                new BigDecimal("200.00")
        );

        List<Movimentacao> movimentacoesOrigem =
                service.extrato("12345");

        // Consulta o extrato do destino
        List<Movimentacao> movimentacoesDestino =
                service.extrato("67890");

        assertEquals(
                2,
                movimentacoesOrigem.size()
        );

        assertEquals(
                1,
                movimentacoesDestino.size()
        );

        Movimentacao enviada = null;

        for (Movimentacao movimentacao :
                movimentacoesOrigem) {

            if ("TRANSFERENCIA_ENVIADA"
                    .equals(movimentacao.getTipo())) {

                enviada = movimentacao;
                break;
            }
        }

        assertNotNull(enviada);

        assertEquals(
                0,
                enviada.getValor()
                        .compareTo(
                                new BigDecimal("200.00")
                        )
        );

        Movimentacao recebida = null;

        for (Movimentacao movimentacao :
                movimentacoesDestino) {

            if ("TRANSFERENCIA_RECEBIDA"
                    .equals(movimentacao.getTipo())) {

                recebida = movimentacao;
                break;
            }
        }

        assertNotNull(recebida);

        assertEquals(
                0,
                recebida.getValor()
                        .compareTo(
                                new BigDecimal("200.00")
                        )
        );
    }


    @Test
    public void deveRecusarExtratoDeContaInexistente()
            throws SQLException {

        ContaService service = new ContaService();

        try {

            service.extrato("99999");

            fail(
                    "Era esperado ContaNaoEncontradaException"
            );

        } catch (ContaNaoEncontradaException e) {

            assertEquals(
                    "Conta não encontrada: 99999",
                    e.getMessage()
            );
        }
    }

}

