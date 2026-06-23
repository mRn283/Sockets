# Documentação Geral do Projeto: Sockets em Java

Este documento descreve detalhadamente a arquitetura de rede e o uso de **Sockets** nos sete exercícios que compõem este projeto de Sistemas Distribuídos. 

O projeto foi construído utilizando a API padrão de rede do Java (`java.net`), explorando diferentes modelos de concorrência, protocolos de transporte (TCP e UDP) e formatos de transmissão de dados.

---

## Detalhamento das Soluções com Sockets

### Exercício 1: Servidor de Fortunes (Biscoito da Sorte)
* **Modelo de Sockets**:
  * O servidor inicializa um `ServerSocket` na porta `5001`.
  * No loop de aceitação (`serverSocket.accept()`), cada nova conexão gera uma instância de `Socket` que é imediatamente passada para uma nova `Thread` executora.
  * O protocolo de comunicação é orientado a comandos de texto estruturados (`GET-FORTUNE`, `ADD-FORTUNE`, `UPD-FORTUNE`, `LST-FORTUNE`), processados através de buffers de linha (`readLine()`).
* **Concorrência e Compartilhamento de Dados**:
  * Como múltiplas threads leem e escrevem na lista de frases compartilhada, utilizou-se a estrutura concorrente `CopyOnWriteArrayList` da biblioteca `java.util.concurrent` para garantir a integridade dos dados sem a necessidade de blocos pesados de sincronização (`synchronized`).

---

### Exercício 2: Calculadora / Sequência de Inteiros
 
* **Modelo de Sockets**:
  * Utiliza `ServerSocket` na porta `5002`.
  * Funciona de maneira **sequencial (monothread)**. O servidor aceita a conexão, consome todas as linhas enviadas pelo cliente até detectar uma linha em branco (indicadora de fim de envio) e lê o operador aritmético na última posição.
  * Uma vez computado o resultado, a resposta é transmitida via `PrintWriter` e a conexão é imediatamente fechada, liberando o servidor para o próximo ciclo de `accept()`.

---

### Exercício 3: Jogo da Forca Remoto
* **Modelo de Sockets**:
  * Utiliza `ServerSocket` na porta `5003`.
  * Embora seja executado em um modelo de thread única para simplificação do estado da partida, a conexão permanece **persistente**. O socket do cliente não é fechado a cada requisição; em vez disso, o jogo flui de forma síncrona dentro da mesma conexão em um loop `while(rodadaAtiva)`.
  * O servidor mantém o estado do jogo (a palavra secreta, letras descobertas e quantidade de erros) e interage enviando strings informativas e recebendo a letra digitada pelo cliente.

---

### Exercício 4: Instituição Financeira (Banco)
* **Modelo de Sockets**:
  * Escuta na porta `5004` com `ServerSocket`.
  * Suporta acesso concorrente de múltiplos clientes por meio do disparo de novas Threads para cada conexão aceita.
* **Garantia de Consistência Distribuída (Sincronização)**:
  * Como diferentes clientes (threads) podem tentar alterar o saldo da mesma conta bancária simultaneamente, a aplicação adota dois mecanismos críticos de segurança de concorrência:
    1. `ConcurrentHashMap` para armazenamento na memória principal.
    2. Bloqueio sincronizado refinado em nível de conta usando a String do identificador de conta internada: `synchronized (conta.intern())`. Isso evita que operações em contas distintas fiquem bloqueadas umas pelas outras, garantindo exclusão mútua apenas quando operando sob a mesma conta.

---

### Exercício 5: Rede de Lojas de Departamento
* **Modelo de Sockets**:
  * O servidor roda na porta `5005` e aceita múltiplas conexões de rede paralelamente.
  * O SimuladorFiliais.java cria 5 threads clientes simultâneas. Cada thread cliente abre seu próprio `Socket` TCP dedicado direto para o servidor central e envia 1500 transações de compra e venda simuladas em tempo real.
  * O servidor recebe estas mensagens concorrentemente através de threads individuais de escuta e incrementa o total global usando uma variável atômica e thread-safe: `AtomicInteger`.

---

