package monitoramento;

import servidores.Servidor;

import java.time.LocalDateTime;

// Tudo que aparece na linha do tempo de um servidor: alertas e comandos executados.
public interface RegistroHistorico {

    LocalDateTime getDataHora();

    Servidor getServidor();

    String getDescricao();
}
