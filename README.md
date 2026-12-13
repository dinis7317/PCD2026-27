# IscoT — Projeto de PCD 2026/27

Message broker para domótica: sensores, decisores e atuadores ligam-se a um servidor central (IscoT), que encaminha os eventos entre eles por tópicos.

Toda a coordenação entre threads é feita com `synchronized`, `wait`/`notifyAll` e o `ModifiedCountdownLatch` do grupo. Não é usado nada de `java.util.concurrent`.

## Como funciona

```
sensor ──leitura──▶ servidor ──▶ decisor ──ordem──▶ servidor ──▶ atuadores
```

1. **Registo:** cada cliente liga-se ao servidor e envia um `RegistrationEvent` com a área e o tipo de dispositivo. O servidor recusa tipos que não existem e dá um id único aos restantes.
2. **Publicação:** os sensores publicam leituras e os decisores publicam ordens de alto nível. O servidor só aceita o que cada tipo pode publicar, e só da área do próprio cliente.
3. **Tópicos:** há um tópico por classe de evento (ex.: `LightSensorEvent`, `AreaLightingOrderEvent`), com a sua fila e a sua thread. A thread entrega o evento da cabeça a todos os subscritores da área do evento.
4. **Consumo:** cada evento tem um `ModifiedCountdownLatch` com o número de destinatários. O tópico só tira o evento da fila e passa ao seguinte quando todos confirmarem, ou ao fim de 5 s.
5. **Confirmação de execução:** os atuadores respondem com uma `ReceptionConfirmationMessage` com `OK` (ordem cumprida) ou `NOK` (não cumprida). O servidor regista "pleno sucesso" quando todos cumpriram.
6. **Histórico:** cada atuador mostra na janela as ações que tomou, com a hora (`Lâmpada ligada - HH:MM:SS`).

## Estrutura

| Pacote | Conteúdo |
|---|---|
| `iscot` | `Iscot`: arranque de qualquer cliente pelo tipo de dispositivo |
| `iscot.server` | `IscotServer`, `ClientHandler` (uma thread por cliente), `TopicManager`, `Topic` (uma thread por tópico), `TopicQueue` |
| `iscot.coordination` | `ModifiedCountdownLatch` |
| `iscot.client` | `AbstractClient` (ligação, registo, escuta), `ArgumentosCliente`, `RunEverything` |
| `iscot.client.sensors` | os 4 sensores (janela com slider) |
| `iscot.client.deciders` | os 4 decisores (sem janela) |
| `iscot.client.actuators` | os 4 atuadores (janela com o estado e o histórico) |
| `iscot.client.gui` | componentes gráficos do código base |
| `iscot.event` | hierarquia de eventos e `ReceptionConfirmationMessage` |
| `iscot.enums` | `Areas`, `Type`, `AirConditioningMode` e `DeviceType` (tipos de dispositivo e tópicos que cada um consome) |

## Compilar

É preciso Java 17 ou mais recente. No IntelliJ basta abrir a pasta do projeto. Na linha de comandos, a partir da pasta do projeto:

PowerShell:
```powershell
javac -encoding UTF-8 -d bin (Get-ChildItem -Recurse -Filter *.java src).FullName
```

Bash:
```bash
javac -encoding UTF-8 -d bin $(find src -name "*.java")
```

## Executar

### Tudo de uma vez

Arranca o servidor e uma casa de exemplo, tudo no mesmo programa:

```
java -cp bin iscot.client.RunEverything
```

| Área | Clientes |
|---|---|
| Sala | sensor de luz, decisor de iluminação, 2 lâmpadas |
| Quarto | sensores de temperatura e de humidade, decisores de temperatura e de ventilação, ar condicionado, ventilador |
| Jardim | sensor de humidade do solo, decisor de rega, rega |

Também tenta registar uma "Torradeira", para mostrar o servidor a recusar um tipo que não existe.

### Cada componente no seu programa

Primeiro o servidor:
```
java -cp bin iscot.server.IscotServer 127.0.0.1 8080
```

