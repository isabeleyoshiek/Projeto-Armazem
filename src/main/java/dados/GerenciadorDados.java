package dados;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.List;
import modelo.Armazem;
import modelo.Usuario;

public class GerenciadorDados {
    private static final String ARQUIVO = "sistema_armazem.dat";

    public static boolean salvar(List<Usuario> usuarios, List<Armazem> armazens) {

        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(ARQUIVO))) {
            oos.writeObject(usuarios);
            oos.writeObject(armazens);
            return true;
            
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    @SuppressWarnings("unchecked")
    public static Object[] carregar() {
        File f = new File(ARQUIVO);
        if (!f.exists()) return null;
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(ARQUIVO))) {
            List<Usuario> usuarios = (List<Usuario>) ois.readObject();
            List<Armazem> armazens = (List<Armazem>) ois.readObject();
            return new Object[]{usuarios, armazens};
        } catch (IOException | ClassNotFoundException e) {
            e.printStackTrace();
        }
        return null;
    }
}