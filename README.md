# DCrow

Sistema de gestão de data center feito em Java. Administra servidores (dedicado, GPU e storage), racks, aluguel de servidores por contrato de frete, pagamentos (Pix, cartão e saldo), chamados de suporte, alertas de monitoramento, controle remoto e relatórios.

Há dois tipos de usuário:

- **Gestor**, que administra o data center.
- **Cliente** (pessoa física ou jurídica), que aluga servidores e abre chamados.

O programa tem duas formas de abrir: **interface gráfica** (janelas) e **console** (texto).

---

## Requisitos

- **JDK 17 ou mais novo**, por exemplo o [Temurin](https://adoptium.net).
- Nenhuma biblioteca externa. Não precisa de Maven nem de Gradle.

Para conferir a instalação, rode no terminal:

```
java -version
javac -version
```

Os dois comandos precisam responder com uma versão.

---

## Como rodar

### 1. Compilar

Abra o terminal dentro da pasta `DCrow-main` e rode:

**Windows (CMD ou PowerShell)**

```
mkdir out
dir /s /b src\*.java > fontes.txt
javac -encoding UTF-8 -d out @fontes.txt
```

**Linux / macOS**

```
mkdir -p out
javac -encoding UTF-8 -d out $(find src -name '*.java')
```

### 2. Executar

| Modo | Comando |
|------|---------|
| Interface gráfica | `java -cp out SistemaGrafico` |
| Console (texto) | `java -cp out Sistema` |

> **Importante:** execute sempre de dentro da pasta `DCrow-main`. O programa salva os dados na pasta `dados`, criada no diretório de onde você roda. Se rodar de outro lugar, ele não encontra os dados salvos e cria tudo de novo.

### Alternativa: IntelliJ IDEA

1. Abra a pasta `DCrow-main` (File > Open).
2. Em File > Project Structure > Project, escolha um JDK instalado (o projeto veio configurado para o "openjdk-27", que você talvez não tenha).
3. Clique com o botão direito em `src/SistemaGrafico.java` (ou `src/Sistema.java`) e escolha **Run**.

---

## Primeiro acesso

Na primeira execução o programa cria dados de exemplo (3 servidores e 2 racks) e estes usuários:

| Perfil | E-mail | Senha |
|--------|--------|-------|
| Gestor | `maria@dcrow.com` | `admin` |
| Cliente (PF) | `joao@exemplo.com` | `123` |

O cliente João começa com R$ 2.000 de saldo.

Você também pode criar um novo cliente pela opção **Cadastrar-se como cliente**, informando CPF (pessoa física) ou CNPJ (pessoa jurídica).

---

## Como usar (resumo)

**Como cliente:** entre, veja os servidores disponíveis, contrate um servidor por período (frete), pague com Pix, cartão ou saldo, abra chamados de suporte e envie comandos remotos ao servidor contratado.

**Como gestor:** entre e use o painel para cadastrar servidores e racks, mover servidores entre racks, acompanhar o monitoramento e os alertas, gerenciar contratos, pagamentos e chamados, e gerar relatórios (faturamento, ocupação e erros críticos).

No console, navegue digitando o número da opção do menu e Enter. `0` sai ou volta.

---

## Dados salvos

Os dados ficam em arquivos de texto na pasta `dados/`, atualizados automaticamente enquanto você usa o programa.

- Para **resetar tudo** e voltar aos dados de exemplo, feche o programa e apague a pasta `dados`.
- Se aparecer "Erro ao carregar os dados", corrija ou apague a pasta `dados` e abra de novo. O programa para de propósito nesse caso, para não sobrescrever seus arquivos com dados vazios.

---

## Estrutura do projeto

```
src/
├── Sistema.java            # ponto de entrada: console
├── SistemaGrafico.java     # ponto de entrada: interface gráfica
├── usuarios/               # Gestor, Cliente (PF/PJ)
├── autenticacao/           # login
├── servidores/             # servidores, racks, inventário
├── fretes/                 # contratos de aluguel
├── pagamentos/             # Pix, cartão, saldo
├── chamados/               # suporte
├── monitoramento/          # alertas e histórico
├── controle/               # comandos remotos
├── relatorios/             # faturamento, ocupação, erros críticos
├── persistencia/           # leitura e gravação em arquivos
└── ui/                     # telas (console e Swing)
```

---

## Problemas comuns

| Erro | Causa e solução |
|------|-----------------|
| `'javac' não é reconhecido` | O JDK não está instalado ou não está no PATH. Instale o JDK e reabra o terminal. |
| `Could not find or load main class` | Você não compilou, ou não está dentro de `DCrow-main`. Compile de novo e use `-cp out`. |
| Acentos quebrados no terminal Windows | Rode `chcp 65001` antes de executar. |
| Janela não abre (modo gráfico) | O ambiente precisa de tela. Use o modo console (`Sistema`) em servidores sem interface gráfica. |
