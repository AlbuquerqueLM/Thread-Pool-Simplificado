import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Pool de threads simplificado para execução assíncrona de tarefas.
 */
public class ThreadPool {
    private final BlockingQueue<Runnable> taskQueue;
    private final List<WorkerThread> threads;
    private final AtomicBoolean isShutdown;

    /**
     * Cria um pool de threads com o número especificado de threads.
     * 
     * @param poolSize Número de threads no pool
     */
    public ThreadPool(int poolSize) {
        if (poolSize <= 0) {
            throw new IllegalArgumentException("Pool size must be greater than 0");
        }

        this.taskQueue = new LinkedBlockingQueue<>();
        this.threads = new ArrayList<>();
        this.isShutdown = new AtomicBoolean(false);

        // Criar e iniciar threads
        for (int i = 0; i < poolSize; i++) {
            WorkerThread worker = new WorkerThread("Worker-" + i);
            worker.start();
            threads.add(worker);
        }
    }

    /**
     * Submete uma tarefa para execução.
     * 
     * @param task Tarefa a ser executada
     * @throws IllegalStateException se o pool foi encerrado
     */
    public void submit(Runnable task) {
        if (isShutdown.get()) {
            throw new IllegalStateException("ThreadPool has been shut down");
        }

        if (task == null) {
            throw new NullPointerException("Task cannot be null");
        }

        try {
            taskQueue.put(task);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    /**
     * Encerra o pool de threads.
     * Aguarda a conclusão de todas as tarefas pendentes.
     */
    public void shutdown() {
        isShutdown.set(true);

        // Interromper todas as threads
        for (WorkerThread thread : threads) {
            thread.interrupt();
        }

        // Aguardar conclusão de todas as threads
        for (WorkerThread thread : threads) {
            try {
                thread.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    /**
     * Encerra o pool imediatamente, descartando tarefas pendentes.
     */
    public void shutdownNow() {
        isShutdown.set(true);
        taskQueue.clear();

        for (WorkerThread thread : threads) {
            thread.interrupt();
        }

        for (WorkerThread thread : threads) {
            try {
                thread.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    /**
     * Retorna o número de tarefas pendentes na fila.
     */
    public int getPendingTaskCount() {
        return taskQueue.size();
    }

    /**
     * Retorna o número de threads no pool.
     */
    public int getPoolSize() {
        return threads.size();
    }

    /**
     * Verifica se o pool foi encerrado.
     */
    public boolean isShutdown() {
        return isShutdown.get();
    }

    /**
     * Thread worker que processa tarefas da fila.
     */
    private class WorkerThread extends Thread {
        public WorkerThread(String name) {
            super(name);
            setDaemon(false);
        }

        @Override
        public void run() {
            while (!isShutdown.get() || !taskQueue.isEmpty()) {
                try {
                    Runnable task = taskQueue.take();
                    task.run();
                } catch (InterruptedException e) {
                    // Thread foi interrompida, sair do loop
                    break;
                } catch (Exception e) {
                    // Tratar exceções nas tarefas sem quebrar o worker
                    System.err.println("Erro ao executar tarefa: " + e.getMessage());
                    e.printStackTrace();
                }
            }
        }
    }
}

