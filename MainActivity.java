package ao.co.isptec.aplm.producerconsumerwithlooper;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.util.Log;
import java.util.Random;

public class MainActivity extends AppCompatActivity {

    // Handler usado pelas threads produtoras para enviar mensagens ao consumidor
    private Handler handler;

    // Thread que funciona como consumidor
    private class Consumer extends Thread {
        @Override
        public void run() {
            // Prepara esta thread para ter uma fila de mensagens (MessageQueue)
            Looper.prepare();

            // Cria um Handler associado ao Looper desta thread.
            // O método handleMessage será chamado sempre que chegar uma mensagem.
            handler = new Handler() {
                @Override
                public void handleMessage(Message msg) {
                    // O campo "what" da mensagem transporta o número enviado
                    int number = msg.what;

                    // Verifica se o número é divisível por 2
                    if (number % 2 == 0) {
                        Log.d("Consumer", number + " is divisible by 2");
                    } else {
                        Log.d("Consumer", number + " is not divisible by 2");
                    }
                }
            };

            // Entra no ciclo de mensagens. A thread fica viva e à espera de mensagens.
            Looper.loop();
        }
    }

    // Thread que funciona como produtor
    private class Producer extends Thread {
        public Producer(String name) {
            // O nome da thread é usado no LogCat para distinguir o Produtor A do B
            super(name);
        }

        @Override
        public void run() {
            Random random = new Random();
            while (true) {
                // Gera um número aleatório entre 0 e 99
                int number = random.nextInt(100);

                // Imprime o número gerado no LogCat com o nome do produtor
                Log.d("Producer " + getName(), Integer.toString(number));

                // Envia o número ao Handler do consumidor
                // sendEmptyMessage usa o campo "what" da mensagem para transportar o número
                handler.sendEmptyMessage(number);

                try {
                    // Dorme 500 milissegundos antes de gerar o próximo número
                    Thread.sleep(500);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Inicia a thread consumidora
        new Consumer().start();

        try {
            // Espera 1 segundo para garantir que o Looper da thread consumidora já está pronto
            // antes de os produtores começarem a enviar mensagens
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        // Inicia as duas threads produtoras
        new Producer("A").start();
        new Producer("B").start();
    }
}