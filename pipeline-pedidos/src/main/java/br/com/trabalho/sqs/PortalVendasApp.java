package br.com.trabalho.sqs;

import java.util.Scanner;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.fasterxml.jackson.databind.ObjectMapper;

import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.GetQueueUrlRequest;
import software.amazon.awssdk.services.sqs.model.SendMessageRequest;

public class PortalVendasApp {

    private static final Logger logger = LoggerFactory.getLogger(PortalVendasApp.class);
    private static final String NOME_FILA = "pedidos-novos";

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        ObjectMapper objectMapper = new ObjectMapper();

        try (SqsClient sqsClient = SqsConfig.criarCliente()) {

            logger.info("Iniciando App1 - Portal de Vendas");

            System.out.print("Código do produto: ");
            String codigo = scanner.nextLine();

            System.out.print("Nome do produto: ");
            String produto = scanner.nextLine();

            System.out.print("Quantidade: ");
            int quantidade = Integer.parseInt(scanner.nextLine());

            System.out.print("Valor: ");
            double valor = Double.parseDouble(scanner.nextLine());

            Pedido pedido = new Pedido(codigo, produto, quantidade, valor, "CRIADO");

            String json = objectMapper.writeValueAsString(pedido);
            logger.info("Payload gerado: {}", json);

            String queueUrl = sqsClient.getQueueUrl(
                    GetQueueUrlRequest.builder()
                            .queueName(NOME_FILA)
                            .build()
            ).queueUrl();

            sqsClient.sendMessage(
                    SendMessageRequest.builder()
                            .queueUrl(queueUrl)
                            .messageBody(json)
                            .build()
            );

            logger.info("Pedido enviado com sucesso para a fila {}", NOME_FILA);

        } catch (Exception e) {
            logger.error("Erro ao enviar pedido para a fila", e);
        } finally {
            scanner.close();
        }
    }
}