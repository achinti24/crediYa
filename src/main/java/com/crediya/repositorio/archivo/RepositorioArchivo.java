package com.crediya.repositorio.archivo;

import com.crediya.excepciones.PersistenciaException;
import com.crediya.model.Identificable;
import com.crediya.repositorio.Repositorio;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

// Repositorio genérico que guarda en un archivo de texto.
// Sirve para cualquier entidad, lo único que cambia es el convertidor que le paso.
public class RepositorioArchivo<T extends Identificable> implements Repositorio<T> {

    private static final String SEPARADOR = "|";
    private static final String COMENTARIO = "#";

    private final File archivo;
    private final ConvertidorLinea<T> convertidor;

    public RepositorioArchivo(String rutaArchivo, ConvertidorLinea<T> convertidor) {
        this.archivo = new File(rutaArchivo);
        this.convertidor = convertidor;
    }

    @Override
    public T guardar(T entidad) {
        List<T> todos = listar();
        // si es nuevo le pongo el id siguiente al mayor que haya
        if (entidad.getId() == 0) {
            entidad.setId(siguienteId(todos));
        }
        // si ya existía lo quito para no tenerlo repetido y agrego la versión nueva
        todos.removeIf(existente -> existente.getId() == entidad.getId());
        todos.add(entidad);
        todos.sort(Comparator.comparingInt(Identificable::getId));
        escribir(todos);
        return entidad;
    }

    @Override
    public Optional<T> buscarPorId(int id) {
        return listar().stream()
                .filter(entidad -> entidad.getId() == id)
                .findFirst();
    }

    @Override
    public List<T> listar() {
        List<T> lista = new ArrayList<>();
        // si el archivo todavía no existe es porque no se ha guardado nada
        if (!archivo.exists()) {
            return lista;
        }
        try (BufferedReader lector = new BufferedReader(new FileReader(archivo, StandardCharsets.UTF_8))) {
            String linea;
            int numeroLinea = 0;
            while ((linea = lector.readLine()) != null) {
                numeroLinea++;
                // me salto las líneas vacías y el encabezado que empieza con #
                if (linea.isBlank() || linea.startsWith(COMENTARIO)) {
                    continue;
                }
                lista.add(convertirLinea(linea, numeroLinea));
            }
        } catch (IOException e) {
            throw new PersistenciaException("No se pudo leer el archivo " + archivo, e);
        }
        return lista;
    }

    private T convertirLinea(String linea, int numeroLinea) {
        try {
            // "[|]" porque split recibe una expresión y el | solo tiene otro significado
            return convertidor.desdeCampos(linea.split("[|]"));
        } catch (RuntimeException e) {
            // si alguien editó el .txt a mano y lo dañó, digo en qué línea está el problema
            throw new PersistenciaException("La línea " + numeroLinea + " de " + archivo + " está dañada", e);
        }
    }

    private int siguienteId(List<T> lista) {
        int mayor = 0;
        for (T entidad : lista) {
            mayor = Math.max(mayor, entidad.getId());
        }
        return mayor + 1;
    }

    // Reescribo el archivo completo con la lista actualizada
    private void escribir(List<T> lista) {
        File carpeta = archivo.getParentFile();
        if (carpeta != null) {
            carpeta.mkdirs(); // crea la carpeta data si no existe
        }
        try (BufferedWriter escritor = new BufferedWriter(new FileWriter(archivo, StandardCharsets.UTF_8))) {
            escritor.write(COMENTARIO + " " + convertidor.encabezado());
            escritor.newLine();
            for (T entidad : lista) {
                escritor.write(convertidor.aLinea(entidad));
                escritor.newLine();
            }
        } catch (IOException e) {
            throw new PersistenciaException("No se pudo escribir el archivo " + archivo, e);
        }
    }

    // Lo uso en los convertidores para unir los campos con el separador
    static String unir(Object... campos) {
        StringBuilder linea = new StringBuilder();
        for (int i = 0; i < campos.length; i++) {
            if (i > 0) {
                linea.append(SEPARADOR);
            }
            // los double los escribo con 2 decimales y punto (Locale.ROOT), porque si no
            // un 12000000.0 sale como "1.2E7" o con coma decimal según el computador
            if (campos[i] instanceof Double) {
                linea.append(String.format(Locale.ROOT, "%.2f", campos[i]));
            } else {
                linea.append(campos[i]);
            }
        }
        return linea.toString();
    }
}
