package com.gladyson.contacorrente.dao;

import com.gladyson.contacorrente.model.Conta;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class ContaDAO {

    private final Connection conexao;

    public ContaDAO(Connection conexao) {
        this.conexao = conexao;
    }

    public void inserir(Conta conta) throws SQLException {
        String sql = "INSERT INTO conta (numero, titular, saldo) VALUES (?, ?, ?)";
        PreparedStatement stmt = null;
        try {
            stmt = conexao.prepareStatement(sql);
            stmt.setString(1, conta.getNumero());
            stmt.setString(2, conta.getTitular());
            stmt.setBigDecimal(3, conta.getSaldo());
            stmt.executeUpdate();
        } finally {
            if (stmt != null) {
                stmt.close();
            }
        }
    }

    public Conta buscarPorNumero(String numero) throws SQLException {
        String sql = "SELECT id, numero, titular, saldo FROM conta WHERE numero = ?";
        PreparedStatement stmt = null;
        ResultSet rs = null;
        try {
            stmt = conexao.prepareStatement(sql);
            stmt.setString(1, numero);
            rs = stmt.executeQuery();

            if (rs.next()) {
                Conta conta = new Conta();
                conta.setId(rs.getLong("id"));
                conta.setNumero(rs.getString("numero"));
                conta.setTitular(rs.getString("titular"));
                conta.setSaldo(rs.getBigDecimal("saldo"));
                return conta;
            }
            return null;
        } finally {
            if (rs != null) {
                rs.close();
            }
            if (stmt != null) {
                stmt.close();
            }
        }
    }

    public void atualizarSaldo(String numero, BigDecimal novoSaldo) throws SQLException {
        String sql = "UPDATE conta SET saldo = ? WHERE numero = ?";

        PreparedStatement stmt = null;

        try {
            stmt = conexao.prepareStatement(sql);
            stmt.setBigDecimal(1, novoSaldo);
            stmt.setString(2, numero);

            stmt.executeUpdate();
        } finally {
            if (stmt != null) {
                stmt.close();
            }
        }
    }
}