package com.example.data.model

enum class LeadSource(val displayName: String) {
    WHATSAPP("WhatsApp"),
    FACEBOOK("Facebook"),
    LLAMADA("Llamada"),
    REFERIDO("Referido")
}

enum class CreditType(val displayName: String) {
    INFONAVIT("Infonavit"),
    FOVISSSTE("Fovissste"),
    BANCARIO("Bancario"),
    COFINAVIT("Cofinavit"),
    CONTADO("Contado / Recursos propios"),
    OTRO("Otro")
}

enum class CreditSufficiency(val displayName: String, val shortLabel: String) {
    SUFFICIENT("Sí alcanza", "Sí alcanza"),
    INSUFFICIENT("No alcanza - requiere diferencia", "Requiere diferencia"),
    TO_VERIFY("Por verificar", "Por verificar")
}

enum class CoBorrowerRelation(val displayName: String) {
    CONYUGE("Cónyuge"),
    FAMILIAR("Familiar"),
    CORRESIDENCIAL("Corresidencial")
}

enum class CoBorrowerCreditType(val displayName: String) {
    INFONAVIT("Infonavit"),
    FOVISSSTE("Fovissste"),
    BANCARIO("Bancario")
}

enum class AppointmentMotive(val displayName: String) {
    CASAS_MUESTRA("Conocer casas muestra"),
    REVISION_CREDITO("Revisión de crédito / precalificación"),
    ENTREGA_PAPELERIA("Entrega de papelería"),
    FIRMA_CONTRATO("Firma de contrato / apartado"),
    FIRMA_ESCRITURAS("Firma de escrituras en notaría"),
    ENTREGA_VIVIENDA("Entrega de vivienda")
}

enum class ProspectStatus(val displayName: String) {
    NUEVO("Nuevo"),
    CONTACTADO("Contactado"),
    CITA_AGENDADA("Cita Agendada"),
    EN_TRAMITE("En trámite de crédito"),
    ESCRITURADO("Escriturado"),
    NO_VIABLE("No viable")
}

data class CountryLada(
    val code: String,
    val label: String
)

object LadaOptions {
    val items = listOf(
        CountryLada("+52", "+52 México"),
        CountryLada("+1", "+1 EUA / Canadá"),
        CountryLada("+34", "+34 España"),
        CountryLada("+57", "+57 Colombia"),
        CountryLada("+54", "+54 Argentina"),
        CountryLada("+51", "+51 Perú"),
        CountryLada("+56", "+56 Chile")
    )
}

object PropertySuggestions {
    val defaultOptions = listOf(
        "Residencial Los Encinos - Modelo Roble",
        "Residencial Los Encinos - Modelo Cedro",
        "Valle Real - Modelo Alondra",
        "Valle Real - Modelo Magnolia",
        "Puerta del Sol - Planta Baja",
        "Puerta del Sol - Dúplex",
        "Bosques de la Sierra - Modelo Premium"
    )
}
