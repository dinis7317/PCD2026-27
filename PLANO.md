# Plano de Implementação Passo a Passo — IscoT (PCD 2026/27)

Este guia está ordenado **de uma ponta à outra** (da base até ao fecho) para nunca teres ficheiros por compilar a meio e poderes testar em segurança antes de avançar.

> **Regras de ouro a respeitar sempre:**
> 1. **Zero `java.util.concurrent`** (`BlockingQueue`, `CountDownLatch`, `ReentrantLock`, `Semaphore`, `AtomicInteger`, etc. são proibidos). Usa apenas `synchronized`, `wait()`, `notifyAll()` e o vosso `ModifiedCountdownLatch`.
> 2. **Não alterar os enums base** (`Type.java`, `Areas.java`, `AirConditioningMode.java`).
> 3. As **Fases 1, 2 e 3** (GUI e classes base de eventos) já estão feitas. Começamos a fechar a base de eventos/coordenação e seguimos até à Fase 8.

---

## Etapa 1 — Fechar Eventos e Coordenação (Sem Sockets ainda)

### Passo 1.1 — `src/iscot/coordination/ModifiedCountdownLatch.java`
**Objetivo:** Cumprir exatamente a API da secção 2.2 do enunciado e corrigir o *timeout*.
- **O que fazer dentro da classe:**
  1. Mudar o nome do método `countDown()` para `countdown()` (com `d` minúsculo, como está no enunciado).
  2. Reescrever o `await(int waitPeriod)` com cálculo de prazo final (`deadline`) para não ficar preso para sempre quando um cliente falha:
     - Guardar `long deadline = System.currentTimeMillis() + waitPeriod;` e `long restante = waitPeriod;`.
     - Fazer `while (count > 0 && restante > 0) { wait(restante); restante = deadline - System.currentTimeMillis(); }`.
  3. Manter `getCount()` `synchronized` (vai servir para saber se todos responderam `count == 0` ou se houve *timeout* `count > 0`).

### Passo 1.2 — `src/iscot/event/Event.java`
**Objetivo:** Identificar cada evento de forma única e saber facilmente o nome do seu tópico.
- **O que fazer dentro da classe:**
  1. Adicionar um contador estático `private static int nextId = 1;` e um método `private static synchronized int gerarId() { return nextId++; }`.
  2. Adicionar o atributo `private final int eventId;` inicializado no construtor com `this.eventId = gerarId();` e criar `public int getEventId()`.
  3. Criar o método `public String getTopicName() { return this.getClass().getSimpleName(); }` (assim qualquer `LightSensorEvent` sabe que o seu tópico é `"LightSensorEvent"`, qualquer `AreaLightingOrderEvent` sabe que o seu tópico é `"AreaLightingOrderEvent"`, etc.).

### Passo 1.3 — `src/iscot/event/RegistrationEvent.java`
**Objetivo:** Levar ao servidor a `Area`, o `Type` base (sem mexer no enum `Type.java`) e o nome concreto do dispositivo (`TipoDispositivo` passado no `main`).
- **O que fazer dentro da classe:**
  1. Adicionar o campo `private final String deviceName;` (ex.: `"Light"`, `"ArCondicionado"`, `"LightSensor"`, `"LightingDecider"`...).
  2. Atualizar o construtor para `public RegistrationEvent(Areas area, Type tipoCliente, String deviceName)`.
  3. Criar o getter `public String getDeviceName()`.

### Passo 1.4 — `src/iscot/event/ReceptionConfirmationMessage.java`
**Objetivo:** Servir tanto para confirmar o consumo do evento no servidor (avançar o `ModifiedCountdownLatch` na Fase 7) como para a confirmação de execução (Fase 8 / Extra).
- **O que fazer dentro da classe:**
  1. Adicionar os atributos `private final int eventId;`, `private final String topicName;`, `private final String event;`, `private final int deviceId;` e `private final String status;` (`"OK"` ou `"NOK"`).
  2. Criar o construtor com esses campos e os respetivos getters.
  3. Implementar o `toString()` no formato pedido na secção 2.3 do enunciado (`{ event: "...", deviceId: "...", status: "OK"/"NOK" }`).

---

## Etapa 2 — Construir o Servidor (Filas, Tópicos e Ligações)

