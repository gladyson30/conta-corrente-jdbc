package com.gladyson.contacorrente;

import com.gladyson.contacorrente.infra.ConnectionFactory;

import java.sql.Connection;
import java.sql.SQLException;

public class Main {

    public static void main(String[] args) {
        Connection conexao = null;
        try {
            conexao = ConnectionFactory.getConnection();
            System.out.println("Conectou!");
        } catch (SQLException e) {
            e.printStackTrace();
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
}