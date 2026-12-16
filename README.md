# Rateio Fácil

![Banner do Rateio Fácil](images/split_banner.jpeg)

O **Rateio Fácil** é um aplicativo Android para dividir despesas em grupo. Você escolhe quem participa de cada gasto e o app calcula quanto cabe a cada pessoa.

## Funcionalidades

- **Cadastro de pessoas** — Cadastre participantes, edite nomes e reutilize a lista em novos rateios.
- **Organização por evento** — Crie um rateio para cada viagem, jantar ou encontro. Na lista de rateios, consulte o total e a quantidade de participantes de cada grupo.
- **Divisão por despesa** — Informe a descrição e o valor em reais. Divida o gasto igualmente entre todos ou selecione apenas quem participou daquela despesa.
- **Resumo individual** — Confira o total do grupo e quanto cada pessoa deve pelas despesas das quais participou.
- **Correção de lançamentos** — Edite valores, descrições ou participantes e acompanhe o recálculo do resumo. Também é possível excluir lançamentos ou um rateio inteiro.

Os dados ficam salvos no próprio aparelho e podem ser consultados sem conexão com a internet.

## Exemplo de rateio

Ana, Bruno e Carla dividiram um jantar de R$ 120,00. Só Ana e Bruno pediram bebidas, que custaram mais R$ 30,00. Para registrar essa diferença, crie um lançamento para o jantar com todos e outro para as bebidas selecionando apenas Ana e Bruno.

| Participante | Jantar | Bebidas | Total por pessoa |
| --- | ---: | ---: | ---: |
| Ana | R$ 40,00 | R$ 15,00 | **R$ 55,00** |
| Bruno | R$ 40,00 | R$ 15,00 | **R$ 55,00** |
| Carla | R$ 40,00 | — | **R$ 40,00** |
| **Total** | **R$ 120,00** | **R$ 30,00** | **R$ 150,00** |

## Como executar

Abra a pasta [app](app/) no Android Studio, aguarde a sincronização do Gradle e execute o módulo `app` em um aparelho ou emulador com Android 13 (API 33) ou superior.

## Participantes do projeto

- [Gustavo Rodrigues](https://www.linkedin.com/in/gustavo-rodrigues-644a35192/)
- [Ronnildo Rodrigues](https://www.linkedin.com/in/ronnildo-rodrigues/)

## Licença

Este projeto usa a [licença MIT](LICENSE).
