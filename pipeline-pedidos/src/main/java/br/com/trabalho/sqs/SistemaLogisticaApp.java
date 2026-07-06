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

public class SistemaLogisticaApp {

    private static final Logger logger = LoggerFactory.getLogger(SistemaLogisticaApp.class);
    private static final String FILA_APROVADOS = "pedidos-aprovados";

    public static void main(String[] args) {
        ObjectMapper objectMapper = new ObjectMapper();

        try (SqsClient sqsClient = SqsConfig.criarCliente()) {

            logger.info("Iniciando App3 - Sistema de Logística");

            String filaUrl = sqsClient.getQueueUrl(
                    GetQueueUrlRequest.builder()
                            .queueName(FILA_APROVADOS)
                            .build()
            ).queueUrl();

            while (true) {
                ReceiveMessageResponse response = sqsClient.receiveMessage(
                        ReceiveMessageRequest.builder()
                                .queueUrl(filaUrl)
                                .maxNumberOfMessages(1)
                                .waitTimeSeconds(10)
                                .build()
                );

                List<Message> mensagens = response.messages();

                if (mensagens.isEmpty()) {
                    logger.debug("Nenhum pedido aprovado encontrado na fila {}", FILA_APROVADOS);
                    continue;
                }

                for (Message mensagem : mensagens) {
                    try {
                        Pedido pedido = objectMapper.readValue(mensagem.body(), Pedido.class);

                        logger.info(
                                "Saída registrada: código={}, produto={}, quantidade={}, valor={}, status={}",
                                pedido.getCodigo(),
                                pedido.getProduto(),
                                pedido.getQuantidade(),
                                pedido.getValor(),
                                pedido.getStatus()
                        );

                        sqsClient.deleteMessage(
                                DeleteMessageRequest.builder()
                                        .queueUrl(filaUrl)
                                        .receiptHandle(mensagem.receiptHandle())
                                        .build()
                        );

                        logger.info("Mensagem removida com sucesso da fila {}", FILA_APROVADOS);

                    } catch (Exception e) {
                        logger.error("Erro ao processar pedido aprovado na logística", e);
                    }
                }
            }

        } catch (Exception e) {
            logger.error("Erro ao iniciar o App3", e);
        }
    }
}