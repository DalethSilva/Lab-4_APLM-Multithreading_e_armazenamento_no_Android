package ao.co.isptec.aplm.fileexplorer;

import androidx.appcompat.app.AppCompatActivity;
import android.os.AsyncTask;
import android.os.Bundle;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import java.io.File;

public class ExternalStorage extends AppCompatActivity {

    private EditText input;
    private TextView output;
    private Button write;
    private Button read;

    @Override
    public void onCreate(final Bundle icicle) {
        super.onCreate(icicle);
        this.setContentView(R.layout.external_storage);

        this.input = (EditText) findViewById(R.id.external_storage_input);
        this.output = (TextView) findViewById(R.id.external_storage_output);

        this.write = (Button) findViewById(R.id.external_storage_write_button);
        this.write.setOnClickListener(new OnClickListener() {
            public void onClick(final View v) {
                // Executa a escrita em segundo plano
                new WriteTask().execute(input.getText().toString());
            }
        });

        this.read = (Button) findViewById(R.id.external_storage_read_button);
        this.read.setOnClickListener(new OnClickListener() {
            public void onClick(final View v) {
                // Executa a leitura em segundo plano
                new ReadTask().execute();
            }
        });
    }

    // AsyncTask para escrever no armazenamento externo
    private class WriteTask extends AsyncTask<String, Void, Boolean> {
        @Override
        protected Boolean doInBackground(String... params) {
            String textToWrite = params[0];
            if (FileUtil.isExternalStorageWritable()) {
                File dir = FileUtil.getExternalFilesDirAllApiLevels(getPackageName());
                File file = new File(dir, "test.txt");
                return FileUtil.writeStringAsFile(textToWrite, file);
            }
            return false;
        }

        @Override
        protected void onPostExecute(Boolean success) {
            if (success) {
                Toast.makeText(ExternalStorage.this, "File written", Toast.LENGTH_SHORT).show();
                input.setText("");
                output.setText("");
            } else {
                Toast.makeText(ExternalStorage.this, "Failed to write file", Toast.LENGTH_SHORT).show();
            }
        }
    }

    // AsyncTask para ler do armazenamento externo
    private class ReadTask extends AsyncTask<Void, Void, String> {
        @Override
        protected String doInBackground(Void... params) {
            if (FileUtil.isExternalStorageReadable()) {
                File dir = FileUtil.getExternalFilesDirAllApiLevels(getPackageName());
                File file = new File(dir, "test.txt");
                if (file.exists() && file.canRead()) {
                    return FileUtil.readFileAsString(file);
                }
            }
            return null;
        }

        @Override
        protected void onPostExecute(String result) {
            if (result != null) {
                output.setText(result);
                Toast.makeText(ExternalStorage.this, "File read", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(ExternalStorage.this, "Unable to read file", Toast.LENGTH_SHORT).show();
            }
        }
    }
}