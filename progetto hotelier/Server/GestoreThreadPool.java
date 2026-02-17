package Server;

import java.io.IOException;
import java.net.ServerSocket;
import java.util.concurrent.ThreadPoolExecutor;

public class GestoreThreadPool implements Runnable {

    private ServerSocket socket;
    private ThreadPoolExecutor executor;
    private int periodo;

    public GestoreThreadPool(ServerSocket socket, ThreadPoolExecutor executor, int periodo) {
        this.socket = socket;
        this.executor = executor;
        this.periodo = periodo * 60000;
    }

    @Override
    public void run() {

        try {
            int i = -1;
            while (i != 0) {
                Thread.sleep(2 * periodo);
                i = executor.getActiveCount();

                if (i == 0) {
                    Thread.sleep(periodo);
                    i = executor.getActiveCount();
                }
            }

            // Se si arriva qui vuol dire che non c'è nessun client collegato
            executor.shutdownNow();
            socket.close();

        } catch (InterruptedException | IOException e) {
            e.printStackTrace();
        }
    }

}
