package com.crediya.repository.archivo;

import com.crediya.exception.PersistenciaException;
import com.crediya.model.Identificable;
import com.crediya.repository.Repositorio;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;

/**
 * Persiste cada entidad como una línea de texto con campos separados por '|'.
 * La primera línea es un encabezado comentado con '#' que documenta las columnas.
 */
public class RepositorioArchivo<T extends Identificable> implements Repositorio<T> {

    private static final String SEPARADOR = "|";
    private static final Pattern SEPARADOR_REGEX = Pattern.compile(Pattern.quote(SEPARADOR));
    private static final String COMENTARIO = "#";

    private final Path archivo;
    private final FormatoLinea<T> formato;

    public RepositorioArchivo(Path archivo, FormatoLinea<T> formato) {
        this.archivo = archivo;
        this.formato = formato;
    }

    @Override
    public T guardar(T entidad) {
        List<T> entidades = new ArrayList<>(listarTodos());
        if (entidad.esNueva()) {
            entidad.asignarId(siguienteId(entidades));
        }
        entidades.removeIf(existente -> existente.getId() == entidad.getId());
        entidades.add(entidad);
        entidades.sort(Comparator.comparingInt(Identificable::getId));
        escribir(entidades);
        return entidad;
    }

    @Override
    public Optional<T> buscarPorId(int id) {
        return listarTodos().stream()
                .filter(entidad -> entidad.getId() == id)
                .findFirst();
    }

    @Override
    public List<T> listarTodos() {
        if (Files.notExists(archivo)) {
            return List.of();
        }
        List<String> lineas = leerLineas();
        List<T> entidades = new ArrayList<>();
        for (int numero = 0; numero < lineas.size(); numero++) {
            String linea = lineas.get(numero);
            if (!linea.isBlank() && !linea.startsWith(COMENTARIO)) {
                entidades.add(convertir(linea, numero + 1));
            }
        }
        return entidades;
    }

    private int siguienteId(List<T> entidades) {
        return entidades.stream().mapToInt(Identificable::getId).max().orElse(0) + 1;
    }

    private T convertir(String linea, int numeroLinea) {
        String[] campos = SEPARADOR_REGEX.split(linea, -1);
        try {
            if (campos.length != formato.columnas().size()) {
                throw new IllegalArgumentException("se esperaban " + formato.columnas().size()
                        + " campos y hay " + campos.length);
            }
            return formato.desdeCampos(campos);
        } catch (RuntimeException e) {
            throw new PersistenciaException("Línea " + numeroLinea + " inválida en " + archivo + ": " + e.getMessage(), e);
        }
    }

    private List<String> leerLineas() {
        try {
            return Files.readAllLines(archivo, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new PersistenciaException("No se pudo leer " + archivo, e);
        }
    }

    private void escribir(List<T> entidades) {
        List<String> lineas = new ArrayList<>();
        lineas.add(COMENTARIO + " " + String.join(SEPARADOR, formato.columnas()));
        entidades.forEach(entidad -> lineas.add(String.join(SEPARADOR, formato.aCampos(entidad))));
        try {
            Path directorio = archivo.toAbsolutePath().getParent();
            Files.createDirectories(directorio);
            Path temporal = Files.createTempFile(directorio, archivo.getFileName().toString(), ".tmp");
            Files.write(temporal, lineas, StandardCharsets.UTF_8);
            Files.move(temporal, archivo, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new PersistenciaException("No se pudo escribir " + archivo, e);
        }
    }
}
