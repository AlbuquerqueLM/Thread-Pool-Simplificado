# Thread Pool Simplificado

Criei um pool de threads simples que mantém um conjunto fixo de threads reutilizáveis. Agora posso submeter tarefas ao pool e elas são executadas pelas threads disponíveis. É uma forma eficiente de gerenciar execução assíncrona sem a complexidade de bibliotecas grandes.

## O Conceito Técnico

O projeto demonstra conceitos fundamentais de concorrência:

- **Thread Pool**: Conjunto fixo de threads que processam tarefas de uma fila
- **Blocking Queue**: Fila thread-safe que bloqueia quando vazia ou cheia
- **Worker Threads**: Threads que ficam aguardando tarefas na fila
- **Task Submission**: Submissão de tarefas para execução assíncrona

## Como Usar

```java
// Criar pool com 4 threads
ThreadPool pool = new ThreadPool(4);

// Submeter tarefas
pool.submit(() -> {
    System.out.println("Tarefa executada");
});

// Aguardar conclusão
pool.shutdown();
```

## Estrutura

- `ThreadPool.java`: Implementação principal do pool
- `examples/`: Exemplos práticos de uso