### Passo 2.1 — `src/iscot/server/TopicQueue.java`
**Objetivo:** Criar o buffer (fila FIFO bloqueante) de **um tópico**, feito de raiz sem `java.util.concurrent`.
- **O que fazer dentro da classe:**
  1. Criar `private final LinkedList<Event> fila = new LinkedList<>();`.
  2. `public synchronized void put(Event evento)`: adiciona no fim (`fila.addLast(evento)`) e chama `notifyAll()`.
  3. `public synchronized Event peekBlocking() throws InterruptedException`: enquanto `fila.isEmpty()`, chama `wait()`. Quando acordar e tiver elementos, devolve `fila.getFirst()` (**sem remover ainda**, porque o evento só sai da fila depois do consumo!).
  4. `public synchronized void removeHead()`: se `!fila.isEmpty()`, faz `fila.removeFirst()`.

### Passo 2.2 — `src/iscot/server/TopicManager.java`
**Objetivo:** Ser o cérebro do *Message Broker* no servidor — validar dispositivos, guardar as filas e subscritores de cada tópico e gerir o `ModifiedCountdownLatch` de cada evento.
- **O que fazer dentro da classe:**
  1. **Tabela de tipos válidos e subscrições:**
     Criar um método `isValidDevice(String deviceName, Type tipo)` e `getSubscribedTopics(String deviceName)`:
     - Sensores válidos (`"LightSensor"`, `"TemperatureSensor"`, `"HumiditySensor"`, `"GroundMoistureSensor"`) → tipo `SENSOR`, subscrevem `[]` (nenhum tópico).
     - Decisores válidos:
       - `"LightingDecider"` → subscreve `["LightSensorEvent"]`
       - `"TemperatureDecider"` → subscreve `["TemperatureSensorEvent"]`
       - `"VentilationDecider"` → subscreve `["HumiditySensorEvent"]`
       - `"IrrigationDecider"` → subscreve `["GroundMoistureSensorEvent"]`
     - Atuadores válidos:
       - `"Light"` → subscreve `["AreaLightingOrderEvent"]`
       - `"Ventilator"` → subscreve `["AreaVentilationOrderEvent"]`
       - `"Irrigator"` → subscreve `["AreaIrrigationOrderEvent"]`
       - `"ArCondicionado"` → subscreve `["AreaTemperatureOrderEvent", "AreaVentilationOrderEvent"]` *(os dois!)*
     - Qualquer outro nome devolve inválido (para o servidor recusar a ligação!).
  2. **Classe interna (ou auxiliar) `Topic`:**
     Cada `Topic` tem:
     - `TopicQueue queue = new TopicQueue()`
     - `List<ClientHandler> subscribers = new ArrayList<>()` (acessos sempre `synchronized`)
     - `Event currentEvent` e `ModifiedCountdownLatch currentLatch`
     - `int okCount` (para contar quantos responderam `"OK"` na Fase 8)
     - **Uma Thread Dispatcher** (`run()` em `while (true)`):
       1. `Event e = queue.peekBlocking();`
       2. Filtra `subscribers`: se `e instanceof HighLevelOrderEvent`, escolhe apenas os `ClientHandler` cuja `area == e.getArea()`; se for `SensorEvent`, escolhe todos os decisores subscritos nesse tópico (ou da mesma área, caso queiram filtrar).
       3. Se a lista filtrada estiver vazia (`size == 0`), remove logo da fila (`queue.removeHead()`) para não bloquear, ou aguarda conforme preferirem; se `size > 0`:
          - Cria `currentLatch = new ModifiedCountdownLatch(interessados.size())` e guarda `currentEvent = e`.
          - Envia `e` a cada `ClientHandler` interessado (`handler.send(e)` — se algum falhar por ter desligado, faz logo `currentLatch.countdown()`).
          - Chama `currentLatch.await(TIMEOUT_MS)` (ex.: `5000` ms).
          - Se `currentLatch.getCount() == 0`, imprime na consola do servidor que todos os clientes confirmaram o evento com sucesso; caso contrário, imprime aviso de *timeout*.
          - Faz `queue.removeHead()` e limpa `currentEvent = null`.
  3. **Métodos públicos do `TopicManager`:**
     - `subscribe(ClientHandler handler, String deviceName)`: inscreve o cliente nos tópicos devolvidos por `getSubscribedTopics(deviceName)`.
     - `unsubscribeAll(ClientHandler handler)`: remove o cliente de todos os tópicos quando se desliga.
     - `publish(Event evento)`: obtém (ou cria) o `Topic` de `evento.getTopicName()` e chama `topic.queue.put(evento)`.
     - `confirm(ReceptionConfirmationMessage msg)`: procura o `Topic` de `msg.getTopicName()` e, de forma `synchronized`, se `currentEvent != null && currentEvent.getEventId() == msg.getEventId()`, regista o `status` e chama `currentLatch.countdown()`.

