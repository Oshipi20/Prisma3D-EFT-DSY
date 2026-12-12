package cl.duoc.prisma3d.util;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;

public class Formato {

    public static String pesos(int monto) {
        DecimalFormatSymbols simbolos = new DecimalFormatSymbols();
        simbolos.setGroupingSeparator('.');
        DecimalFormat formato = new DecimalFormat("#,##0", simbolos);
        return "$" + formato.format(monto);
    }
}