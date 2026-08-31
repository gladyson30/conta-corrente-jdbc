package com.gladyson.contacorrente.service;
import com.gladyson.contacorrente.dao.ContaDAO;
import com.gladyson.contacorrente.dao.MovimentacaoDAO;
import com.gladyson.contacorrente.exception.ContaJaExisteException;
import com.gladyson.contacorrente.exception.ContaNaoEncontradaException;
import com.gladyson.contacorrente.exception.SaldoInsuficienteException;
import com.gladyson.contacorrente.exception.ValorInvalidoException;
import com.gladyson.contacorrente.infra.ConnectionFactory;
import com.gladyson.contacorrente.model.Conta;
import com.gladyson.contacorrente.model.Movimentacao;
import java.util.List;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;

public class ContaService {

    public void abrirConta(String numero, String titular) {
        validarNumero(numero);

        if (!numero.matches("\\d+")) {
            throw new IllegalArgumentException("Numero da conta deve conter apenas digitos");
        }

        if (titular == null || titular.trim().isEmpty()) {
            throw new IllegalArgumentException("Titular e obrigatorio");
        }

        Connection conexao = null;

        try {
            conexao = ConnectionFactory.getConnection();

            ContaDAO contaDAO = new ContaDAO(conexao);

            Conta contaExistente = contaDAO.buscarPorNumero(numero);

            if (contaExistente != null) {
                throw new ContaJaExisteException("Conta já existe: " + numero);
            }

            Conta conta = new Conta(numero, titular, BigDecimal.ZERO);

            contaDAO.inserir(conta);

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao abrir conta", e);

        } finally {
            if (conexao != null) {
                try {
                    conexao.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    public void depositar(String numero, BigDecimal valor) {
        validarNumero(numero);
        validarValor(valor);

        Connection conexao = null;

        try {
            conexao = ConnectionFactory.getConnection();

            ContaDAO contaDAO = new ContaDAO(conexao);
            MovimentacaoDAO movimentacaoDAO = new MovimentacaoDAO(conexao);


            if (valor.compareTo(BigDecimal.ZERO) <= 0) {
                throw new ValorInvalidoException("O valor do depósito deve ser maior que zero");
            }


            Conta conta = contaDAO.buscarPorNumero(numero);

            if (conta == null) {
                throw new ContaNaoEncontradaException("Conta não encontrada: " + numero);
            }

            BigDecimal novoSaldo = conta.getSaldo().add(valor);

            contaDAO.atualizarSaldo(numero, novoSaldo);

            Movimentacao mov = new Movimentacao(
                    conta.getId(),
                    "DEPOSITO",
                    valor,
                    null
            );

            movimentacaoDAO.inserir(mov);

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao realizar depósito", e);

        } finally {
            if (conexao != null) {
                try {
                    conexao.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    public void sacar(String numero, BigDecimal valor) {
        validarNumero(numero);
        validarValor(valor);
        Connection conexao = null;

        try {
            conexao = ConnectionFactory.getConnection();

            ContaDAO contaDAO = new ContaDAO(conexao);
            MovimentacaoDAO movimentacaoDAO = new MovimentacaoDAO(conexao);

            if (valor.compareTo(BigDecimal.ZERO) <= 0) {
                throw new ValorInvalidoException("O valor do saque deve ser maior que zero");
            }

            Conta conta = contaDAO.buscarPorNumero(numero);

            if (conta == null) {
                throw new ContaNaoEncontradaException("Conta não encontrada: " + numero);
            }

            if (conta.getSaldo().compareTo(valor) < 0) {
                throw new SaldoInsuficienteException("Saldo insuficiente para realizar o saque");
            }

            BigDecimal novoSaldo = conta.getSaldo().subtract(valor);

            contaDAO.atualizarSaldo(numero, novoSaldo);

            Movimentacao mov = new Movimentacao(
                    conta.getId(),
                    "SAQUE",
                    valor,
                    null
            );

            movimentacaoDAO.inserir(mov);

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao realizar saque", e);

        } finally {
            if (conexao != null) {
                try {
                    conexao.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    public BigDecimal consultarSaldo(String numero) {
        validarNumero(numero);

        Connection conexao = null;

        try {
            conexao = ConnectionFactory.getConnection();

            ContaDAO contaDAO = new ContaDAO(conexao);


            Conta conta = contaDAO.buscarPorNumero(numero);

            if (conta == null) {
                throw new ContaNaoEncontradaException("Conta não encontrada: " + numero);
            }


            return conta.getSaldo();

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao consultar saldo", e);

        } finally {
            if (conexao != null) {
                try {
                    conexao.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }


    public void transferir(String numeroOrigem, String numeroDestino, BigDecimal valor) {
        validarNumero(numeroOrigem);
        validarNumero(numeroDestino);
        validarValor(valor);
        Connection conexao = null;

        try {
            conexao = ConnectionFactory.getConnection();
            conexao.setAutoCommit(false);

            ContaDAO contaDAO = new ContaDAO(conexao);
            MovimentacaoDAO movimentacaoDAO = new MovimentacaoDAO(conexao);


            if (valor.compareTo(BigDecimal.ZERO) <= 0) {
                throw new ValorInvalidoException(
                        "O valor da transferência deve ser maior que zero"
                );
            }


            if (numeroOrigem.equals(numeroDestino)) {
                throw new IllegalArgumentException(
                        "A conta de origem e destino não podem ser iguais"
                );
            }


            Conta contaOrigem = contaDAO.buscarPorNumero(numeroOrigem);

            if (contaOrigem == null) {
                throw new ContaNaoEncontradaException(
                        "Conta de origem não encontrada: " + numeroOrigem
                );
            }


            Conta contaDestino = contaDAO.buscarPorNumero(numeroDestino);

            if (contaDestino == null) {
                throw new ContaNaoEncontradaException(
                        "Conta de destino não encontrada: " + numeroDestino
                );
            }


            if (contaOrigem.getSaldo().compareTo(valor) < 0) {
                throw new SaldoInsuficienteException(
                        "Saldo insuficiente para realizar a transferência"
                );
            }


            BigDecimal novoSaldoOrigem =
                    contaOrigem.getSaldo().subtract(valor);

            BigDecimal novoSaldoDestino =
                    contaDestino.getSaldo().add(valor);


            contaDAO.atualizarSaldo(numeroOrigem, novoSaldoOrigem);


            contaDAO.atualizarSaldo(numeroDestino, novoSaldoDestino);


            Movimentacao movimentacaoSaida = new Movimentacao(
                    contaOrigem.getId(),
                    "TRANSFERENCIA_ENVIADA",
                    valor,
                    contaDestino.getId()
            );

            movimentacaoDAO.inserir(movimentacaoSaida);

            Movimentacao movimentacaoEntrada = new Movimentacao(
                    contaDestino.getId(),
                    "TRANSFERENCIA_RECEBIDA",
                    valor,
                    contaOrigem.getId()
            );

            movimentacaoDAO.inserir(movimentacaoEntrada);

            conexao.commit();

        } catch (Exception e) {

            if (conexao != null) {
                try {
                    conexao.rollback();
                } catch (SQLException rollbackException) {
                    rollbackException.printStackTrace();
                }
            }

            if (e instanceof RuntimeException) {
                throw (RuntimeException) e;
            }

            throw new RuntimeException(
                    "Erro ao realizar transferência",
                    e
            );

        } finally {

            if (conexao != null) {
                try {
                    conexao.setAutoCommit(true);
                    conexao.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    public List<Movimentacao> extrato(String numero) {
        validarNumero(numero);

        Connection conexao = null;

        try {
            conexao = ConnectionFactory.getConnection();

            ContaDAO contaDAO = new ContaDAO(conexao);
            MovimentacaoDAO movimentacaoDAO = new MovimentacaoDAO(conexao);

            Conta conta = contaDAO.buscarPorNumero(numero);

            if (conta == null) {
                throw new ContaNaoEncontradaException(
                        "Conta não encontrada: " + numero
                );
            }

            return movimentacaoDAO.listarPorConta(conta.getId());

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao consultar extrato", e);

        } finally {
            if (conexao != null) {
                try {
                    conexao.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }


    private void validarNumero(String numero) {
        if (numero == null || numero.trim().isEmpty()) {
            throw new IllegalArgumentException("Numero da conta e obrigatorio");
        }
    }

    private void validarValor(BigDecimal valor) {
        if (valor == null) {
            throw new ValorInvalidoException("Valor e obrigatorio");
        }
        if (valor.scale() > 2) {
            throw new ValorInvalidoException("O valor deve ter no maximo duas casas decimais");
        }
    }
}