### Passo 2.3 — `src/iscot/server/IscotServer.java`
**Objetivo:** Ligar o `TopicManager` ao servidor principal.
- **O que fazer dentro da classe:**
  1. Adicionar o atributo `private final TopicManager topicManager = new TopicManager();`.
  2. Adicionar o getter `public TopicManager getTopicManager() { return topicManager; }`.

### Passo 2.4 — `src/iscot/server/ClientHandler.java`
**Objetivo:** Registar o cliente, encaminhar o que ele envia para o `TopicManager` e limpar tudo se ele desligar.
- **O que fazer dentro da classe:**
  1. **Apagar** a linha 39 (`BufferedReader br = ...`).
  2. No método `registar()`:
     - Verificar se o objeto lido é `RegistrationEvent`, se `reg.getArea() != null`, `reg.getType() != null` e se `server.getTopicManager().isValidDevice(reg.getDeviceName(), reg.getType())`.
     - Se falhar alguma validação: `send(-1); return false;`.
     - Se for válido: guardar `tipoCliente`, `area` e `deviceName`, chamar `server.getTopicManager().subscribe(this, reg.getDeviceName())`, e enviar `send(deviceId)`.
  3. No `run()`, logo a seguir ao `registar()`, fazer o ciclo principal de leitura:
     ```java
     while (true) {
         Object recebido = in.readObject();
         if (recebido instanceof SensorEvent || recebido instanceof HighLevelOrderEvent) {
             server.getTopicManager().publish((Event) recebido);
         } else if (recebido instanceof ReceptionConfirmationMessage msg) {
             server.getTopicManager().confirm(msg);
         }
     }
     ```
  4. No bloco `finally`: chamar `server.getTopicManager().unsubscribeAll(this);` antes de fechar o `socket`.

---

## Etapa 3 — Criar a Classe "Mãe" dos Clientes

### Passo 3.1 — Criar `src/iscot/client/AbstractClient.java`
**Objetivo:** Centralizar os 4 argumentos do `main`, a ligação por `Socket`, o registo automático e a thread de escuta.
- **O que fazer dentro da classe:**
  1. Atributos `protected`: `String ip`, `int port`, `Areas area`, `Type tipoCliente`, `String deviceName`, `int deviceId`. Privados: `Socket socket`, `ObjectOutputStream out`, `ObjectInputStream in`.
  2. Método estático utilitário `public static Areas parseArea(String texto)`:
     - Aceita tanto português do enunciado (`"sala"` → `LivingRoom`, `"quarto"`/`"querto"` → `BedRoom`, `"cozinha"` → `Kitchen`, `"wc"` → `WC`, `"jardim"` → `Garden`, *case-insensitive*) como os nomes em inglês do enum (`Areas.valueOf(...)`). Se não existir, devolve `null`.
  3. Método `public boolean connect()`:
     - Abre `new Socket(ip, port)`, cria `ObjectOutputStream` (com `flush()`) e `ObjectInputStream`.
     - Envia `new RegistrationEvent(area, tipoCliente, deviceName)`.
     - Lê `int id = (int) in.readObject()`. Se `id == -1`, imprime `"Ligação recusada pelo servidor"` e fecha o socket (`return false`). Senão guarda `this.deviceId = id` e devolve `true`.
  4. Método `public synchronized void send(Object obj)`: faz `out.writeObject(obj); out.flush();`.
  5. Método `protected void startListening()` (chamado apenas pelos Decisores e Atuadores):
     - Lança uma `new Thread(() -> { ... }).start()` que faz `while (true)` a ler `Object obj = in.readObject()`.
     - Se `obj instanceof Event evento`:
       - Chama `boolean ok = processarEvento(evento);`
       - Envia logo ao servidor a confirmação:
         `send(new ReceptionConfirmationMessage(evento.getEventId(), evento.getTopicName(), evento.toString(), deviceId, ok ? "OK" : "NOK"));`
  6. Método `protected boolean processarEvento(Event evento)` (por omissão devolve `true`; os Decisores e Atuadores fazem `@Override`).

