import java.util.concurrent.atomic.AtomicInteger;

/**
 * Exemplo básico de uso do ThreadPool.
 */
public class BasicExample {
    public static void main(String[] args) {
        System.out.println("=== Exemplo: Thread Pool ===\n");

        // Criar pool com 4 threads
        ThreadPool pool = new ThreadPool(4);
        AtomicInteger counter = new AtomicInteger(0);

        System.out.println("Pool criado com " + pool.getPoolSize() + " threads\n");

        // Submeter 10 tarefas
        System.out.println("--- Submetendo Tarefas ---");
        for (int i = 0; i < 10; i++) {
            final int taskId = i;
            pool.submit(() -> {
                int value = counter.incrementAndGet();
                System.out.println("Tarefa " + taskId + " executada (contador: " + value + ")");
                try {
                    Thread.sleep(500); // Simular trabalho
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            });
        }

        System.out.println("\nTarefas submetidas: 10");
        System.out.println("Tarefas pendentes: " + pool.getPendingTaskCount());

        // Aguardar um pouco
        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        System.out.println("\nTarefas pendentes após espera: " + pool.getPendingTaskCount());

        // Encerrar pool
        System.out.println("\n--- Encerrando Pool ---");
        pool.shutdown();
        System.out.println("Pool encerrado");
        System.out.println("Contador final: " + counter.get());
    }
}

