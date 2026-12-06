# Histórias de usuário

## Cliente

- Como cliente, quero criar uma conta e manter meus dados pessoais para utilizar o sistema.
- Como cliente, quero consultar os automóveis cadastrados e identificar o proprietário de cada veículo.
- Como cliente, quero criar um pedido com automóvel e período de aluguel para solicitar uma locação.
- Como cliente, quero acompanhar o histórico e o status dos meus pedidos.
- Como cliente, quero editar um pedido enquanto ele aguarda análise e cancelá-lo enquanto ainda não estiver em execução.
- Como cliente, quero consultar os dados de um contrato de crédito vinculado ao meu pedido, quando houver.

## Agente

- Como agente, quero consultar os pedidos pendentes para avaliar solicitações de aluguel.
- Como agente, quero aprovar ou reprovar um pedido registrando a justificativa e a data da análise.
- Como agente, quero cadastrar e manter os automóveis e consultar os clientes envolvidos nos pedidos.

## Agente bancário

- Como agente bancário, quero conceder um contrato de crédito a um pedido aprovado, informando valor, prazo e situação.
- Como agente bancário, quero atualizar ou excluir contratos sob minha responsabilidade.

## Administrador

- Como administrador, quero manter os cadastros de clientes, automóveis e agentes.
- Como administrador, quero consultar, atualizar e excluir contratos de crédito para apoiar a gestão do sistema.

## Restrições observáveis

- Cada cliente acessa e altera somente seus próprios pedidos.
- Um pedido só pode ser avaliado quando está em análise; a avaliação registra o agente responsável.
- Pedidos cancelados não podem ser aprovados nem associados a contratos em execução.
- Um agente do tipo empresa não pode conceder contratos de crédito.
- Um cliente pode ter até três rendimentos associados.
- A exclusão de clientes, agentes ou automóveis vinculados a registros históricos é impedida para preservar as associações.
