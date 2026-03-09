import java.util.Random;
import java.util.concurrent.*;

public class SomaArray {

    static final int TAM = 1_000_000_000;
    static int[] array = new int[TAM];

    public static void main(String[] args) throws Exception {

        gerarArray();

        long inicio = System.currentTimeMillis();
        long somaSequencial = somaSequencial();
        long tempoSequencial = System.currentTimeMillis() - inicio;

        System.out.println("Soma Sequencial: " + somaSequencial);
        System.out.println("Tempo Sequencial: " + tempoSequencial + " ms");

        long tempo10 = somaConcorrente(10, false);
        System.out.println("Tempo com 10 threads: " + tempo10 + " ms");

        long tempo100 = somaConcorrente(100, false);
        System.out.println("Tempo com 100 threads: " + tempo100 + " ms");

        long tempoVirtual10 = somaConcorrente(10, true);
        System.out.println("Tempo com 10 threads virtuais: " + tempoVirtual10 + " ms");

        long tempoVirtual100 = somaConcorrente(100, true);
        System.out.println("Tempo com 100 threads virtuais: " + tempoVirtual100 + " ms");

        System.out.println("\nSpeedup 10 threads: " + (double) tempoSequencial / tempo10);
        System.out.println("Speedup 100 threads: " + (double) tempoSequencial / tempo100);
    }

    static void gerarArray() {
        Random rand = new Random();

        for (int i = 0; i < TAM; i++) {
            array[i] = rand.nextInt(100);
        }
    }

    static long somaSequencial() {
        long soma = 0;

        for (int i = 0; i < TAM; i++) {
            soma += array[i];
        }

        return soma;
    }

    static long somaConcorrente(int numThreads, boolean virtual) throws Exception {

        ExecutorService executor;

        if (virtual) {
            executor = Executors.newVirtualThreadPerTaskExecutor();
        } else {
            executor = Executors.newFixedThreadPool(numThreads);
        }

        int bloco = TAM / numThreads;

        long inicio = System.currentTimeMillis();

        Future<Long>[] futures = new Future[numThreads];

        for (int t = 0; t < numThreads; t++) {

            int inicioBloco = t * bloco;
            int fimBloco = (t == numThreads - 1) ? TAM : inicioBloco + bloco;

            futures[t] = executor.submit(() -> {

                long soma = 0;

                for (int i = inicioBloco; i < fimBloco; i++) {
                    soma += array[i];
                }

                return soma;
            });
        }

        long somaTotal = 0;

        for (Future<Long> f : futures) {
            somaTotal += f.get();
        }

        executor.shutdown();

        return System.currentTimeMillis() - inicio;
    }
}