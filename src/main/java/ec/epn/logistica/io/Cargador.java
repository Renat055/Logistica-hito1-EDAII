package ec.epn.logistica.io;

import com.google.gson.*;
import ec.epn.logistica.modelo.*;
import java.io.IOException;
import java.nio.file.*;
import java.util.*;

/** Cada archivo puede ser .csv (con encabezado) o .json (arreglo de objetos). */
public final class Cargador {
    public static Grafo cargar(Path nodos, Path aristas) throws IOException {
        Grafo g = new Grafo();
        for (Map<String, String> f : filas(nodos))
            g.agregarNodo(new Nodo(campo(f, "id_nodo"), campo(f, "nombre"), campo(f, "tipo")));
        for (Map<String, String> f : filas(aristas))
            g.agregarArista(campo(f, "origen"), campo(f, "destino"),
                    Double.parseDouble(campo(f, "costo_distancia")),
                    Double.parseDouble(campo(f, "capacidad_max")),
                    Boolean.parseBoolean(campo(f, "activa")));
        return g;
    }

    private static String campo(Map<String, String> fila, String nombre) {
        String v = fila.get(nombre);
        if (v == null || v.isBlank()) throw new IllegalArgumentException("Falta el campo " + nombre);
        return v.trim();
    }

    private static List<Map<String, String>> filas(Path archivo) throws IOException {
        String texto = Files.readString(archivo).replace("\uFEFF", "");
        List<Map<String, String>> filas = new ArrayList<>();
        if (archivo.toString().toLowerCase().endsWith(".json")) {
            for (JsonElement e : JsonParser.parseString(texto).getAsJsonArray()) {
                Map<String, String> f = new HashMap<>();
                e.getAsJsonObject().entrySet().forEach(x -> f.put(x.getKey(), x.getValue().getAsString()));
                filas.add(f);
            }
        } else {
            List<String> lineas = texto.lines().filter(l -> !l.isBlank()).toList();
            if (lineas.isEmpty()) throw new IllegalArgumentException("Archivo vacío: " + archivo);
            String[] titulos = lineas.get(0).split(",");
            for (String linea : lineas.subList(1, lineas.size())) {
                String[] valores = linea.split(",", -1);
                Map<String, String> f = new HashMap<>();
                for (int i = 0; i < Math.min(titulos.length, valores.length); i++)
                    f.put(titulos[i].trim(), valores[i]);
                filas.add(f);
            }
        }
        return filas;
    }
}
