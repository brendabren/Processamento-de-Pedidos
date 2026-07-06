# Pipeline de Processamento de Pedidos com AWS SQS

Projeto desenvolvido para a disciplina de Computação em Nuvem (TSIN35E), UTFPR Toledo.

O pipeline é composto por três aplicações Java utilizando AWS SDK v2 e LocalStack:

- PortalVendasApp (App1) – simula o portal de vendas e envia pedidos para a fila `pedidos-novos`.
- AnalisadorCreditoApp (App2) – aprova pedidos da fila `pedidos-novos` e envia para `pedidos-aprovados`.
- SistemaLogisticaApp (App3) – registra a saída de pedidos aprovados a partir da fila `pedidos-aprovados`.

O projeto utiliza Maven, SQS emulado via LocalStack e logging com SLF4J/Logback.
