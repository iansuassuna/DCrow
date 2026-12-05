# Padrão de código do DCrow

Regras para todo o código Java do projeto. O objetivo é que qualquer integrante do grupo consiga ler e mexer em qualquer parte.

## Nomes

- Tudo em português e sem acentos: `GerenciadorFretes`, `calcularValorTotal`, `dataVencimento`.
- Classes e enums em `PascalCase`; métodos, atributos e variáveis em `camelCase`.
- Constantes em `MAIUSCULAS_COM_UNDERLINE`, sempre `static final`.
- Pacotes em minúsculas, um por assunto: `usuarios`, `servidores`, `fretes`, `pagamentos`, `ui`.
- Métodos começam com verbo: `fretar`, `listarDisponiveis`, `buscarPorId`, `calcularFaturamento`.
- Métodos que respondem sim/não começam com `esta`, `tem` ou `foi`: `estaDisponivel()`, `temSaldo()`, `foiPago()`.

## Organização das classes

- Ordem dentro da classe: constantes, atributos, construtor, métodos de regra, getters e setters.
- Atributos sempre `private` (ou `protected` quando as subclasses precisam). Nada de atributo `public`.
- Dependências recebidas no construtor (outros gerenciadores) são `final`.
- Só crie setter quando fizer sentido mudar o valor livremente. Mudanças com regra viram métodos com nome de ação (`fretar`, `debitar`, `encerrar`), nunca um `setStatus` genérico.
- Getters e setters simples podem ficar em uma linha: `public int getId() { return id; }`.

## Padrões do projeto

- Cada conjunto de objetos tem um `Gerenciador<Coisa>`, que guarda a lista e gera os ids (`proximoId`).
- Estados fixos são `enum` (`StatusServidor`, `StatusContrato`), nunca `String`.
- Erros que o usuário pode causar (senha errada, saldo insuficiente, servidor indisponível) usam exceções próprias checadas, como `FreteException` e `PagamentoException`, que estendem `Exception`.
- Erros de programação (chamar um método no estado errado) usam `IllegalStateException` ou `IllegalArgumentException`.
- Valide tudo antes de alterar qualquer estado.
- Compare objetos com `equals`. Use `==` só para tipos primitivos e enums.
- Regras de negócio ficam nas classes de domínio. As telas (pacote `ui`) só leem dados do usuário, chamam os gerenciadores e mostram o resultado.

## O que não usar

Para manter o código no nível da disciplina:

- Lambdas (`x -> ...`) e method references (`Classe::metodo`).
- Streams (`.stream()`, `.filter()`, `.map()`, `.forEach()`). Use `for` ou `for-each` e monte o resultado num `new ArrayList<>()`.
- `var`, `record`, `Optional`, classes anônimas e classes internas.
- `switch` com seta (`case 1 -> ...`). Use o `switch` tradicional com `break`.
- `instanceof` com variável (`if (u instanceof Gestor g)`). Use `instanceof` e depois o cast.
- Threads, reflexão e generics próprios (usar `List<Servidor>` pode; criar `class Caixa<T>` não).

## Comentários

- Comente pouco. O nome da classe e do método deve explicar o que ele faz.
- Comente só o que não é óbvio: a regra de negócio que o código aplica (`// RN04`) ou o motivo de uma decisão.
- Não comente o que a linha já diz (`// soma o total`).

## Formatação

- Indentação de 4 espaços.
- Chave de abertura na mesma linha: `if (x) {`.
- Sempre use chaves em `if`, `for` e `while`, mesmo com uma linha só.
- Uma classe pública por arquivo.
