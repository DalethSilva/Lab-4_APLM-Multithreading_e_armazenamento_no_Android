package ao.co.isptec.aplm.fileexplorer;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Context;
import android.os.AsyncTask;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Scanner;

public class InternalStorage extends AppCompatActivity {

    private static final String LINE_SEP = System.getProperty("line.separator");

    private EditText input;
    private TextView output;
    private Button write;
    private Button read;

    @Override
    public void onCreate(final Bundle icicle) {
        super.onCreate(icicle);
        this.setContentView(R.layout.internal_storage);

        this.input = (EditText) findViewById(R.id.internal_storage_input);
        this.output = (TextView) findViewById(R.id.internal_storage_output);

        this.write = (Button) findViewById(R.id.internal_storage_write_button);
        this.write.setOnClickListener(new OnClickListener() {
            public void onClick(final View v) {
                // Executa a tarefa de escrita em segundo plano
                new WriteTask().execute(input.getText().toString());
            }
        });

        this.read = (Button) findViewById(R.id.internal_storage_read_button);
        this.read.setOnClickListener(new OnClickListener() {
            public void onClick(final View v) {
                // Executa a tarefa de leitura em segundo plano
                new ReadTask().execute();
            }
        });
    }

    // AsyncTask para a escrita de ficheiros (corre numa worker thread)
    private class WriteTask extends AsyncTask<String, Void, Boolean> {
        @Override
        protected Boolean doInBackground(String... params) {
            String textToWrite = params[0];
            FileOutputStream fos = null;
            try {
                // Abre o ficheiro no modo privado
                fos = openFileOutput("test.txt", Context.MODE_PRIVATE);
                // Escreve os bytes do texto
                fos.write(textToWrite.getBytes());
                return true; // Sucesso
            } catch (FileNotFoundException e) {
                Log.e(Constants.LOG_TAG, "File not found", e);
                return false;
            } catch (IOException e) {
                Log.e(Constants.LOG_TAG, "IO problem", e);
                return false;
            } finally {
                try {
                    if (fos != null) fos.close();
                } catch (IOException e) {
                    Log.d(Constants.LOG_TAG, "Close error.");
                }
            }
        }

        @Override
        protected void onPostExecute(Boolean success) {
            if (success) {
                Toast.makeText(InternalStorage.this, "File written", Toast.LENGTH_SHORT).show();
                input.setText("");
                output.setText("");
            }
        }
    }

    // AsyncTask para a leitura de ficheiros (corre numa worker thread)
    private class ReadTask extends AsyncTask<Void, Void, String> {
        @Override
        protected String doInBackground(Void... params) {
            FileInputStream fis = null;
            Scanner scanner = null;
            StringBuilder sb = new StringBuilder();
            try {
                fis = openFileInput("test.txt");
                scanner = new Scanner(fis);
                while (scanner.hasNextLine()) {
                    sb.append(scanner.nextLine()).append(LINE_SEP);
                }
            } catch (FileNotFoundException e) {
                Log.e(Constants.LOG_TAG, "File not found", e);
                return null;
            } finally {
                if (fis != null) {
                    try {
                        fis.close();
                    } catch (IOException e) {
                        Log.d(Constants.LOG_TAG, "Close error.");
                    }
                }
                if (scanner != null) {
                    scanner.close();
                }
            }
            return sb.toString();
        }

        @Override
        protected void onPostExecute(String result) {
            if (result != null) {
                output.setText(result);
                Toast.makeText(InternalStorage.this, "File read", Toast.LENGTH_SHORT).show();
            }
        }
    }
}