Depois cada cliente, com `IP PORT AreaDispositivo TipoDispositivo` (convém arrancar decisores e atuadores antes dos sensores):
```
java -cp bin iscot.Iscot 127.0.0.1 8080 sala LightingDecider
java -cp bin iscot.Iscot 127.0.0.1 8080 sala Light
java -cp bin iscot.Iscot 127.0.0.1 8080 sala LightSensor
```

- **Áreas:** `sala`, `quarto`, `cozinha`, `wc`, `jardim`
- **Tipos:** `LightSensor`, `TemperatureSensor`, `HumiditySensor`, `GroundMoistureSensor`, `LightingDecider`, `TemperatureDecider`, `VentilationDecider`, `IrrigationDecider`, `Light`, `ArCondicionado`, `Ventilator`, `Irrigator`. Qualquer outro é recusado pelo servidor.

## Regras dos decisores

| Decisor | Regra |
|---|---|
| Iluminação | menos de 200 lux liga as luzes; caso contrário desliga-as |
| Temperatura | menos de 18 °C aquece a 22 °C; mais de 25 °C arrefece a 21 °C; entre os dois desliga o ar condicionado |
| Ventilação | humidade acima de 70 % liga a ventilação; caso contrário desliga-a |
| Rega | humidade do solo abaixo de 30 % liga a rega; caso contrário desliga-a |

Cada decisor só envia uma ordem quando a decisão muda. O ar condicionado só passa a ventilação se não estiver a aquecer nem a arrefecer; nesse caso responde `NOK`.

## Demonstração (com o `RunEverything`)

1. **Luz:** baixar o slider da luz para menos de 200 lux. As duas lâmpadas acendem e o servidor regista `pleno sucesso`.
2. **Ar condicionado:** pôr a temperatura abaixo de 18 °C. O ar condicionado passa a aquecer.
3. **Ventilação com o AC a aquecer:** subir a humidade acima de 70 %. O ventilador liga, o ar condicionado continua a aquecer e responde `NOK`.
4. **Ventilação com o AC desligado:** pôr a temperatura entre 18 e 25 °C, baixar a humidade e voltar a subi-la. O ar condicionado passa a ventilação.
5. **Rega:** baixar a humidade do solo para menos de 30 %. A rega liga.
6. **Cliente que sai:** fechar a janela de uma lâmpada e mexer na luz. A ordem passa a ir só para a outra.

A consola do servidor mostra cada passo: registos, `publicou`, `#n entregue a …`, `#n confirmado por …: OK`, `#n consumido por todos (2): pleno sucesso`.

## Concorrência

- **Uma thread por cliente no servidor** (`ClientHandler`), sempre a ler o que o cliente envia.
- **Uma thread por tópico** (`Topic`) que entrega os eventos, um de cada vez.
- **`TopicQueue`:** fila bloqueante feita com `synchronized`, `wait` dentro de um `while` e `notifyAll`.
- **`ModifiedCountdownLatch` por evento:** contador igual ao número de destinatários, `countdown()` a cada confirmação e `await(5000)` na thread do tópico.
- **`synchronized`** nos ids (`gerarDeviceId`, `gerarIdEvento`), na lista de clientes, nas subscrições e no `send` dos dois lados.
- **Swing:** as ordens são aplicadas na thread da janela (`SwingUtilities.invokeAndWait`), e a confirmação só é enviada depois.

## Fases do enunciado

| Fase | Onde está |
|---|---|
| 1–3. GUI, hierarquia de eventos, eventos de exemplo | `iscot.client.gui`, `iscot.event` |
| 4. Servidor e ligação inicial | `IscotServer`, `ClientHandler.registar`, `AbstractClient.connect`, `DeviceType`, `Iscot` |
| 5. Troca de eventos por canais de objetos | `ClientHandler.escutarCliente` / `enviar`, `AbstractClient.iniciarEscuta` |
| 6. Encaminhamento de eventos | `TopicManager`, `Topic`, `TopicQueue`, decisores |
| 7. Consultas com o CountDownLatch | `ModifiedCountdownLatch`, `Topic.run` / `confirmar` |
| 8. Extra: confirmação de execução | `ReceptionConfirmationMessage`, `AbstractActuadores.processarEvento`, `Topic.terminarConfirmacoes` |
