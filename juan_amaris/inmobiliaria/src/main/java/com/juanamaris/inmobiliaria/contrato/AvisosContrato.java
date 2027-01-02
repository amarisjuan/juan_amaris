package com.juanamaris.inmobiliaria.contrato;

import com.juanamaris.inmobiliaria.service.AutorizacionDatos;

/** Textos de Argenis (legal/.tmp/contratos/avisos.md) que la persona acepta. Si cambia una palabra, cambia el código. */
public final class AvisosContrato {

    public static final String CORTO = "Este es un modelo de contrato que se llena con los datos que tú escribes. Nidal Inmuebles no es parte del contrato "
            + "ni presta asesoría jurídica. Tú decides si lo usas. Léelo completo y, si tienes dudas, consulta a un abogado antes de firmar.";

    public static final String USO = "Leí la vista previa completa del contrato. Entiendo que es un modelo que se llena con mis datos, que Nidal Inmuebles no "
            + "es parte del contrato ni me da asesoría jurídica, y que usarlo y firmarlo es mi decisión. Los datos que escribí son ciertos.";

    public static final String TERCEROS = "Declaro que las demás personas que aparecen en el formulario (la otra parte, el codeudor o el representante) son "
            + "mayores de edad, saben que escribo aquí su nombre, documento, dirección, celular y correo para generar este contrato, y me autorizaron a "
            + "hacerlo. Les compartí o les compartiré la política de datos de Nidal Inmuebles. Si alguna me pide retirar sus datos, los borraré o avisaré "
            + "a nidalinmuebles@gmail.com.";

    public static final String DATOS = "Autorizo a Nidal Inmuebles a tratar mis datos y los del contrato que escribo en este formulario solo para generar el "
            + "documento, permitirme descargarlo, atender la compra y cumplir la ley. El contenido del contrato se borra 30 días después de la compra; los "
            + "borradores sin pagar, a los 7 días. La prueba de la compra se conserva por el tiempo que exige la ley. Puedo conocer, corregir, pedir que "
            + "borren mis datos o retirar esta autorización en nidalinmuebles@gmail.com. Más información en la política de datos.";

    public static final String MENSAJE = "Hola. Voy a generar nuestro contrato de arriendo en Nidal Inmuebles. Para eso necesito escribir tu nombre, tipo y número "
            + "de documento, dirección, celular y correo. Solo se usan para hacer el contrato y se borran de la plataforma a más tardar 30 días después. "
            + "Puedes conocer, corregir o pedir que borren tus datos en nidalinmuebles@gmail.com. Política: https://nidalinmuebles.com/politica-de-datos. "
            + "¿Me autorizas?";

    static final String PRUEBA_DATOS = "CONTRATOS-1:" + AutorizacionDatos.hash(DATOS) + ";CONTRATO-TERCEROS-1:" + AutorizacionDatos.hash(TERCEROS);
    static final String PRUEBA_USO = "CONTRATO-USO-1:" + AutorizacionDatos.hash(USO);

    private AvisosContrato() {}
}