---

## Etapa 4 — Primeiro Circuito Completo: Luz (Fases 5, 6 e 7)

> **Regra prática:** Faz primeiro funcionar 100% a Luz ponta-a-ponta antes de tocares nos outros 9 clientes!

### Passo 4.1 — `src/iscot/client/sensors/LightSensor.java`
- Fazer `extends AbstractClient`.
- Construtor `public LightSensor(String ip, int port, Areas area, String deviceName)` que chama `super(ip, port, area, Type.SENSOR, deviceName)`.
- Criar método `iniciarGUI()` com o código da janela/slider que já lá está, trocando o `emitir(...)` por `send(new LightSensorEvent(area, (float) valor))`.
- No `main(String[] args)`:
  - Ler os 4 argumentos `{ IP PORT Area Tipo }` (podes manter valores por omissão se `args.length == 0` para testes rápidos, mas suportar sempre os 4 argumentos!).
  - Criar `LightSensor sensor = new LightSensor(...)`; se `sensor.connect()` devolver `true`, chamar `sensor.iniciarGUI()` (não chama `startListening()`, porque sensores só enviam!).

### Passo 4.2 — `src/iscot/client/deciders/LightingDecider.java`
- Fazer `extends AbstractClient` (com `Type.DECIDER`).
- Guardar um `Map<Areas, Boolean> ultimoEstadoLuz = new HashMap<>()` (opcional, mas evita mandar 50 ordens repetidas seguidas enquanto arrastas o slider!).
- Fazer `@Override` de `processarEvento(Event evento)`:
  - Se `evento instanceof LightSensorEvent sensorEv`:
    - Definir limiar (ex.: `< 200` lux → `ligar = true`; `>= 200` lux → `ligar = false`).
    - Enviar `send(new AreaLightingOrderEvent(sensorEv.getArea(), ligar))`.
    - Devolver `true`.
- No `main(String[] args)`: ler `{ IP PORT Area Tipo }`, criar `LightingDecider`, se `connect()` for `true`, chamar `startListening()`.

### Passo 4.3 — `src/iscot/client/actuators/Light.java`
- Fazer `extends AbstractClient` (com `Type.ACTUATOR`).
- Ajustar o construtor `public Light(String ip, int port, Areas area, String deviceName)` para chamar `super(...)` e construir a janela Swing (que já lá está feita!).
- Fazer `@Override` de `processarEvento(Event evento)`:
  - Chamar `SwingUtilities.invokeLater(() -> aplicarEvento(evento));` (nota: o `PainelHistorico` já adiciona automaticamente o `HH:mm:ss`!).
  - Devolver `true`.
- No `main(String[] args)`: ler `{ IP PORT Area Tipo }`, criar `Light`, se `connect()` for `true`, chamar `startListening()` (apagar o `Thread.sleep(1000)` de simulação antiga).

### 🏁 Checkpoint de Teste 1 (Pára aqui e testa!)
1. Compila o projeto.
2. Arranca `IscotServer`.
3. Arranca 1 `LightingDecider`, 2 `Light` na `"sala"` e 1 `LightSensor` na `"sala"`.
4. Baixa o slider de luz para `< 200` lux → confirma que **ambas as lâmpadas acendem**, o histórico mostra a hora, e a consola do servidor mostra que o `ModifiedCountdownLatch` recebeu as 2 confirmações e avançou!
5. Testa arrancar uma `Light` com tipo `"Torradeira"` → confirma que o servidor recusa a ligação!

---

## Etapa 5 — Replicar para os Restantes Dispositivos

Com a Luz a funcionar, os outros seguem **exatamente o mesmo molde**:

