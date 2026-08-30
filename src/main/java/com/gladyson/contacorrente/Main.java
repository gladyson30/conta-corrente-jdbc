package com.gladyson.contacorrente;

import com.gladyson.contacorrente.infra.ConnectionFactory;


import com.gladyson.contacorrente.service.ContaService;

import java.math.BigDecimal;

public class Main {

    public static void main(String[] args) {
        ContaService service = new ContaService();
        service.transferir("001", "002", new BigDecimal("100.00"));
        System.out.println("Transferencia realizada");
    }
}