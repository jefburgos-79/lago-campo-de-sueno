package modelo;

import excepcion.ValidacionException;
import java.util.regex.Pattern;

public final class Validador {
    private static final Pattern RUT = Pattern.compile("^\\d{7,8}-[\\dK]$");
    private static final Pattern TELEFONO = Pattern.compile("^\\d{9}$");

    private Validador() { }

    public static String texto(String valor, String campo) throws ValidacionException {
        if (valor == null || valor.isBlank())
            throw new ValidacionException("El campo '" + campo + "' es obligatorio.");
        return valor.trim();
    }

    public static int rango(int valor, int min, int max, String campo) throws ValidacionException {
        if (valor < min || valor > max)
            throw new ValidacionException(campo + " debe estar entre " + min + " y " + max + ".");
        return valor;
    }

    public static String formato(String valor, Pattern p, String campo, String ejemplo)
            throws ValidacionException {
        String v = texto(valor, campo).toUpperCase();
        if (!p.matcher(v).matches())
            throw new ValidacionException(campo + " no tiene el formato correcto. Ejemplo: " + ejemplo);
        return v;
    }

    public static String telefono(String valor) throws ValidacionException {
        return formato(valor, TELEFONO, "Teléfono", "912345678");
    }

    public static String rut(String valor) throws ValidacionException {
        String v = formato(valor, RUT, "RUT", "12345678-5");
        String cuerpo = v.substring(0, v.indexOf('-'));
        int suma = 0, factor = 2;
        for (int i = cuerpo.length() - 1; i >= 0; i--) {
            suma += (cuerpo.charAt(i) - '0') * factor;
            factor = (factor == 7) ? 2 : factor + 1;
        }
        int dv = 11 - (suma % 11);
        String esperado = dv == 11 ? "0" : dv == 10 ? "K" : String.valueOf(dv);
        if (!v.endsWith("-" + esperado))
            throw new ValidacionException("El dígito verificador del RUT no es válido.");
        return v;
    }
}
