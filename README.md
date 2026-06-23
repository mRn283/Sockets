# Trabalho de Sistemas Distribuídos - Sockets

Este repositório contém a resolução da lista de exercícios de Sistemas Distribuídos (Disciplina CC57E), focada na implementação de arquiteturas Cliente-Servidor utilizando **Sockets em Java**.

### 📄 Documentação Técnica Detalhada

Para uma visão detalhada sobre **onde e como os sockets e concorrência foram utilizados** na solução de cada exercício, consulte o arquivo de documentação dedicado:
👉 **[Documentação de Sockets](file:///c:/Users/GABRIEL%20VIEIRA/Desktop/ExerciciosSockets/DOCUMENTACAO_SOCKETS.md)**


## 📌 Pré-requisitos

Para compilar e executar os exercícios, necessita de ter instalado no seu computador:
- **Java Development Kit (JDK)** (versão 8 ou superior).
- Um terminal/linha de comandos ou uma IDE (como Visual Studio Code, Eclipse ou IntelliJ).

---

## 🛠️ Instruções Gerais de Compilação e Execução

Para facilitar a execução, cada exercício agora possui o seu próprio **cliente de teste dedicado (`ClienteTeste.java`)** pré-configurado na porta correspondente ao seu respectivo servidor.

### Como compilar tudo a partir da raiz:

Se estiver na pasta raiz do projeto, você pode compilar todos os exercícios de uma vez executando:

```bash
javac Exercicio1/*.java Exercicio2/*.java Exercicio3/*.java Exercicio4/*.java Exercicio5/*.java Exercicio6/*.java Exercicio7/*.java
```

---

## 🚀 Como Executar Cada Exercício

### Exercício 1: Servidor de Fortunes (Biscoito da Sorte)
O servidor gere uma lista de frases inspiradoras e permite interações via comandos de texto.
- **Porta:** `5001`
- **Como executar:**
  1. Navegue até a pasta: `cd Exercicio1`
  2. Inicie o servidor: `java ServidorFortune`
  3. Em outro terminal na mesma pasta, inicie o cliente: `java ClienteTeste`
- **Comandos suportados:**
  - `GET-FORTUNE`: Retorna uma frase aleatória.
  - `ADD-FORTUNE <frase>`: Adiciona uma nova frase.
  - `UPD-FORTUNE <pos> <frase>`: Atualiza a frase no índice especificado.
  - `LST-FORTUNE`: Lista todas as frases e seus índices.

### Exercício 2: Calculadora / Sequência de Inteiros
Recebe uma sequência de números, um operador matemático, e devolve o resultado final.
- **Porta:** `5002`
- **Como executar (a partir da raiz):**
  1. Inicie o servidor: `java Exercicio2.ServidorInteiros`
  2. Em outro terminal, inicie o cliente: `java Exercicio2.ClienteTeste`
- **Como testar:** O cliente solicitará que você insira os números um por um. Ao terminar, aperte Enter em branco e depois insira o operador matemático desejado (`+`, `-`, `*` ou `/`).

### Exercício 3: Jogo da Forca Remoto
Um jogo da forca simples onde a palavra a adivinhar está guardada no servidor.
- **Porta:** `5003`
- **Como executar (a partir da raiz):**
  1. Inicie o servidor: `java Exercicio3.ServidorForca`
  2. Em outro terminal, inicie o cliente: `java Exercicio3.ClienteTeste`
- **Como testar:** O cliente mostrará o tamanho da palavra e os erros. Digite uma letra de cada vez conforme solicitado pelo prompt.

### Exercício 4: Instituição Financeira (Banco)
Simula um servidor bancário que aceita ligações concorrentes.
- **Porta:** `5004`
- **Como executar (a partir da raiz):**
  1. Inicie o servidor: `java Exercicio4.ServidorBanco`
  2. Em outro terminal, inicie o cliente: `java Exercicio4.ClienteTeste`
- **Comandos suportados:**
  - `SALDO <conta>`: Consulta o saldo (Ex: `SALDO TESTE`).
  - `DEP <conta> <valor>`: Efetua um depósito (Ex: `DEP Teste 50.5`).
  - `SAQ <conta> <valor>`: Efetua um saque.
  - `SAIR`: Termina a ligação.

### Exercício 5: Rede de Lojas de Departamento
Um servidor centralizado que contabiliza ocorrências diárias (compras e vendas) de várias filiais de forma concorrente.
- **Porta:** `5005`
- **Como executar (a partir da raiz):**
  1. Inicie o servidor: `java Exercicio5.ServidorLojas`
  2. Em outro terminal, inicie o simulador de filiais: `java Exercicio5.SimuladorFiliais`
  3. (Opcional) Para interações manuais, inicie o cliente de teste: `java Exercicio5.ClienteTeste`
- **Como testar:** O simulador executa 5 conexões concorrentes que simulam 1500 transações de compra e venda cada, com delays aleatórios realistas. O cliente de teste manual permite enviar transações personalizadas para a central.

### Exercício 6: Servidor de Ficheiros
Permite a transferência de ficheiros (Upload e Download) através de Sockets usando streams binárias.
- **Porta:** `5006`
- **Como executar (a partir da raiz):**
  1. Inicie o servidor: `java Exercicio6.ServidorArquivos`
  2. Em outro terminal, inicie o cliente: `java Exercicio6.ClienteTeste`
- **Como testar:** O cliente de teste dedicado permite que você selecione a opção de fazer **UPLOAD** ou **DOWNLOAD** de um arquivo real, realizando a transmissão de bytes binários de forma interativa.

### Exercício 7: Chat Simples utilizando Multicast
Uma aplicação de Chat P2P (Peer-to-Peer) interativo baseada em UDP (Grupos Multicast).
- **IP Multicast:** `224.1.1.1` | **Porta:** `5007`
- **Novos Recursos:**
  - Escolha de apelido (nickname) na inicialização.
  - Filtro inteligente para diferenciar suas próprias mensagens enviadas das recebidas.
  - Notificações automáticas no chat quando membros entram (`[ENTROU]`) ou saem (`[SAIU]`).
- **Como executar (a partir da raiz):**
  1. Abra 2 ou mais terminais.
  2. Em cada um deles, execute: `java Exercicio7.ClienteTeste`
  3. Tudo o que escrever num terminal será enviado instantaneamente para todos os outros no mesmo grupo Multicast. Digite `sair` para sair do chat e notificar os demais integrantes.

---