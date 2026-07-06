package br.com.trabalho.sqs;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.fasterxml.jackson.databind.ObjectMapper;

import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.DeleteMessageRequest;
import software.amazon.awssdk.services.sqs.model.GetQueueUrlRequest;
import software.amazon.awssdk.services.sqs.model.Message;
import software.amazon.awssdk.services.sqs.model.ReceiveMessageRequest;
import software.amazon.awssdk.services.sqs.model.ReceiveMessageResponse;
import software.amazon.awssdk.services.sqs.model.SendMessageRequest;

public class AnalisadorCreditoApp {

    private static final Logger logger = LoggerFactory.getLogger(AnalisadorCreditoApp.class);

    private static final String FILA_ORIGEM = "pedidos-novos";
    private static final String FILA_DESTINO = "pedidos-aprovados";

    public static void main(String[] args) {
        ObjectMapper objectMapper = new ObjectMapper();

        try (SqsClient sqsClient = SqsConfig.criarCliente()) {

            logger.info("Iniciando App2 - Analisador de Crédito");

            String filaOrigemUrl = sqsClient.getQueueUrl(
                    GetQueueUrlRequest.builder()
                            .queueName(FILA_ORIGEM)
                            .build()
            ).queueUrl();

            String filaDestinoUrl = sqsClient.getQueueUrl(
                    GetQueueUrlRequest.builder()
                            .queueName(FILA_DESTINO)
                            .build()
            ).queueUrl();

            while (true) {
                ReceiveMessageResponse response = sqsClient.receiveMessage(
                        ReceiveMessageRequest.builder()
                                .queueUrl(filaOrigemUrl)
                                .maxNumberOfMessages(1)
                                .waitTimeSeconds(10)
                                .build()
                );

                List<Message> mensagens = response.messages();

                if (mensagens.isEmpty()) {
                    logger.debug("Nenhum pedido encontrado na fila {}", FILA_ORIGEM);
                    continue;
                }

                for (Message mensagem : mensagens) {
                    try {
                        logger.info("Mensagem recebida da fila {}: {}", FILA_ORIGEM, mensagem.body());

                        Pedido pedido = objectMapper.readValue(mensagem.body(), Pedido.class);
                        pedido.setStatus("APROVADO");

                        String jsonAtualizado = objectMapper.writeValueAsString(pedido);

                        sqsClient.sendMessage(
                                SendMessageRequest.builder()
                                        .queueUrl(filaDestinoUrl)
                                        .messageBody(jsonAtualizado)
                                        .build()
                        );

                        logger.info("Pedido aprovado e enviado para a fila {}: {}", FILA_DESTINO, jsonAtualizado);

                        sqsClient.deleteMessage(
                                DeleteMessageRequest.builder()
                                        .queueUrl(filaOrigemUrl)
                                        .receiptHandle(mensagem.receiptHandle())
                                        .build()
                        );

                        logger.info("Mensagem removida com sucesso da fila {}", FILA_ORIGEM);

                    } catch (Exception e) {
                        logger.error("Erro ao processar pedido da fila {}", FILA_ORIGEM, e);
                    }
                }
            }

        } catch (Exception e) {
            logger.error("Erro ao iniciar o App2", e);
        }
    }
}