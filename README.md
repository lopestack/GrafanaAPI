# GrafanaAPI

Plugin base para monitoramento de servidores Spigot com **Prometheus + Grafana**.

Classe principal:

```text
net.lopestack.grafana.GrafanaAPI
```

## Arquitetura

```text
Spigot
  │
  └── GrafanaAPI
        │
        └── HTTP /metrics
                │
                ▼
            Prometheus
                │
                ▼
             Grafana
```

O plugin não depende do Grafana diretamente. Ele expõe métricas no formato Prometheus, que é consumido pelo Grafana.

## Métricas incluídas

### Servidor
- `grafana_spigot_up`
- `grafana_spigot_players_online`
- `grafana_spigot_players_max`
- `grafana_spigot_tps`
- `grafana_spigot_worlds`
- `grafana_spigot_online_mode`
- `grafana_spigot_cpu_cores`
- `grafana_spigot_system_cpu_percent`

### Memória/JVM
- `grafana_spigot_memory_used_bytes`
- `grafana_spigot_memory_allocated_bytes`
- `grafana_spigot_memory_max_bytes`
- `grafana_spigot_heap_used_bytes`
- `grafana_spigot_heap_max_bytes`

### Mundo
- `grafana_spigot_world_players`
- `grafana_spigot_world_entities`
- `grafana_spigot_world_loaded_chunks`

### Plugins
- `grafana_spigot_plugin_enabled`

## Build

Requer Java 21 e Maven.

```bash
mvn clean package
```

O JAR será:

```text
target/GrafanaAPI.jar
```

Coloque o JAR em:

```text
plugins/
```

Depois reinicie o Spigot.

## Endpoint

Por padrão:

```text
http://SEU_SERVIDOR:9100/metrics
```

Health check:

```text
http://SEU_SERVIDOR:9100/health
```

## Prometheus

Exemplo de `prometheus.yml`:

```yaml
global:
  scrape_interval: 5s

scrape_configs:
  - job_name: 'minecraft'
    static_configs:
      - targets:
          - '127.0.0.1:9100'
```

Se Prometheus estiver em outra máquina, substitua `127.0.0.1` pelo IP/DNS do servidor Minecraft.

## Grafana

No Grafana:

1. Adicione o Prometheus como Data Source.
2. Crie um dashboard.
3. Use as métricas `grafana_spigot_*`.

Exemplos de queries:

```promql
grafana_spigot_players_online
```

```promql
grafana_spigot_tps
```

```promql
grafana_spigot_memory_used_bytes / 1024 / 1024
```

```promql
grafana_spigot_world_entities
```

```promql
grafana_spigot_world_loaded_chunks
```

## Segurança

O endpoint pode receber um Bearer Token:

```yaml
security:
  bearer-token: "ALTERE-ESTE-TOKEN"
```

No Prometheus:

```yaml
scrape_configs:
  - job_name: 'minecraft'
    bearer_token: 'ALTERE-ESTE-TOKEN'
    static_configs:
      - targets:
          - '127.0.0.1:9100'
```

Não exponha a porta de métricas diretamente à Internet se não for necessário. Prefira firewall ou uma rede privada entre Minecraft, Prometheus e Grafana.

## Próximas versões

A base foi preparada para receber:

- métricas de TPS mais precisas;
- tick duration;
- CPU do processo Java;
- uso de disco;
- tráfego de rede;
- quantidade de entidades por tipo;
- quantidade de chunks por mundo;
- desempenho de plugins;
- quantidade de comandos;
- erros e exceções;
- eventos de login/logout;
- métricas de Redis;
- métricas de MySQL;
- métricas do proxy;
- métricas de BungeeCord/Velocity;
- métricas customizadas via API;
- dashboards JSON prontos para importação no Grafana.