### Exercício 6: Servidor de Ficheiros (Arquivos)
* **Modelo de Sockets**:
  * Roda na porta `5006` com concorrência por thread.
  * **Comunicação Binária Avançada**: Diferente dos exercícios anteriores que trabalham com caracteres legíveis e quebras de linha (`\n`), a transferência de arquivos utiliza streams binários puros: `DataInputStream` e `DataOutputStream`.
  * **Protocolo de Upload/Download**:
    * **Upload**: O cliente envia o comando de texto `UPLOAD <nome_arquivo>` formatado em UTF (`writeUTF()`), seguido pelo tamanho do arquivo em bytes (`writeLong()`). O servidor lê esses cabeçalhos estruturados e abre um loop para ler pacotes binários do socket (`in.read(buffer)`) em blocos de até `4096 bytes`, salvando-os diretamente em um arquivo local através de um `FileOutputStream`.
    * **Download**: O servidor lê a requisição, envia um booleano de confirmação se o arquivo existe, seguido pelo tamanho do arquivo, e escreve os blocos binários direto no `OutputStream` do socket.

---

### Exercício 7: Chat Simples utilizando Multicast UDP
* **Modelo de Sockets**:
  * Este exercício implementa uma comunicação **UDP multicast (sem conexão direta)**, diferindo radicalmente dos outros seis.
  * Em vez de `Socket` e `ServerSocket` (TCP), utiliza `MulticastSocket` na porta `5007` e pacotes encapsulados `DatagramPacket`.
  * O host associa-se ao endereço IP lógico do grupo multicast (`224.1.1.1`) através do método `joinGroup(...)` na interface de rede ativa do sistema operacional (`NetworkInterface`). O nome do adaptador de rede físico selecionado pelo Java é impresso no console durante a inicialização para facilitar a resolução de problemas de comunicação.
* **Concorrência P2P e Protocolo Customizado**:
  * Para permitir que cada nó receba e envie mensagens de forma assíncrona, cada cliente possui:
    1. Uma **Thread de Recepção**: Loop infinito bloqueado em `socket.receive(packet)`. Quando um pacote UDP chega no grupo multicast, ele é decodificado e processado com base no protocolo estruturado.
    2. Uma **Thread Principal (Envio)**: Lê as mensagens inseridas pelo usuário local via console (`nextLine()`), encapsula os dados e os envia ao grupo multicast.
  * **Estrutura do Protocolo de Carga Útil (Payload)**:
    As mensagens enviadas pelo grupo seguem o padrão estruturado: `clientId;apelido;mensagem/tag`.
    * **UUID (`clientId`)**: Usado para filtrar e descartar mensagens locais na thread de recepção (evitando duplicidade com o print de envio local, resolvendo de forma portável o eco de loopback multicast do sistema operacional).
    * **Apelidos Personalizados**: Permite identificar qual usuário enviou a mensagem, imprimindo `[<Apelido>]: <mensagem>`.
    * **Notificação de Presença (Entrada/Saída)**: O cliente dispara mensagens especiais com a tag `[ENTROU]` e `[SAIU]` ao entrar e sair da aplicação. A thread de recepção dos outros clientes processa essas tags e exibe avisos do sistema como `*** <Apelido> entrou/saiu do chat ***`.

---

## 🛠️ Padrões e Boas Práticas Adotados na Implementação de Sockets

1. **Uso de Try-With-Resources**:
   Tanto no lado cliente como no servidor, Sockets e streams associados implementam a interface `AutoCloseable`. A estrutura `try (...)` garante que as conexões de rede e descritores de arquivo do sistema operacional sejam liberados imediatamente após o encerramento do bloco ou em caso de exceções (`IOException`).
2. **Bufferização de Streams**:
   Para otimizar o rendimento da rede TCP e evitar chamadas de sistema excessivas, a leitura de texto é realizada utilizando `BufferedReader`, que acumula dados de rede em memória antes de entregá-los à lógica da aplicação.
3. **Gerenciamento Seguro de Concorrência**:
   O uso de variáveis de controle concorrente como `AtomicInteger` (Exercício 5) e locks baseados em strings internadas `conta.intern()` (Exercício 4) evitam problemas clássicos de condições de corrida (*race conditions*) em servidores multi-threaded.
4. **Isolamento de Processos de I/O**:
   Em aplicações que dependem de leitura de teclado e rede simultâneas (como o Chat Multicast no Exercício 7 e os servidores concorrentes), threads separadas são empregadas de modo que uma operação de leitura de I/O bloqueante (como aguardar mensagem da rede ou digitação no terminal) não congele a execução do resto do programa.
