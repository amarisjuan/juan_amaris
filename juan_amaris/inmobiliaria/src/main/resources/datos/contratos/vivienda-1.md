# CONTRATO DE ARRENDAMIENTO DE VIVIENDA URBANA

{{#si esIndependiente}}**Modalidad:** {{modalidadContrato}} (Ley 820 de 2003, artículo 4).{{/si}}
{{#si esCompartida}}**Modalidad:** cuarto en vivienda compartida (Ley 820 de 2003, artículo 4, literal c).{{/si}}
{{#si esPension}}**Modalidad:** cuarto en pensión (Ley 820 de 2003, artículo 4, literal d).{{/si}}

**Documento n.º:** {{codigoDocumento}}

## PARTES

**ARRENDADOR**

{{#si arrendadorEsPersona}}{{arrendadorNombre}}, mayor de edad, con {{arrendadorTipoDocumento}} n.º {{arrendadorNumeroDocumento}}.{{/si}}
{{#si arrendadorEsEmpresa}}{{arrendadorNombre}}, con {{arrendadorTipoDocumento}} n.º {{arrendadorNumeroDocumento}}, representada por {{arrendadorRepresentanteNombre}}, con {{arrendadorRepresentanteTipoDocumento}} n.º {{arrendadorRepresentanteNumeroDocumento}}.{{/si}}
Actúa en calidad de {{arrendadorCalidad}}.
Dirección de notificaciones: {{arrendadorDireccion}}, {{arrendadorCiudad}}. Celular: {{arrendadorTelefono}}. Correo: {{arrendadorCorreo}}.
{{#si hayMatriculaArrendador}}Matrícula de arrendador n.º {{arrendadorMatricula}}.{{/si}}

**ARRENDATARIO**

{{arrendatario1Nombre}}, mayor de edad, con {{arrendatario1TipoDocumento}} n.º {{arrendatario1NumeroDocumento}}. Celular: {{arrendatario1Telefono}}. Correo: {{arrendatario1Correo}}.
{{#si hayArrendatario2}}{{arrendatario2Nombre}}, mayor de edad, con {{arrendatario2TipoDocumento}} n.º {{arrendatario2NumeroDocumento}}. Celular: {{arrendatario2Telefono}}. Correo: {{arrendatario2Correo}}.{{/si}}
{{#si hayArrendatario3}}{{arrendatario3Nombre}}, mayor de edad, con {{arrendatario3TipoDocumento}} n.º {{arrendatario3NumeroDocumento}}. Celular: {{arrendatario3Telefono}}. Correo: {{arrendatario3Correo}}.{{/si}}
Dirección de notificaciones: {{arrendatariosDireccion}}.
{{#si variosArrendatarios}}Las personas anteriores se llaman en conjunto "el arrendatario" y responden solidariamente: cada una puede ser requerida por el total de las obligaciones del contrato (Ley 820 de 2003, artículo 7).{{/si}}

{{#si hayCodeudor}}**CODEUDOR SOLIDARIO**

{{codeudorNombre}}, mayor de edad, con {{codeudorTipoDocumento}} n.º {{codeudorNumeroDocumento}}.
Dirección de notificaciones: {{codeudorDireccion}}, {{codeudorCiudad}}. Celular: {{codeudorTelefono}}. Correo: {{codeudorCorreo}}.{{/si}}

Las partes celebran este contrato, que se rige por la Ley 820 de 2003, por el Código Civil en lo que esa ley no regula y por las siguientes cláusulas:

## CLÁUSULAS

**PRIMERA. Objeto y destinación.** El arrendador entrega al arrendatario, a título de arrendamiento, el goce del inmueble descrito en la cláusula segunda{{#si esCuarto}}, en la parte allí indicada{{/si}}, y el arrendatario paga por ese goce el precio pactado. El inmueble se destina únicamente a vivienda. No podrá usarse como local, oficina abierta al público ni alojamiento turístico o por días.

**SEGUNDA. Inmueble arrendado.** {{inmuebleTipo}} en {{inmuebleDireccion}}, barrio {{inmuebleBarrio}}, {{inmuebleCiudad}}, {{inmuebleDepartamento}}. Tiene {{numeroHabitaciones}} habitación(es) y {{numeroBanos}} baño(s). {{#si hayArea}}Área aproximada: {{inmuebleArea}} metros cuadrados. {{/si}}{{#si hayMatriculaInmobiliaria}}Matrícula inmobiliaria n.º {{inmuebleMatriculaInmobiliaria}}. {{/si}}{{#si esPropiedadHorizontal}}Hace parte del edificio o conjunto {{conjuntoNombre}}, sometido a propiedad horizontal.{{/si}}

{{#si esCuarto}}Parte arrendada: se arrienda solamente un cuarto de ese inmueble, así: {{cuartoDescripcion}}. El cuarto tiene {{cuartoBano}}. El arrendatario puede usar, junto con los demás habitantes, estas zonas y servicios compartidos: {{zonasCompartidas}}. En la vivienda habita(n) también {{cuartoConviveCon}}. El resto del inmueble no hace parte del arrendamiento.{{/si}}

{{#si sinParqueadero}}Parqueadero: no se incluye.{{/si}}{{#si hayParqueadero}}Parqueadero: se incluye {{parqueadero}}, identificado así: {{parqueaderoIdentificacion}}. Solo puede usarse para estacionar vehículos.{{/si}}
{{#si hayCuartoUtil}}Cuarto útil o bodega: se incluye, identificado así: {{cuartoUtilIdentificacion}}.{{/si}}

**TERCERA. Término y entrega.** El contrato dura {{duracionMeses}} mes(es), desde el {{fechaInicio}} hasta el {{fechaFin}}. El arrendador entregará el inmueble{{#si esCuarto}} (la parte arrendada y el acceso a las zonas compartidas){{/si}} el {{fechaEntrega}}, en buen estado de servicio, seguridad y sanidad, con {{numeroLlaves}} juego(s) de llaves o medios de acceso.

**CUARTA. Prórroga.** Si ninguna de las partes lo termina en la forma que permite la ley, el contrato se entiende prorrogado en iguales condiciones y por el mismo término inicial, siempre que cada parte haya cumplido sus obligaciones y el arrendatario acepte los reajustes del canon autorizados por la ley (Ley 820 de 2003, artículo 6).

**QUINTA. Canon y forma de pago.** El canon mensual es de ${{canon}} ({{canonLetras}}). Se paga por {{modalidadPago}}, dentro de los primeros {{diasPago}} días de cada período mensual, mediante {{medioPago}}. El primer pago se hará el {{fechaPrimerPago}}. Si el pago es por transferencia o consignación, el arrendador informará por escrito los datos de la cuenta; cualquier cambio de cuenta debe confirmarse por otro medio antes de pagar.
El arrendador o quien reciba el pago expedirá un comprobante escrito con la fecha, el valor y el período pagado (Ley 820 de 2003, artículo 11). Si el arrendador se niega a recibir el pago, el arrendatario podrá consignarlo en la forma prevista en el artículo 10 de la misma ley.
Las partes declaran que el canon no supera el uno por ciento (1 %) del valor comercial del inmueble o de la parte arrendada, y que para ese cálculo el valor comercial no excede dos (2) veces el avalúo catastral vigente (Ley 820 de 2003, artículo 18).
{{#si aplicaTopeSismo}}El arrendador declara, además, que el canon no supera el del último contrato ejecutado sobre este inmueble antes del sismo del 10 de agosto de 2026, incrementado como máximo en la variación del IPC del año anterior, en lo que resulte aplicable el artículo 8 del Decreto Legislativo 1423 de 2026.{{/si}}

**SEXTA. Reajuste del canon.** {{#si reajusteIpc}}Cada doce (12) meses de ejecución del contrato bajo un mismo precio, el arrendador podrá aumentar el canon hasta en el cien por ciento (100 %) de la variación del índice de precios al consumidor (IPC) certificada por el DANE para el año calendario inmediatamente anterior, sin superar el tope del artículo 18 de la Ley 820 de 2003. El arrendador informará por escrito el monto del aumento y la fecha en que empieza, por servicio postal autorizado o por el medio pactado en la cláusula de notificaciones. Sin ese aviso, el aumento no obliga al arrendatario (Ley 820 de 2003, artículo 20).{{/si}}{{#si sinReajuste}}Las partes acuerdan que el canon no se aumentará durante el término inicial ni durante sus prórrogas, salvo acuerdo escrito posterior que respete el límite del artículo 20 de la Ley 820 de 2003.{{/si}}

**SÉPTIMA. Servicios públicos.** El pago de los servicios del inmueble se reparte así:

| Servicio | Quién lo paga |
|---|---|
| Energía | {{servicioEnergia}} |
| Acueducto, alcantarillado y aseo | {{servicioAcueducto}} |
| Gas | {{servicioGas}} |
| Internet y televisión | {{servicioInternet}} |

{{#si hayServiciosCompartidos}}Los servicios compartidos se reparten de esta manera: {{repartoServicios}}. Quien reciba la factura la mostrará a los demás antes de cobrar.{{/si}}
Quien tenga a su cargo un servicio lo pagará a tiempo y mostrará los comprobantes cuando la otra parte los pida. El arrendador no podrá suspender los servicios como medio de presión.
{{#si hayGarantiaServicios}}Garantía de servicios públicos: el arrendatario constituirá, a favor de cada empresa prestadora de los servicios a su cargo, la garantía o fianza del artículo 15 de la Ley 820 de 2003, sin exceder el límite legal de dos (2) períodos consecutivos de facturación. Esa garantía se entrega para remitirla a la empresa prestadora; no es un depósito a favor del arrendador.{{/si}}

**OCTAVA. Administración y propiedad horizontal.** {{#si sinAdministracion}}El inmueble no paga cuota de administración.{{/si}}{{#si administracionArrendador}}La cuota ordinaria de administración la paga el arrendador y está incluida en el canon.{{/si}}{{#si administracionArrendatario}}La cuota ordinaria de administración está a cargo del arrendatario, en forma adicional al canon. Hoy es de ${{valorAdministracion}} mensuales y cambiará según lo que apruebe la copropiedad. Las cuotas extraordinarias están a cargo del arrendador.{{/si}}
{{#si esPropiedadHorizontal}}El arrendador entregará al arrendatario copia de la parte normativa del reglamento de propiedad horizontal (Ley 820 de 2003, artículo 8, numeral 4) y el arrendatario cumplirá ese reglamento.{{/si}}

**NOVENA. Servicios, cosas o usos adicionales.** {{#si sinAdicionales}}No se pactan servicios, cosas ni usos adicionales.{{/si}}{{#si hayServiciosAdicionales}}El arrendador suministrará estos servicios adicionales: {{serviciosAdicionales}}. {{/si}}{{#si adicionalesIncluidos}}Su valor está incluido en el canon. {{/si}}{{#si adicionalesAparte}}Su valor es de ${{valorServiciosAdicionales}} mensuales, que se pagan junto con el canon y que no exceden el cincuenta por ciento (50 %) de este (Ley 820 de 2003, artículo 2). {{/si}}{{#si amoblado}}El inmueble se entrega amoblado, con los bienes del Anexo 1. El arrendatario los usará con cuidado y los devolverá al terminar, salvo el desgaste por el uso normal. Su uso está incluido en el canon.{{/si}}

**DÉCIMA. Garantías.** No se exige ni se entrega depósito en dinero, ni otra caución real, para garantizar las obligaciones del arrendatario, ni en este contrato ni en otro documento, porque la ley lo prohíbe (Ley 820 de 2003, artículo 16).
{{#si sinGarantia}}Las partes no pactan ninguna otra garantía.{{/si}}
{{#si hayCodeudor}}El codeudor se obliga solidariamente con el arrendatario, frente al arrendador, al pago del canon, los servicios, la administración y las demás sumas a cargo del arrendatario, durante el término inicial, sus prórrogas y hasta la restitución del inmueble. El arrendador podrá cobrarle a él, al arrendatario o a todos. El codeudor recibirá copia de este contrato con firmas originales.{{/si}}
{{#si hayPoliza}}El cumplimiento se respalda con un seguro de arrendamiento o fianza expedido por {{polizaEntidad}}, cuyo costo asume {{polizaPagador}}. Ese respaldo se rige por sus propias condiciones, que las partes deben leer antes de firmar.{{/si}}

**DÉCIMA PRIMERA. Obligaciones del arrendador.** El arrendador se obliga a:
1. Entregar el inmueble en la fecha pactada, en buen estado de servicio, seguridad y sanidad, con los servicios, cosas y usos acordados.
2. Mantenerlo en condiciones de servir para vivienda y hacer las reparaciones necesarias que no correspondan al arrendatario.
3. Respetar la tranquilidad y la intimidad del arrendatario.
4. Entregar al arrendatario{{#si hayCodeudor}} y al codeudor{{/si}} copia del contrato con firmas originales, a más tardar dentro de los diez (10) días siguientes a su celebración (Ley 820 de 2003, artículo 8, numeral 3).
5. Cumplir las demás obligaciones de la ley.
{{#si esCuarto}}6. Mantener en funcionamiento, seguras y limpias las zonas y servicios de uso común, hacer por su cuenta las reparaciones que no sean atribuibles a los arrendatarios y velar por el orden interno de la vivienda.{{/si}}

**DÉCIMA SEGUNDA. Obligaciones del arrendatario.** El arrendatario se obliga a:
1. Pagar el canon y los demás valores a su cargo en la forma y fechas pactadas.
2. Cuidar el inmueble y los bienes recibidos, y reparar los daños causados por mal uso o por su culpa.
3. Avisar pronto al arrendador los daños que este deba reparar.
4. Cumplir las reglas de este contrato, las normas de convivencia y, si aplica, el reglamento de propiedad horizontal.
5. Restituir el inmueble al terminar el contrato.
{{#si esCuarto}}6. Cuidar las zonas y servicios de uso común y reparar los daños que les cause por su culpa o la de sus visitantes.{{/si}}

**DÉCIMA TERCERA. Reparaciones y mejoras.** Las reparaciones locativas, es decir, las que se originan en el uso diario o en descuidos del arrendatario, están a su cargo; no responde por el desgaste normal, la fuerza mayor ni la mala calidad del inmueble (Código Civil, artículos 1998 y 2028). Las demás reparaciones necesarias están a cargo del arrendador. Si el arrendador, avisado, no hace a tiempo una reparación indispensable no locativa, el arrendatario podrá hacerla y descontar su costo del canon, hasta el treinta por ciento (30 %) de cada mensualidad (Ley 820 de 2003, artículo 27). Para hacer mejoras, cambios o ampliaciones, el arrendatario necesita autorización previa y escrita del arrendador, en la que se dirá quién las paga.

**DÉCIMA CUARTA. Reglas de uso y convivencia.**
- **Ocupantes.** Vivirán en {{#si esIndependiente}}el inmueble{{/si}}{{#si esCuarto}}el cuarto arrendado{{/si}} máximo {{numeroOcupantes}} persona(s), incluidos los arrendatarios. El nacimiento o la llegada de hijos menores del arrendatario no es incumplimiento.
- **Mascotas.** {{#si mascotasPermitidas}}Se permiten. El arrendatario responde por su cuidado, el aseo, el ruido y los daños que causen.{{/si}}{{#si mascotasConCondiciones}}Se permiten con estas condiciones: {{mascotasCondiciones}}. El arrendatario responde por su cuidado, el aseo, el ruido y los daños que causen.{{/si}}{{#si mascotasProhibidas}}No se permiten. Esta regla no se aplica a los perros guía o de asistencia que una persona necesite por su discapacidad.{{/si}}
- **Fumar.** {{#si fumarPermitido}}Se permite, sin afectar a los demás habitantes y vecinos. En las zonas comunales cerradas no se puede fumar.{{/si}}{{#si fumarEnZonas}}Solo se permite en estos lugares: {{fumarZonas}}.{{/si}}{{#si fumarProhibido}}No se permite fumar ni vapear dentro del inmueble.{{/si}}
- **Visitas.** {{#si visitasLibres}}Se permiten, respetando la convivencia.{{/si}}{{#si visitasConReglas}}Se permiten con estas reglas: {{visitasReglas}}.{{/si}}
{{#si haySilencio}}- **Horario de silencio.** De {{silencioDesde}} a {{silencioHasta}} se evitarán ruidos que molesten a los demás.{{/si}}
{{#si hayOtrasReglas}}- **Otras reglas acordadas.** {{otrasReglas}}.{{/si}}

**DÉCIMA QUINTA. Subarriendo y cesión.** {{#si subarriendoProhibido}}El arrendatario no puede subarrendar, en todo o en parte, ni ceder el contrato, sin autorización previa y escrita del arrendador (Ley 820 de 2003, artículo 17).{{/si}}{{#si subarriendoAutorizado}}El arrendador autoriza al arrendatario a subarrendar parcialmente, solo para vivienda, con estas condiciones: {{subarriendoCondiciones}}. El arrendatario sigue respondiendo ante el arrendador. Ceder el contrato o subarrendar todo el inmueble requiere otra autorización previa y escrita (Ley 820 de 2003, artículo 17).{{/si}}

**DÉCIMA SEXTA. Ingreso del arrendador.** El arrendador podrá visitar el inmueble{{#si esCuarto}} o entrar al cuarto arrendado{{/si}} para revisarlo, repararlo o mostrarlo, en horas del día, con aviso de al menos dos (2) días y con el consentimiento del arrendatario, que no lo negará sin razón. En una emergencia, como un incendio o una fuga, podrá actuarse de inmediato y se informará al arrendatario. El arrendador no podrá cambiar las cerraduras, retirar los bienes del arrendatario ni impedirle la entrada; la restitución forzada solo la ordena la autoridad competente.

**DÉCIMA SÉPTIMA. Terminación.** El contrato puede terminar en cualquier momento por acuerdo escrito de las partes (Ley 820 de 2003, artículo 21) o en los siguientes casos:

*a) Por incumplimiento del arrendatario* (artículo 22, numerales 1 a 6): no pagar el canon o sus reajustes a tiempo; no pagar los servicios públicos, cuando cause su desconexión o pérdida, o las expensas comunes a su cargo; subarrendar, ceder o cambiar el destino del inmueble sin autorización; afectar en forma reiterada la tranquilidad de los vecinos o usar el inmueble para actos ilícitos, comprobado ante la autoridad policiva; hacer mejoras o cambios sin autorización o destruir el inmueble; o violar el reglamento de propiedad horizontal.

*b) Por incumplimiento del arrendador* (artículo 24, numerales 1 a 3): causar la suspensión de los servicios públicos, por acción premeditada o por mora en pagos a su cargo; afectar gravemente y en forma reiterada el goce del inmueble, comprobado ante la autoridad policiva; o desconocer derechos que la ley o el contrato dan al arrendatario.

{{#si esPension}}*c) Por decisión de cualquiera de las partes:* por tratarse de un contrato de pensión con término inferior a un año, cualquiera podrá terminarlo antes del vencimiento con aviso previo y escrito de diez (10) días, sin pagar indemnización (Ley 820 de 2003, artículo 4, literal d).{{/si}}
{{#si noEsPension}}*c) Por decisión del arrendatario:*
- Al vencimiento del término inicial o de una prórroga, sin indemnización, con aviso escrito enviado con al menos tres (3) meses de anticipación a esa fecha (artículo 24, numeral 5).
- Antes del vencimiento, durante el término inicial o las prórrogas, con aviso escrito de al menos tres (3) meses y el pago de una indemnización igual a tres (3) meses de canon (artículos 24, numeral 4, y 25).

*d) Por decisión del arrendador:*
- Durante las prórrogas, con aviso escrito de al menos tres (3) meses y el pago de una indemnización igual a tres (3) meses de canon (artículos 22, numeral 7, y 23).
- Al vencimiento del término inicial o de una prórroga, con aviso escrito de al menos tres (3) meses, si: el propietario o poseedor necesita el inmueble para vivir en él por un (1) año o más; debe demolerse o desocuparse para obras; o debe entregarse por una compraventa. En estos casos acompañará al aviso la constancia de una caución por seis (6) meses de canon a favor del arrendatario (artículo 22, numeral 8, literales a, b y c).
- Al vencimiento, por su plena voluntad, si el contrato ha durado al menos cuatro (4) años, con aviso escrito de al menos tres (3) meses y una indemnización igual a uno punto cinco (1,5) meses de canon (artículo 22, numeral 8, literal d).

Los avisos de los literales c) y d) se envían por servicio postal autorizado. Si no hay constancia escrita del aviso, el contrato se entiende renovado por un término igual al inicial. El arrendatario a quien se deba una indemnización puede permanecer en el inmueble hasta que se le pague o se le asegure el pago (artículo 26).{{/si}}

**DÉCIMA OCTAVA. Restitución.** Al terminar el contrato, el arrendatario entregará el inmueble{{#si esCuarto}} (la parte arrendada){{/si}} en el estado en que lo recibió, salvo el desgaste por el uso normal y el paso del tiempo, con las llaves, los bienes del inventario si lo hay y los servicios a su cargo pagados hasta ese día. Las partes firmarán un acta con el estado del inmueble, las lecturas de los contadores y las cuentas pendientes. Los consumos que se facturen después, correspondientes a su ocupación, los pagará el arrendatario cuando se le presente la factura.

**DÉCIMA NOVENA. Incumplimiento y cobro.** Las obligaciones de pagar dinero que nacen de este contrato pueden cobrarse por vía ejecutiva con base en él (Ley 820 de 2003, artículo 14, y Código General del Proceso, artículo 422).
{{#si hayInteresMora}}Los cánones no pagados a tiempo causan el interés legal del seis por ciento (6 %) anual, desde el día siguiente al vencimiento del plazo y hasta el pago (Código Civil, artículo 1617).{{/si}}
{{#si hayClausulaPenal}}Cláusula penal: la parte que incumpla de forma grave sus obligaciones pagará a la otra una suma equivalente a {{clausulaPenalCanones}} canon(es) mensual(es) vigente(s), hoy ${{clausulaPenalValor}}. Aplica por igual al arrendador y al arrendatario. No se causa cuando una parte termina el contrato en la forma prevista por la ley, caso en el que solo se debe la indemnización legal que corresponda, y no se suma a esa indemnización.{{/si}}

**VIGÉSIMA. Notificaciones.** Las partes{{#si hayCodeudor}} y el codeudor{{/si}} recibirán notificaciones judiciales y extrajudiciales en las direcciones indicadas al inicio, que se mantienen válidas mientras no se informe por escrito y por servicio postal autorizado su cambio (Ley 820 de 2003, artículo 12). {{#si aceptaNotificacionCorreo}}Las partes aceptan como mecanismo de notificación personal el correo electrónico indicado al inicio, para informar el reajuste del canon y para las comunicaciones corrientes. Los avisos de terminación se enviarán en todo caso por servicio postal autorizado.{{/si}}{{#si soloNotificacionPostal}}Todas las comunicaciones que la ley exige por escrito se enviarán por servicio postal autorizado.{{/si}}

**VIGÉSIMA PRIMERA. Datos personales.** Cada firmante autoriza a los demás a usar sus datos personales contenidos en este contrato solo para celebrarlo, ejecutarlo, cobrarlo, terminarlo y cumplir la ley, y se compromete a proteger los que recibe (Ley 1581 de 2012). Los firmantes saben que los datos se escribieron en la plataforma Nidal Inmuebles para generar este documento y que pueden ejercer sus derechos ante ella en nidalinmuebles@gmail.com, según la política publicada en https://nidalinmuebles.com/politica-de-datos.

**VIGÉSIMA SEGUNDA. Origen del documento.** Las partes escogieron libremente usar este modelo, escribieron los datos, revisaron el texto completo y decidieron firmarlo. Nidal Inmuebles es solo la plataforma con la que se generó el documento: no es parte del contrato, ni arrendador, ni intermediario, ni codeudor, ni representante de ninguna de las partes, y no responde por el cumplimiento de lo que ellas pactan.

**VIGÉSIMA TERCERA. Acuerdos finales.** {{#si hayAcuerdosAdicionales}}Las partes acuerdan además: {{acuerdosAdicionales}}. {{/si}}Cualquier cambio a este contrato debe constar por escrito y estar firmado por las partes. Si alguna cláusula contradice una norma obligatoria de la Ley 820 de 2003, se aplica la norma y las demás cláusulas siguen vigentes. {{#si hayInventario}}El Anexo 1 hace parte del contrato.{{/si}}

## FIRMAS

{{#si firmaManuscrita}}Las partes firman en {{ciudadFirma}}, el {{fechaFirma}}, en {{numeroEjemplares}} ejemplares del mismo tenor, uno para cada firmante.{{/si}}
{{#si firmaElectronica}}Las partes acuerdan firmar este contrato electrónicamente, con un método que identifica a cada firmante y permite detectar cambios posteriores al documento, con los mismos efectos de la firma manuscrita (Ley 527 de 1999, artículo 7, y Decreto 2364 de 2012). Lugar: {{ciudadFirma}}. Fecha del documento: {{fechaFirma}}. Cada firmante recibe el archivo firmado.{{/si}}

**EL ARRENDADOR**

Firma: ______________________________
{{#si arrendadorEsPersona}}{{arrendadorNombre}}
{{arrendadorTipoDocumento}} n.º {{arrendadorNumeroDocumento}}{{/si}}
{{#si arrendadorEsEmpresa}}{{arrendadorRepresentanteNombre}}, en representación de {{arrendadorNombre}}
{{arrendadorTipoDocumento}} n.º {{arrendadorNumeroDocumento}}{{/si}}

**EL ARRENDATARIO**

Firma: ______________________________
{{arrendatario1Nombre}}
{{arrendatario1TipoDocumento}} n.º {{arrendatario1NumeroDocumento}}

{{#si hayArrendatario2}}Firma: ______________________________
{{arrendatario2Nombre}}
{{arrendatario2TipoDocumento}} n.º {{arrendatario2NumeroDocumento}}{{/si}}

{{#si hayArrendatario3}}Firma: ______________________________
{{arrendatario3Nombre}}
{{arrendatario3TipoDocumento}} n.º {{arrendatario3NumeroDocumento}}{{/si}}

{{#si hayCodeudor}}**EL CODEUDOR SOLIDARIO**

Firma: ______________________________
{{codeudorNombre}}
{{codeudorTipoDocumento}} n.º {{codeudorNumeroDocumento}}{{/si}}

{{#si hayInventario}}## ANEXO 1. INVENTARIO Y ESTADO DE ENTREGA

Inmueble: {{inmuebleDireccion}}, {{inmuebleCiudad}}. Fecha de entrega: {{fechaEntrega}}.

| Cantidad | Elemento | Estado al entregar |
|---|---|---|
{{inventarioItems}}

Lecturas de contadores (se escriben a mano el día de la entrega): energía ____________ agua ____________ gas ____________

Estado general del inmueble: {{estadoInmueble}}.

Se recomienda guardar fotos con fecha. Si al revisar el inmueble aparecen daños que no están en este anexo, el arrendatario los informará por escrito al arrendador.

Firma del arrendador: ____________________     Firma del arrendatario: ____________________{{/si}}

<!-- PIE -->
Documento generado en Nidal Inmuebles (nidalinmuebles.com) con los datos escritos por el usuario. Nidal Inmuebles no es parte de este contrato, no verificó la identidad de los firmantes ni la información y no presta asesoría jurídica. Documento n.º {{codigoDocumento}}. Plantilla {{versionPlantilla}}. Generado el {{fechaGeneracion}}.
