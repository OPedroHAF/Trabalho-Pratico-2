# Evolução da modelagem

Os arquivos `Diagrama_de_classes.jpg` e `Diagrama_de_Pacotes.jpg` preservam a modelagem inicial. Os diagramas PlantUML desta pasta descrevem a versão final do protótipo e podem ser renderizados com qualquer ferramenta compatível com PlantUML.

## Incremento inicial

- Os diagramas de classes e pacotes registram a linha de base da modelagem.
- As imagens originais foram mantidas no repositório, sem substituição pelos arquivos finais.

## Modelo final

- **Casos de uso:** detalha os fluxos de cliente, agente, agente bancário e administrador.
- **Classes:** consolida automóveis, pedidos, avaliações, contratos e seus estados junto aos dados de cliente, agente, endereço e rendimentos.
- **Pacotes:** registra a separação da interface React, API MVC, serviços, repositórios, modelos e segurança.
- **Componentes:** mostra a comunicação entre interface, API REST, regras de negócio, MongoDB e o serviço externo de localidades.
- As regras representadas incluem limite de três rendimentos, avaliação exclusiva por agentes, crédito concedido por bancos e preservação de pedidos cancelados.

## Arquivos finais

- `diagrama-casos-de-uso.puml`
- `diagrama-de-classes-final.puml`
- `diagrama-de-pacotes-final.puml`
- `diagrama-de-componentes.puml`
- `historias-de-usuario.md`
