package com.gladyson.contacorrente.dao;

import com.gladyson.contacorrente.model.Movimentacao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class MovimentacaoDAO {

    private final Connection conexao;

    public MovimentacaoDAO(Connection conexao) {
        this.conexao = conexao;
    }

    public void inserir(Movimentacao movimentacao) throws SQLException {
        String sql = "INSERT INTO movimentacao (conta_id, tipo, valor, conta_destino_id) VALUES (?, ?, ?, ?)";
        PreparedStatement stmt = null;
        try {
            stmt = conexao.prepareStatement(sql);
            stmt.setLong(1, movimentacao.getContaId());
            stmt.setString(2, movimentacao.getTipo());
            stmt.setBigDecimal(3, movimentacao.getValor());

            if (movimentacao.getContaDestinoId() != null) {
                stmt.setLong(4, movimentacao.getContaDestinoId());
            } else {
                stmt.setNull(4, Types.BIGINT);
            }

            stmt.executeUpdate();
        } finally {
            if (stmt != null) {
                stmt.close();
            }
        }
    }

    public List<Movimentacao> listarPorConta(Long contaId) throws SQLException {
        String sql = "SELECT id, conta_id, tipo, valor, data_hora, conta_destino_id "
                + "FROM movimentacao WHERE conta_id = ? ORDER BY data_hora DESC";
        PreparedStatement stmt = null;
        ResultSet rs = null;
        List<Movimentacao> movimentacoes = new ArrayList<Movimentacao>();
        try {
            stmt = conexao.prepareStatement(sql);
            stmt.setLong(1, contaId);
            rs = stmt.executeQuery();

            while (rs.next()) {
                Movimentacao movimentacao = new Movimentacao();
                movimentacao.setId(rs.getLong("id"));
                movimentacao.setContaId(rs.getLong("conta_id"));
                movimentacao.setTipo(rs.getString("tipo"));
                movimentacao.setValor(rs.getBigDecimal("valor"));
                movimentacao.setDataHora(rs.getTimestamp("data_hora"));

                long contaDestinoId = rs.getLong("conta_destino_id");
                if (rs.wasNull()) {
                    movimentacao.setContaDestinoId(null);
                } else {
                    movimentacao.setContaDestinoId(contaDestinoId);
                }

                movimentacoes.add(movimentacao);
            }
            return movimentacoes;
        } finally {
            if (rs != null) {
                rs.close();
            }
            if (stmt != null) {
                stmt.close();
            }
        }
    }
}