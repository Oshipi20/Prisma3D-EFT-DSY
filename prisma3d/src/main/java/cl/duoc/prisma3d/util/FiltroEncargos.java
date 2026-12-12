package cl.duoc.prisma3d.util;

import cl.duoc.prisma3d.model.Encargo;
import cl.duoc.prisma3d.model.TipoEncargo;

import java.text.Normalizer;

public class FiltroEncargos {

    public static boolean cumple(Encargo encargo, TipoEncargo tipo, String texto) {
        return cumpleTipo(encargo, tipo) && cumpleTexto(encargo, texto);
    }

    private static boolean cumpleTipo(Encargo encargo, TipoEncargo tipo) {
        return tipo == null || encargo.getTipo() == tipo;
    }

    private static boolean cumpleTexto(Encargo encargo, String texto) {
        if (texto == null || texto.trim().isEmpty()) {
            return true;
        }
        String buscado = normalizar(texto);
        String rutBuscado = buscado.replace(".", "");

        if (normalizar(encargo.getCodigo()).contains(buscado)) {
            return true;
        }
        if (!rutBuscado.isEmpty() && normalizar(encargo.getCliente().getRut()).contains(rutBuscado)) {
            return true;
        }
        return normalizar(encargo.getCliente().getNombre()).contains(buscado);
    }

    private static String normalizar(String texto) {
        String sinTildes = Normalizer.normalize(texto.trim(), Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        return sinTildes.toLowerCase();
    }
}