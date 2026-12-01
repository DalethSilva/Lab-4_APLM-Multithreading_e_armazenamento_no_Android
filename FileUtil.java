package ao.co.isptec.aplm.fileexplorer;

import android.os.Environment;
import android.util.Log;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.Writer;

// Classe utilitária com métodos para manipular ficheiros.
public final class FileUtil {

    // Objeto usado para sincronizar o acesso ao ficheiro (evita conflitos entre threads)
    public static final Object[] DATA_LOCK = new Object[0];

    private FileUtil() {
    }

    // Verifica se o armazenamento externo está montado e disponível para escrita
    public static boolean isExternalStorageWritable() {
        return Environment.getExternalStorageState().equals(Environment.MEDIA_MOUNTED);
    }

    // Verifica se o armazenamento externo está disponível para leitura
    public static boolean isExternalStorageReadable() {
        if (isExternalStorageWritable()) {
            return true;
        }
        return Environment.getExternalStorageState().equals(Environment.MEDIA_MOUNTED_READ_ONLY);
    }

    // Devolve o diretório de ficheiros externo recomendado.
    // Usa a pasta de Documentos públicos para garantir compatibilidade com o Scoped Storage.
    public static File getExternalFilesDirAllApiLevels(final String packageName) {
        return Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS);
    }

    // Escreve uma String num ficheiro, substituindo o conteúdo existente
    public static boolean writeStringAsFile(final String fileContents, final File file) {
        boolean result = false;
        try {
            synchronized (FileUtil.DATA_LOCK) {
                if (file != null) {
                    file.createNewFile();
                    Writer out = new BufferedWriter(new FileWriter(file), 1024);
                    out.write(fileContents);
                    out.close();
                    result = true;
                }
            }
        } catch (IOException e) {
            Log.e(Constants.LOG_TAG, "Error writing string data to file " + e.getMessage(), e);
        }
        return result;
    }

    // Lê o conteúdo de um ficheiro e devolve-o como String
    public static String readFileAsString(final File file) {
        StringBuilder sb = null;
        try {
            synchronized (FileUtil.DATA_LOCK) {
                if ((file != null) && file.canRead()) {
                    sb = new StringBuilder();
                    String line = null;
                    BufferedReader in = new BufferedReader(new FileReader(file), 1024);
                    while ((line = in.readLine()) != null) {
                        sb.append(line).append(System.getProperty("line.separator"));
                    }
                    in.close();
                }
            }
        } catch (IOException e) {
            Log.e(Constants.LOG_TAG, "Error reading file " + e.getMessage(), e);
        }
        if (sb != null) {
            return sb.toString();
        }
        return null;
    }
}