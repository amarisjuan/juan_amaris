package com.juanamaris.inmobiliaria.contrato;

/** Valores en pesos escritos en palabras, como en los contratos: "un millón quinientos mil pesos colombianos". */
final class NumerosEnLetras {

    private static final String[] HASTA_29 = {"", "un", "dos", "tres", "cuatro", "cinco", "seis", "siete", "ocho", "nueve", "diez",
            "once", "doce", "trece", "catorce", "quince", "dieciséis", "diecisiete", "dieciocho", "diecinueve", "veinte", "veintiún",
            "veintidós", "veintitrés", "veinticuatro", "veinticinco", "veintiséis", "veintisiete", "veintiocho", "veintinueve"};
    private static final String[] DECENAS = {"", "", "", "treinta", "cuarenta", "cincuenta", "sesenta", "setenta", "ochenta", "noventa"};
    private static final String[] CENTENAS = {"", "ciento", "doscientos", "trescientos", "cuatrocientos", "quinientos", "seiscientos",
            "setecientos", "ochocientos", "novecientos"};

    private NumerosEnLetras() {}

    static String pesos(long n) {
        if (n <= 0 || n > 999_999_999_999L) throw new IllegalArgumentException("Valor fuera de rango");
        if (n == 1) return "un peso colombiano";
        // "un millón de pesos", pero "un millón quinientos mil pesos"
        return letras(n) + (n % 1_000_000 == 0 ? " de" : "") + " pesos colombianos";
    }

    private static String letras(long n) {
        long millones = n / 1_000_000;
        int resto = (int) (n % 1_000_000);
        String s = millones == 0 ? "" : millones == 1 ? "un millón" : miles((int) millones) + " millones";
        return (s + " " + miles(resto)).trim();
    }

    private static String miles(int n) {
        int m = n / 1000;
        String s = m == 0 ? "" : m == 1 ? "mil" : cientos(m) + " mil";
        return (s + " " + cientos(n % 1000)).trim();
    }

    private static String cientos(int n) {
        if (n == 100) return "cien";
        int r = n % 100;
        String d = r < 30 ? HASTA_29[r] : DECENAS[r / 10] + (r % 10 == 0 ? "" : " y " + HASTA_29[r % 10]);
        return (CENTENAS[n / 100] + " " + d).trim();
    }
}