### Passo 5.1 — Os outros 3 Sensores (`src/iscot/client/sensors/`)
Seguir exatamente o molde do `LightSensor` (`extends AbstractClient`, `Type.SENSOR`, `connect()`, slider chama `send(...)`):
1. `TemperatureSensor.java` → envia `TemperatureSensorEvent`.
2. `HumiditySensor.java` → envia `HumiditySensorEvent`.
3. `GroundMoistureSensor.java` → envia `GroundMoistureSensorEvent`.

### Passo 5.2 — Os outros 3 Decisores (`src/iscot/client/deciders/`)
Seguir exatamente o molde do `LightingDecider` (`extends AbstractClient`, `Type.DECIDER`, `connect()` + `startListening()`):
1. `TemperatureDecider.java`:
   - Recebe `TemperatureSensorEvent`:
   - Se `< 18.0f` → envia `new AreaTemperatureOrderEvent(ev.getArea(), AirConditioningMode.Heating, 22.0f)`.
   - Se `> 25.0f` → envia `new AreaTemperatureOrderEvent(ev.getArea(), AirConditioningMode.Cold, 21.0f)`.
   - Caso contrário (`18` a `25`) → envia `new AreaTemperatureOrderEvent(ev.getArea(), AirConditioningMode.Off, 21.0f)`.
2. `VentilationDecider.java`:
   - Recebe `HumiditySensorEvent`:
   - Se `> 70.0f` → envia `new AreaVentilationOrderEvent(ev.getArea(), true)`.
   - Caso contrário → envia `new AreaVentilationOrderEvent(ev.getArea(), false)`.
3. `IrrigationDecider.java`:
   - Recebe `GroundMoistureSensorEvent`:
   - Se `< 30.0f` → envia `new AreaIrrigationOrderEvent(ev.getArea(), true)`.
   - Caso contrário → envia `new AreaIrrigationOrderEvent(ev.getArea(), false)`.

### Passo 5.3 — Os outros 3 Atuadores (`src/iscot/client/actuators/`)
Seguir exatamente o molde do `Light` (`extends AbstractClient`, `Type.ACTUATOR`, `connect()` + `startListening()`, `SwingUtilities.invokeLater(() -> aplicarEvento(evento))`):
1. `ArCondicionado.java` *(já tem a regra de ignorar Ventilação se estiver em `Cold`/`Heating` implementada no `aplicarEvento`!)*.
2. `Ventilator.java`.
3. `Irrigator.java`.

---

## Etapa 6 — Comando Único `Iscot` e Simulador Completo (Fecho)

### Passo 6.1 — Criar `src/iscot/Iscot.java`
**Objetivo:** Cumprir à letra a secção 2.1 (`java -cp bin iscot.Iscot IP PORT AreaDispositivo TipoDispositivo`).
- **O que fazer dentro da classe:**
  - Recebe `args[0..3]`. Conforme `args[3]` (`"Light"`, `"ArCondicionado"`, `"Ventilator"`, `"Irrigator"`, `"LightSensor"`, `"LightingDecider"`, etc.), chama o `.main(args)` da classe correspondente.
  - Se `args[3]` não corresponder a nenhuma classe conhecida, cria um cliente genérico que envia o `RegistrationEvent` com esse `args[3]` ao servidor — assim é **o próprio Servidor** que deteta o tipo inválido e recusa a ligação na consola, tal como exige o enunciado!

### Passo 6.2 — Atualizar `src/iscot/client/RunEverything.java`
**Objetivo:** Poderes demonstrar o projeto todo na defesa com **um único clique no Run**, sem escrever comandos à mão!
- **O que fazer dentro da classe:**
  1. Arrancar o `IscotServer` numa thread em *background* (`new Thread(() -> ...).start()`) e dar uma pequena pausa (`Thread.sleep(300)`) para o `ServerSocket` abrir.
  2. Arrancar os 4 Decisores chamando o `main` de cada um com `new String[]{"127.0.0.1", "8080", "sala", "LightingDecider"}`, etc.
  3. Arrancar os Atuadores (incluindo p.ex. 2 lâmpadas na mesma sala ou ventilador + AC na mesma divisão para demonstrar o `ModifiedCountdownLatch` e a prioridade do AC!).
  4. Arrancar os 4 Sensores e chamar `arrumarJanelas()`.
  5. Remover o antigo painel "Centro de Comando" falso da 1.ª entrega, porque agora tudo funciona a sério através dos sensores → servidor → decisores → servidor → atuadores!
