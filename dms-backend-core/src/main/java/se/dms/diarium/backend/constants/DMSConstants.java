package se.dms.diarium.backend.constants;

public class DMSConstants {

    /********** Operation DMS category **********/
    public static final String DMS_OPERATION_CATEGORY = "DMS";

    public static final String DMS_OPERATION_CATEGORY_ARCHIVE = "DMS.Archive";

    public static final String DMS_OPERATION_CATEGORY_ARENDE = "DMS.Arende";

    public static final String DMS_OPERATION_CATEGORY_EXPORT = "DMS.Export";

    public static final String DMS_OPERATION_CATEGORY_HANDLING = "DMS.Handling";

    public static final String DMS_OPERATION_CATEGORY_IMPORTER = "DMS.Importer";

    public static final String DMS_OPERATION_CATEGORY_LIFECYCLE = "DMS.Lifecycle";

    public static final String DMS_OPERATION_CATEGORY_MAIL = "DMS.Mail";

    public static final String DMS_OPERATION_CATEGORY_STATISTICS = "DMS.Statistics";

    public static final String DMS_OPERATION_CATEGORY_SUGGESTION = "DMS.Suggestion";

    public static final String DMS_OPERATION_CATEGORY_TEMPLATE = "DMS.Template";

    /********** Document types **********/
    public static final String TYPE_AR = "Ar";

    public static final String TYPE_ARENDE = "Arende";

    public static final String TYPE_ARENDEFAS = "Arendefas";

    public static final String TYPE_ARENDEFASER = "Arendefaser";

    public static final String TYPE_ARKIV = "Arkiv";

    public static final String TYPE_ARKIVAR = "ArkivAr";

    public static final String TYPE_ARKIVUTRYMME = "Arkivutrymme";

    public static final String TYPE_BEREDNINGSBESLUT = "Beredningsbeslut";

    public static final String TYPE_BEREDNINGSBESLUTSTYPER = "Beredningsbeslutstyper";

    public static final String TYPE_BESLUT = "Beslut";

    public static final String TYPE_BESLUTSTYPER = "Beslutstyper";

    public static final String TYPE_CHECKLISTA = "Checklista";

    public static final String TYPE_CHECKLISTOR = "Checklistor";

    public static final String TYPE_DIARIUM = "Diarium";

    public static final String TYPE_EPOSTMALL = "EPostmall";

    public static final String TYPE_EPOSTMALLAR = "EPostmallar";

    public static final String TYPE_EXPORT = "Export";

    public static final String TYPE_EXPORTAR = "ExportAr";

    public static final String TYPE_EXPORTUTRYMME = "Exportutrymme";

    public static final String TYPE_FIL = "Fil";

    public static final String TYPE_HANDLING = "Handling";

    public static final String TYPE_HANDLAGGNINGSSTATUS = "Handlaggningsstatus";

    public static final String TYPE_HANDLAGGNINGSSTATUSAR = "Handlaggningsstatusar";

    public static final String TYPE_HANDLINGSTYP = "Handlingstyp";

    public static final String TYPE_HANDLINGSTYPER = "Handlingstyper";

    public static final String TYPE_IMPORTFIL = "Importfil";

    public static final String TYPE_IMPORTMAPP = "Importmapp";

    public static final String TYPE_INFORMATIONSFORVALTNING = "Informationsforvaltning";

    public static final String TYPE_KLASS = "Klass";

    public static final String TYPE_KLASSIFICERINGSSTRUKTUR = "Klassificeringsstruktur";

    public static final String TYPE_KLASSIFICERINGSSTRUKTURER = "Klassificeringsstrukturer";

    public static final String TYPE_KLASSTYP = "Klasstyp";

    public static final String TYPE_KLASSTYPER = "Klasstyper";

    public static final String TYPE_LAGRUM = "Lagrum";

    public static final String TYPE_LAGRUMSBESKRIVNINGAR = "Lagrumsbeskrivningar";

    public static final String TYPE_MAILMESSAGE = "MailMessage"; // Nuxeo standard

    public static final String TYPE_MALLAR = "Mallar";

    public static final String TYPE_MYNDIGHET = "Myndighet";

    public static final String TYPE_ORGANISATION = "Organisation";

    public static final String TYPE_ORGANISATIONSDEL = "Organisationsdel";

    public static final String TYPE_ORIGINALFIL = "Originalfil";

    public static final String TYPE_UTKAST = "Utkast";

    public static final String TYPE_UTKASTMALL = "Utkastmall";

    public static final String TYPE_UTKASTMALLAR = "Utkastmallar";

    public static final String TYPE_VARIANT = "Variant";

    /********** Document types - schema name **********/
    public static final String SCHEMA_FIL = "fil";

    public static final String SCHEMA_VARIANT = "variant";

    /********** Additional schema **********/
    public static final String SCHEMA_ARBETSFLODEN = "arbetsfloden";

    public static final String SCHEMA_DMSMETADATAANPASSED = "dmsmetadataanpassad";

    public static final String SCHEMA_DMSMETADATADEFINITION = "dmsmetadatadefinition";

    public static final String SCHEMA_HANDLING = "handling";

    public static final String SCHEMA_IMPORT = "import";

    public static final String SCHEMA_CV_VARDEFORRAD = "cv";

    /********** Vocabularies **********/
    public static final String VOC_ARENDERIKTNING_INTERN = "intern";

    public static final String VOC_ARENDERIKTNING_IN = "in";

    public static final String VOC_ARENDERIKTNING_UR = "ut";

    public static final String VOC_ARKIVERINGSREGEL = "Arkiveringsregel";

    public static final String VOC_BEHORIGHETSSTATUS = "Behorighetsstatus";

    public static final String VOC_HANDLAGGNINGSSTATUS = "Handlingstatus";

    public static final String VOC_HANDLAGGNINGSSTATUS_HANDLAGGNINGEJPABORJAD = "handlaggningEjPaborjad";

    public static final String VOC_HANDLAGGNINGSSTATUS_HANDLAGGNINGPAGAR = "handlaggningPagar";

    public static final String VOC_HANDLAGGNINGSSTATUS_INVANTARKOMPLETTERING = "invantarKomplettering";

    public static final String VOC_HANDLAGGNINGSSTATUS_HANDLAGGNINGAVSLUTAD = "handlaggningAvslutad";

    public static final String VOC_HANDLAGGNINGSSTATUS_ARENDESATTPAPAUS = "arendeSattPaPaus";

    public static final String VOC_FILTYP_HUVUDFIL = "huvudfil";

    public static final String VOC_FILTYP_BILAGA = "bilaga";

    public static final String VOC_SAKERHETSSKYDDSKLASSIFICERING = "Sakerhetsskyddsklassificering";

    public static final String VOC_SEKRETESS = "Sekretess";

    public static final String VOC_SEKRETESS_EJ_KLASSAD = "ejKlassad";

    public static final String VOC_SEKRETESS_INGEN = "ingenSekretess";

    public static final String VOC_SEKRETESS_STARK = "starkSekretess";

    public static final String VOC_SEKRETESS_SVAG = "svagSekretess";

    /********** LIFECYCLE STATE **********/
    public static final String LF_STATE_ARENDE_ARKIVERAT = "arkiverat";

    public static final String LF_STATE_ARENDE_AVSLUTATAVHANDLAGGARE = "avslutatAvHandlaggare";

    public static final String LF_STATE_ARENDE_AVSTALLT = "avstallt";

    public static final String LF_STATE_ARENDE_BESLUTAT = "beslutat";

    public static final String LF_STATE_ARENDE_EXPEDIERAT = "expedierat";

    public static final String LF_STATE_ARENDE_GALLRAT = "gallrat";

    public static final String LF_STATE_ARENDE_MAKULERAT = "makulerat";

    public static final String LF_STATE_ARENDE_REGISTRERAT = "registrerat";

    public static final String LF_STATE_ARENDE_UNDERFORDELNING = "underFordelning";

    public static final String LF_STATE_ARENDE_UNDERHANDLAGGNING = "underHandlaggning";

    public static final String LF_STATE_ARENDE_STANGT = "stangt";

    public static final String LF_SUPERSTATE_ARENDE_OPPET = "oppet";

    public static final String LF_TRANSITION_PREFIX = "to_";

    public static final String LF_STATE_HANDLING_DIARIEFORD = "diarieford";

    public static final String LF_STATE_HANDLING_ARKIVERAD = "arkiverad";

    public static final String LF_STATE_HANDLING_GALLRAD = "gallrad";

    public static final String LF_STATE_HANDLING_AVSTALLD = "avstalld";

    public static final String LF_STATE_HANDLING_MAKULERAD = "makulerad";

    public static final String LF_STATE_INFORMATIONSFORVALTNING_UTKAST = "utkast";

    public static final String LF_STATE_INFORMATIONSFORVALTNING_AKTIV = "aktiv";

    public static final String LF_STATE_INFORMATIONSFORVALTNING_INAKTIVERAD = "inaktiverad";

    public static final String LF_STATE_UTKAST_UTKAST = "utkast";

    /********** PROPERTIES **********/

    public static final String PROP_VATTENSTAMPEL = "vattenstampel"; // vattenstampel

    // Properties Nuxeo default (check if replacement can be done with Nuxeo class)
    public static final String PROP_DC_TITLE = "dc:title";

    public static final String PROP_DC_CREATED = "dc:created";

    public static final String PROP_FILE_CONTENT = "file:content";

    public static final String PROP_FILES_FILES = "files:files";

    // Properties Ar
    public static final String PROP_AR_AR = "ar:ar";

    public static final String PROP_AR_KLASSIFICERINGSSTRUKTUR = "ar:klassificeringsstruktur";

    // Properties arbetsfloden schema (Additional schema)
    public static final String PROP_ARBETSFLODEN_ARBETSFLODEN = "arbetsfloden:arbetsfloden";

    public static final String PROP_ARBETSFLODEN_ARBETSFLODEN_ARBETSFLODESNAMN = "arbetsflodesnamn"; // Complex details

    public static final String PROP_ARBETSFLODEN_ARBETSFLODEN_INITIATIVTAGARE = "initiativtagare"; // Complex details

    public static final String PROP_ARBETSFLODEN_ARBETSFLODEN_STARTDATUM = "startdatum"; // Complex details

    public static final String PROP_ARBETSFLODEN_ARBETSFLODEN_SLUTDATUM = "slutdatum"; // Complex details

    public static final String PROP_ARBETSFLODEN_ARBETSFLODEN_UPPGIFTER = "uppgifter"; // Complex details

    public static final String PROP_ARBETSFLODEN_ARBETSFLODEN_UPPGIFTER_AKTORER = "aktorer"; // Complex details - Level
                                                                                             // 2

    public static final String PROP_ARBETSFLODEN_ARBETSFLODEN_UPPGIFTER_ATGARD = "atgard"; // Complex details - Level 2

    public static final String PROP_ARBETSFLODEN_ARBETSFLODEN_UPPGIFTER_ATGARDDATUM = "atgardDatum"; // Complex details
                                                                                                     // - Level 2

    public static final String PROP_ARBETSFLODEN_ARBETSFLODEN_UPPGIFTER_NAMN = "namn"; // Complex details - Level 2

    public static final String PROP_ARBETSFLODEN_ARBETSFLODEN_UPPGIFTER_UPPGIFTID = "uppgiftId"; // Complex details -
                                                                                                 // Level 2

    public static final String PROP_ARBETSFLODEN_ARBETSFLODEN_UPPGIFTER_DELEGERADAKTORER = "delegeradAktorer"; // Complex
                                                                                                               // details
                                                                                                               // -
                                                                                                               // Level
                                                                                                               // 2

    public static final String PROP_ARBETSFLODEN_ARBETSFLODEN_UPPGIFTER_KOMMENTAR = "kommentar"; // Complex details -
                                                                                                 // Level 2

    public static final String PROP_ARBETSFLODEN_ARBETSFLODEN_ARBETSFLODESID = "arbetsflodesid"; // Complex details

    public static final String PROP_ARBETSFLODEN_ARBETSFLODEN_STATUS = "status"; // Complex details

    public static final String PROP_ARBETSFLODEN_ARBETSFLODEN_BESKRIVNING = "beskrivning"; // Complex details

    public static final String PROP_ARBETSFLODEN_ARBETSFLODEN_MULTIPEL = "multipel"; // Complex details

    public static final String PROP_ARBETSFLODEN_ARBETSFLODEN_VARIABLER = "variabler"; // Complex details

    public static final String PROP_ARBETSFLODEN_ARBETSFLODEN_VARIABLER_NYCKEL = "nyckel"; // Complex details - Level 2

    // Properties Arende
    public static final String DEFAULT_ARENDE_NAME = "Arende";

    public static final String PROP_ARENDE_ALLMANKOMMENTAR = "arende:allmanKommentar";

    public static final String PROP_ARENDE_ANSVARIGBESLUTSFATTARE = "arende:ansvarigBeslutsfattare";

    public static final String PROP_ARENDE_ANSVARIGHANDLAGGARE = "arende:ansvarigHandlaggare";

    public static final String PROP_ARENDE_ANSVARIGORGANISATORISKENHETSCHEF = "arende:ansvarigOrganisationsenhetschef";

    public static final String PROP_ARENDE_ANSVARIGORGANISATORISKENHET = "arende:ansvarigOrganisatoriskEnhet";

    public static final String PROP_ARENDE_ANTECKNING = "arende:anteckning"; // Keep it ?

    public static final String PROP_ARENDE_ARENDEMENING = "arende:arendemening";

    public static final String PROP_ARENDE_ARENDENUMMER = "arende:arendenummer";

    public static final String PROP_ARENDE_ARENDESTATUS = "arende:arendestatus";

    public static final String PROP_ARENDE_ARENDETARKIVERATDATUM = "arende:arendetArkiveratDatum";

    public static final String PROP_ARENDE_ARENDETAVSLUTATDATUM = "arende:arendetAvslutatDatum";

    public static final String PROP_ARENDE_ARENDETGALLRATDATUM = "arende:arendetGallratDatum";

    public static final String PROP_ARENDE_ARENDETMAKULERATDATUM = "arende:arendetMakuleratDatum";

    public static final String PROP_ARENDE_ARENDETREGISTRERATDATUM = "arende:arendetRegistreratDatum";

    public static final String PROP_ARENDE_ARENDETYP = "arende:arendetyp";

    // public static final String PROP_ARENDE_ARKIVERATDATUM =
    // "arende:arkiveradDatum"; // TODO add to Studio / Useful ?
    public static final String PROP_ARENDE_AVSTALLTDATUM = "arende:avstalltDatum";

    public static final String PROP_ARENDE_BEHORIGHETSSTATUS = "arende:behorighetsstatus";

    public static final String PROP_ARENDE_BEREDNINGSBESLUT = "arende:beredningsbeslut";

    public static final String PROP_ARENDE_BEREDNINGSBESLUTDATUM = "arende:beredningsbeslutDatum";

    public static final String PROP_ARENDE_BESLUTEXPEDIERATDATUM = "arende:beslutExpedieratDatum";

    public static final String PROP_ARENDE_BESLUTATDATUM = "arende:beslutatDatum";

    public static final String PROP_ARENDE_BESLUTSTYP = "arende:beslutstyp";

    public static final String PROP_ARENDE_BEVARASGALLRAS = "arende:bevarasGallras";

    public static final String PROP_ARENDE_EXPEDIERATDATUM = "arende:expedieratDatum";

    public static final String PROP_ARENDE_EXTERNREFERENS = "arende:externReferens";

    public static final String PROP_ARENDE_EXTERN_REFERENS_REFERENS = "referens"; // Complex details

    public static final String PROP_ARENDE_EXTERN_REFERENS_REFERENSKOMMENTAR = "referenskommentar"; // Complex details

    public static final String PROP_ARENDE_GALLRATDATUM = "arende:gallratDatum"; // TODO add to Studio

    public static final String PROP_ARENDE_GALLRINGSFORESKRIFT = "arende:gallringsforeskrift";

    public static final String PROP_ARENDE_GRANSKARE = "arende:granskare";

    public static final String PROP_ARENDE_HANDLAGGNINGAVSLUTADDATUM = "arende:handlaggningAvslutadDatum";

    public static final String PROP_ARENDE_HANDLAGGNINGPABORJADDATUM = "arende:handlaggningPaborjadDatum";

    public static final String PROP_ARENDE_HANDLAGGNINGSSTATUS = "arende:handlaggningsstatus";

    public static final String PROP_ARENDE_INNEHALLERPERSONUPPGIFTERGDPR = "arende:innehallerPersonuppgifterGdpr";

    public static final String PROP_ARENDE_INTERNARENDEMENING = "arende:internArendemening";

    public static final String PROP_ARENDE_INTERNARENDEREFERENS = "arende:internArendereferens";

    public static final String PROP_ARENDE_INTERNARENDEREFERENS_ARENDE = "arende"; // Complex details

    public static final String PROP_ARENDE_INTERNARENDEREFERENS_REFERENSKOMMENTAR = "referenskommentar"; // Complex
                                                                                                         // details

    public static final String PROP_ARENDE_INTERNARENDEREFERENS_REFERENSTYP = "referenstyp"; // Complex details

    public static final String PROP_ARENDE_INTERNHANDLINGSREFERENS = "arende:internHandlingsreferens";

    public static final String PROP_ARENDE_INTERNHANDLINGSREFERENS_HANDLING = "handling"; // Complex details

    public static final String PROP_ARENDE_INTERNHANDLINGSREFERENS_REFERENSKOMMENTAR = "referenskommentar"; // Complex
                                                                                                            // details

    public static final String PROP_ARENDE_INTERNHANDLINGSREFERENS_REFERENSTYP = "referenstyp"; // Complex details

    public static final String PROP_ARENDE_JKKOMMENTAR = "arende:jkKommentar";

    public static final String PROP_ARENDE_KONTAKTER = "arende:kontakter";

    public static final String PROP_ARENDE_KONTAKTER_ADRESS = "adress"; // Complex details

    public static final String PROP_ARENDE_KONTAKTER_EPOST = "epost"; // Complex details

    public static final String PROP_ARENDE_KONTAKTER_NAMN = "namn"; // Complex details

    public static final String PROP_ARENDE_KONTAKTER_TELEFON = "telefon"; // Complex details

    public static final String PROP_ARENDE_LAGRUMSBESKRIVNING = "arende:lagrumsbeskrivning";

    public static final String PROP_ARENDE_MAKULERATDATUM = "arende:makuleratDatum"; // TODO add to Studio

    public static final String PROP_ARENDE_MEDHANDLAGGARE = "arende:medhandlaggare";

    public static final String PROP_ARENDE_MOTPART = "arende:motpart";

    public static final String PROP_ARENDE_MOTPART_ADRESS = "adress"; // Complex details

    public static final String PROP_ARENDE_MOTPART_EPOST = "epost"; // Complex details

    public static final String PROP_ARENDE_MOTPART_ORGANISATIONSNUMMER = "organisationsnummer"; // Complex details

    public static final String PROP_ARENDE_MOTPART_TELEFON = "telefon"; // Complex details

    public static final String PROP_ARENDE_MOTPART_POSTNUMMER = "postnummer"; // Complex details

    public static final String PROP_ARENDE_MOTPART_TYP = "typ"; // Complex details

    public static final String PROP_ARENDE_MOTPART_ = "motpart"; // Complex details

    public static final String PROP_ARENDE_RIKTNING = "arende:riktning";

    public static final String PROP_ARENDE_SAKERHETSSKYDDSKLASSIFICERING = "arende:sakerhetsskyddsklassificering";

    public static final String PROP_ARENDE_SEKRETESS = "arende:sekretess";

    public static final String PROP_ARENDE_STANGTDATUM = "arende:stangtDatum";

    public static final String PROP_ARENDE_UNDERFORDELNINGDATUM = "arende:underFordelningDatum";

    public static final String PROP_ARENDE_UNDERHANDLAGGNINGDATUM = "arende:underHandlaggningDatum";

    // Properties Arendefas
    // No properties

    // Properties Arendefaser
    public static final String DEFAULT_ARENDEFASER_NAME = "Arendefaser";
    // No properties

    // Properties Arkiv
    public static final String PROP_ARKIV_ARENDEUIDS = "arkiv:arendeUids";

    public static final String PROP_ARKIV_EXPORTVAG = "arkiv:exportvag";

    public static final String PROP_ARKIV_EXPORTPROFILID = "arkiv:exportprofilId";

    public static final String PROP_ARKIV_EXPORTZIP = "arkiv:exportZip";

    public static final String PROP_ARKIV_MYNDIGHET = "arkiv:myndighet";

    public static final String PROP_ARKIV_NXQLQUERY = "arkiv:nxqlQuery";

    public static final String PROP_ARKIV_STATUS = "arkiv:status";

    // Properties ArkivAr
    public static final String PROP_ARKIVAR_AR = "arkivar:ar";

    // Properties Arkivutrymme
    // No properties

    // Properties Beredningsbeslut
    // No properties

    // Properties Beredningsbeslutstyper
    public static final String DEFAULT_BEREDNINGSBESLUTSTYPER_NAME = "Beredningsbeslutstyper";
    // No properties

    // Properties Beslut
    // No properties

    // Properties Beslutstyper
    public static final String DEFAULT_BESLUTSTYPER_NAME = "Beslutstyper";
    // No properties

    // Properties Checklista
    public static final String PROP_CHECKLISTA_CHECKLISTEPUNKT = "checklista:checklistepunkt";

    public static final String PROP_CHECKLISTA_CHECKLISTEPUNKT_KLAR = "klar";

    public static final String PROP_CHECKLISTA_CHECKLISTEPUNKT_NAMN = "namn";

    public static final String PROP_CHECKLISTA_CHECKLISTEPUNKT_NOTERING = "notering";

    // Properties Checklistor
    public static final String DEFAULT_CHECKLISTOR_NAME = "Checklistor";
    // No properties

    // properties Diarium
    public static final String PROP_DIARIUM_HANDLINGLOPNUMMERLANGD = "diarium:handlingslopnummerlangd";

    public static final String PROP_DIARIUM_ARENDELOPNUMMERLANGD = "diarium:arendelopnummerlangd";

    public static final String PROP_DIARIUM_PREFIX = "diarium:prefix";

    public static final String PROP_DIARIUM_SUFFIX = "diarium:suffix";

    // Properties dmsmetadataanpassad schema (Additional schema)
    public static final String PROP_DMSMETADATAANPASSED_FALT = "dmsmetadataanpassad:falt";

    public static final String PROP_DMSMETADATAANPASSED_FALT_NYCKEL = "nyckel"; // Complex details

    public static final String PROP_DMSMETADATAANPASSED_FALT_STRANGVARDE = "strangvarde"; // Complex details

    public static final String PROP_DMSMETADATAANPASSED_FALT_STRANGFLERAVARDEN = "strangfleravarden"; // Complex details

    public static final String PROP_DMSMETADATAANPASSED_FALT_DATUMVARDE = "datumvarde"; // Complex details

    public static final String PROP_DMSMETADATAANPASSED_FALT_DATUMFLERAVARDEN = "datumfleravarden"; // Complex details

    public static final String PROP_DMSMETADATAANPASSED_FALT_BOOLEANVARDE = "booleanvarde"; // Complex details

    public static final String PROP_DMSMETADATAANPASSED_FALT_BOOLEANFLERAVARDEN = "booleanfleravarden"; // Complex
                                                                                                        // details

    public static final String PROP_DMSMETADATAANPASSED_FALT_TYP = "typ"; // Complex details

    // Properties dmsmetadatadefinition schema (Additional schema)
    public static final String PROP_DMSMETADATADEFINITION_FALTDEFINITION = "dmsmetadataanpassad:faltdefinition";

    public static final String PROP_DMSMETADATADEFINITION_FALTDEFINITION_NYCKEL = "nyckel"; // Complex details

    public static final String PROP_DMSMETADATADEFINITION_FALTDEFINITION_FLERVARDIG = "flervardig"; // Complex details

    public static final String PROP_DMSMETADATADEFINITION_FALTDEFINITION_AKTIV = "aktiv"; // Complex details

    public static final String PROP_DMSMETADATADEFINITION_FALTDEFINITION_TYP = "typ"; // Complex details

    public static final String PROP_DMSMETADATADEFINITION_FALTDEFINITION_ORDNING = "ordning"; // Complex details

    // Properties EPostmall
    public static final String PROP_EPOSTMALL_AMNE = "epostmall:amne";

    // Properties EPostmallar
    // No properties

    // Properties Export
    public static final String PROP_EXPORT_ARENDEUIDS = "export:arendeUids";

    public static final String PROP_EXPORT_EXPORTALTERNATIV = "export:exportalternativ";

    public static final String PROP_EXPORT_EXPORTALTERNATIV_EXPORTERAORIGINALINNEHALL = "exporteraOriginalinnehall"; // Complex
                                                                                                                     // details

    public static final String PROP_EXPORT_EXPORTALTERNATIV_EXPORTERAORIGINALFILNAMN = "exporteraOriginalfilnamn"; // Complex
                                                                                                                   // details

    public static final String PROP_EXPORT_EXPORTALTERNATIV_EXPORTERAPDFVERSIONENSINNEHALL = "exporteraPDFVersionensInnehall"; // Complex
                                                                                                                               // details

    public static final String PROP_EXPORT_EXPORTALTERNATIV_EXPORTERAINNEHALLMEDVATTENSTAMPEL = "exporteraInnehallMedVattenstampel"; // Complex
                                                                                                                                     // details

    public static final String PROP_EXPORT_EXPORTALTERNATIV_EXPORTERAKONFIDENTIELLTINNEHALL = "exporteraKonfidentielltInnehall"; // Complex
                                                                                                                                 // details

    public static final String PROP_EXPORT_EXPORTALTERNATIV_PLATTEXPORT = "plattExport"; // Complex details

    public static final String PROP_EXPORT_EXPORTVAG = "export:exportvag";

    public static final String PROP_EXPORT_EXPORTZIP = "export:exportZip";

    public static final String PROP_EXPORT_STATUS = "export:status";

    // Properties ExportArMapp
    public static final String PROP_EXPORTAR_AR = "exportar:ar";

    // Properties Exportutrymme
    // No properties

    // Properties Fil
    public static final String DEFAULT_FIL_NAME = "Fil";

    public static final String PROP_FIL_ANTECKNING = "fil:anteckning";

    public static final String PROP_FIL_MALLEGENSKAPER = "fil:mallegenskaper";

    public static final String PROP_FIL_MALLEGENSKAPER_VARDE = "varde"; // Complex details

    public static final String PROP_FIL_MALLEN_ID = "fil:mallen_id";

    public static final String PROP_FIL_TYP = "fil:typ";

    public static final String PROP_FIL_VATTENSTAMPEL = "fil:vattenstampel";

    // Properties Handlaggningsstatus
    // No properties

    // Properties Handlaggningsstatusar
    public static final String DEFAULT_HANDLAGGNINGSSTATUSAR_NAME = "Handlaggningsstatusar";
    // No properties

    // Properties Handling (document)
    // No properties

    // Properties Handling schema (Additional schema)
    public static final String DEFAULT_HANDLING_NAME = "Handling";

    public static final String PROP_HANDLING_ANSVARIGHANDLAGGARE = "handling:ansvarigHandlaggare";

    public static final String PROP_HANDLING_ANSVARIGORGANISATORISKENHET = "handling:ansvarigOrganisatoriskEnhet";

    public static final String PROP_HANDLING_ARENDEMENING = "handling:arendemening";

    public static final String PROP_HANDLING_ARENDENUMMER = "handling:arendenummer";

    public static final String PROP_HANDLING_ARKIVERADDATUM = "handling:arkiveradDatum";

    public static final String PROP_HANDLING_AVSANDARE = "handling:avsandare";

    public static final String PROP_HANDLING_AVSANDARE_ADRESS = "adress"; // Complex details

    public static final String PROP_HANDLING_AVSANDARE_EPOST = "epost"; // Complex details

    public static final String PROP_HANDLING_AVSANDARE_NAMN = "namn"; // Complex details

    public static final String PROP_HANDLING_AVSANDARE_TELEFON = "telefon"; // Complex details

    public static final String PROP_HANDLING_AVSTALLDATUM = "handling:avstalldDatum";

    public static final String PROP_HANDLING_BESLUT = "handling:beslut";

    public static final String PROP_HANDLING_BESLUTATDATUM = "handling:beslutatDatum";

    public static final String PROP_HANDLING_BESLUTSFATTARE = "handling:beslutsfattare";

    public static final String PROP_HANDLING_BEVARANDE = "handling:bevarande";

    public static final String PROP_HANDLING_BEVARASGALLRAS = "handling:bevarasGallras";

    public static final String PROP_HANDLING_BILAGOR = "handling:bilagor";

    public static final String PROP_HANDLING_BILAGOR_BILAGAORIGINAL = "bilagaOriginal"; // Complex details

    public static final String PROP_HANDLING_BILAGOR_BILAGAVARIANTER = "bilagaVarianter"; // Complex details

    public static final String PROP_HANDLING_BILAGOR_BILAGAVARIANTER_TYP = "typ"; // Complex details - Level 2

    public static final String PROP_HANDLING_BILAGOR_BILAGAVARIANTER_VARIANT = "variant"; // Complex details - Level 2

    public static final String PROP_HANDLING_DIGITALTORIGINAL = "handling:digitaltOriginal";

    public static final String PROP_HANDLING_EXPEDIERADDATUM = "handling:expedieradDatum";

    public static final String PROP_HANDLING_EXTERNKOPIAMOTTAGARE = "handling:externKopiaMottagare";

    public static final String PROP_HANDLING_EXTERNREFERENS = "handling:externReferens";

    public static final String PROP_HANDLING_EXTERNREFERENS_REFERENS = "referens"; // Complex details

    public static final String PROP_HANDLING_EXTERNREFERENS_REFERENSKOMMENTAR = "referenskommentar"; // Complex details

    public static final String PROP_HANDLING_FORVARINGSMEDIA = "handling:forvaringsmedia";

    public static final String PROP_HANDLING_FYSISKFORVARINGSPLATS = "handling:fysiskForvaringsplats";

    public static final String PROP_HANDLING_GALLRADDATUM = "handling:gallradDatum";

    public static final String PROP_HANDLING_GODKANNANDEDATUM = "handling:godkannandeDatum";

    public static final String PROP_HANDLING_GRANSKARE = "handling:granskare";

    public static final String PROP_HANDLING_GRANSKNINGSDATUM = "handling:granskningsdatum";

    public static final String PROP_HANDLING_GRANSKNINGSKOMMENTAR = "handling:granskningskommentar";

    public static final String PROP_HANDLING_HANDLINGSNAMN = "handling:handlingsnamn";

    public static final String PROP_HANDLING_HANDLINGSNUMMER = "handling:handlingsnummer";

    public static final String PROP_HANDLING_HANDLINGSRIKTNING = "handling:handlingsriktning";

    public static final String PROP_HANDLING_HANDLINGSSTATUS = "handling:handlingsstatus";

    public static final String PROP_HANDLING_HANDLINGSTYP = "handling:handlingstyp";

    public static final String PROP_HANDLING_HUVUDFIL = "handling:huvudfil";

    public static final String PROP_HANDLING_HUVUDFIL_HUVUDFILORIGINAL = "huvudfilOriginal"; // Complex details

    public static final String PROP_HANDLING_HUVUDFIL_HUVUDFILVARIANTER = "huvudfilVarianter"; // Complex details

    public static final String PROP_HANDLING_HUVUDFIL_HUVUDFILVARIANTER_TYP = "typ"; // Complex details - Level 2

    public static final String PROP_HANDLING_HUVUDFIL_HUVUDFILVARIANTER_VARIANT = "variant"; // Complex details - Level
                                                                                             // 2

    public static final String PROP_HANDLING_INKANALVIA = "handling:inkanalVia";

    public static final String PROP_HANDLING_INKOMMENDATUM = "handling:inkommenDatum";

    public static final String PROP_HANDLING_INNEHALLERPERSONUPPGIFTERGDPR = "handling:innehallerPersonuppgifterGdpr";

    public static final String PROP_HANDLING_INTERNARENDEREFERENS = "handling:internArendereferens";

    public static final String PROP_HANDLING_INTERNARENDEREFERENS_ARENDE = "arende"; // Complex details

    public static final String PROP_HANDLING_INTERNARENDEREFERENS_REFERENSTYP = "referenstyp"; // Complex details

    public static final String PROP_HANDLING_INTERNARENDEREFERENS_REFERENSKOMMENTAR = "referenskommentar"; // Complex
                                                                                                           // details

    public static final String PROP_HANDLING_INTERNHANDLINGSREFERENS = "handling:internHandlingsreferens";

    public static final String PROP_HANDLING_INTERNHANDLINGSREFERENS_HANDLING = "handling"; // Complex details

    public static final String PROP_HANDLING_INTERNHANDLINGSREFERENS_REFERENSTYP = "referenstyp"; // Complex details

    public static final String PROP_HANDLING_INTERNHANDLINGSREFERENS_REFERENSKOMMENTAR = "referenskommentar"; // Complex
                                                                                                              // details

    public static final String PROP_HANDLING_INTERNKOPIAMOTTAGARE = "handling:internKopiaMottagare";

    public static final String PROP_HANDLING_KOMMENTARER = "handling:kommentarer";

    public static final String PROP_HANDLING_LAGRUMSBESKRIVNING = "handling:lagrumsbeskrivning";

    public static final String PROP_HANDLING_LOPNUMMER = "handling:lopnummer";

    public static final String PROP_HANDLING_MAKULERADDATUM = "handling:makuleradDatum";

    public static final String PROP_HANDLING_MAKULERINGSKOMMENTAR = "handling:makuleringskommentar";

    public static final String PROP_HANDLING_MEDHANDLAGGARE = "handling:medhandlaggare";

    public static final String PROP_HANDLING_MOTTAGARE = "handling:mottagare";

    public static final String PROP_HANDLING_MOTTAGARE_ADRESS = "adress"; // Complex details

    public static final String PROP_HANDLING_MOTTAGARE_EPOST = "epost"; // Complex details

    public static final String PROP_HANDLING_MOTTAGARE_NAMN = "namn"; // Complex details

    public static final String PROP_HANDLING_MOTTAGARE_TELEFON = "telefon"; // Complex details

    public static final String PROP_HANDLING_SAKERHETSSKYDDSKLASSIFICERING = "handling:sakerhetsskyddsklassificering";

    public static final String PROP_HANDLING_SEKRETESS = "handling:sekretess";

    public static final String PROP_HANDLING_SIGNERAD = "handling:signerad";

    public static final String PROP_HANDLING_UPPRATTADDATUM = "handling:upprattadDatum";

    public static final String PROP_HANDLING_UTGAENDEDATUM = "handling:utgaendeDatum";

    public static final String PROP_HANDLING_UTKANALVIA = "handling:utkanalVia";

    // Properties Handlingstyp
    public static final String PROP_HANDLINGSTYP_ARKIVERINGSREGEL = "handlingstyp:arkiveringsregel";

    public static final String PROP_HANDLINGSTYP_ARKIVIERINGSTID = "handlingstyp:arkivieringstid";

    public static final String PROP_HANDLINGSTYP_AUTOMATISKGALLRING = "handlingstyp:automatiskGallring";

    public static final String PROP_HANDLINGSTYP_BEVARANDEKOMMENTAR = "handlingstyp:bevarandekommentar";

    public static final String PROP_HANDLINGSTYP_DIARIEFORING = "handlingstyp:diarieforing";

    public static final String PROP_HANDLINGSTYP_GALLRINGSBESLUT = "handlingstyp:gallringsbeslut";

    public static final String PROP_HANDLINGSTYP_GALLRINGSKOMMENTAR = "handlingstyp:gallringskommentar";

    public static final String PROP_HANDLINGSTYP_GALLRINGSTID = "handlingstyp:gallringstid";

    public static final String PROP_HANDLINGSTYP_HANDLINGSNAMN = "handlingstyp:handlingsnamn";

    public static final String PROP_HANDLINGSTYP_HANDLINGSTYP = "handlingstyp:handlingstyp";

    public static final String PROP_HANDLINGSTYP_KOMMENTAR = "handlingstyp:kommentar";

    public static final String PROP_HANDLINGSTYP_SAKERHETSSKYDDSKLASSIFICERING = "handlingstyp:sakerhetsskyddsklassificering";

    public static final String PROP_HANDLINGSTYP_SEKRETESS = "handlingstyp:sekretess";

    // Properties Handlingstyper
    public static final String DEFAULT_HANDLINGSTYPER_NAME = "Handlingstyper";
    // No properties

    // Properties Import schema (Additional schema)
    public static final String PROP_IMPORT_ARDATAEXTRAHERAD = "import:arDataExtraherad";

    public static final String PROP_IMPORT_DATUMNARDATAEXTRAHERADES = "import:datumNarDataExtraherades";

    public static final String PROP_IMPORT_EXTRAHERADEDATA = "import:extraheradeData";

    public static final String PROP_IMPORT_EXTRAHERADEDATA_ARENDENUMMER = "arendenummer"; // Complex details

    public static final String PROP_IMPORT_EXTRAHERADEDATA_ARENDENUMMER_PLATS = "plats"; // Complex details - Level 2

    public static final String PROP_IMPORT_EXTRAHERADEDATA_ARENDENUMMER_VARDE = "varde"; // Complex details - Level 2

    public static final String PROP_IMPORT_HARRELATERADEDOKUMENT = "import:harRelateradeDokument";

    public static final String PROP_IMPORT_REFERENSER = "import:referenser";

    public static final String PROP_IMPORT_REFERENSER_ARENDE = "arende"; // Complex details

    public static final String PROP_IMPORT_REFERENSER_FILER = "filer"; // Complex details

    public static final String PROP_IMPORT_REFERENSER_FILER_BILAGA = "bilaga"; // Complex details - Level 2

    public static final String PROP_IMPORT_REFERENSER_FILER_FIL = "fil"; // Complex details - Level 2

    public static final String PROP_IMPORT_REFERENSER_HANDLING = "handling"; // Complex details

    // Properties Importfil
    // No properties

    // Properties Importmapp
    public static final String PROP_IMPORTORSMAPP_AKTIV = "importmapp:aktiv";

    public static final String PROP_IMPORTORSMAPP_FELKATALOGENSSOKVAG = "importmapp:felkatalogensSokvag";

    public static final String PROP_IMPORTORSMAPP_KALLVAG = "importmapp:kallvag";

    public static final String PROP_IMPORTORSMAPP_SOKVAG = "importmapp:sokvag";

    // Properties Informationsforvaltning
    public static final String DEFAULT_INFORMATIONFORVALTNING_NAME = "Informationsförvaltning";

    // No properties

    // Properties Klass
    public static final String PROP_KLASS_ANSVARIGORGANISATORISKENHET = "klass:ansvarigOrganisationsenhet";

    public static final String PROP_KLASS_ARENDEMENING = "klass:arendemening";

    public static final String PROP_KLASS_BEREDNINGSBESLUTSTYPER = "klass:beredningsbeslutstyper";

    public static final String PROP_KLASS_BESLUTSTYPER = "klass:beslutstyper";

    public static final String PROP_KLASS_BEVARASGALLRAS = "klass:bevarasGallras";

    public static final String PROP_KLASS_CHECKLISTA = "klass:checklista";

    public static final String PROP_KLASS_FORDELNINGSPRINCIP = "klass:fordelningsprincip";

    public static final String PROP_KLASS_GALLRINGSFORESKRIFT = "klass:gallringsforeskrift";

    public static final String PROP_KLASS_HANDLINGSTYPER = "klass:handlingstyper";

    public static final String PROP_KLASS_KLASSTYP = "klass:klasstyp";

    public static final String PROP_KLASS_KOD = "klass:kod";

    public static final String PROP_KLASS_LAGRUM = "klass:lagrum";

    public static final String PROP_KLASS_NAMN = "klass:namn";

    public static final String PROP_KLASS_PAJKLISTAN = "klass:paJkListan";

    public static final String PROP_KLASS_REGISTRERBAR = "klass:registrerbar";

    public static final String PROP_KLASS_RIKTNING = "klass:riktning";

    public static final String PROP_KLASS_SAKERHETSSKYDDSKLASSIFICERING = "klass:sakerhetsskyddsklassificering";

    public static final String PROP_KLASS_SEKRETESS = "klass:sekretess";

    // Properties Klassificeringsstruktur
    public static final String DEFAULT_KLASSIFICERINGSSTRUKTUR_NAME = "klassificeringsstruktur";

    public static final String PROP_KLASSIFICERINGSSTRUKTUR_AGARE = "klassificeringsstruktur:agare";

    public static final String PROP_KLASSIFICERINGSSTRUKTUR_GILTIGFRAN = "klassificeringsstruktur:giltigFran";

    public static final String PROP_KLASSIFICERINGSSTRUKTUR_GILTIGTILL = "klassificeringsstruktur:giltigTill";

    public static final String PROP_KLASSIFICERINGSSTRUKTUR_SYFTE = "klassificeringsstruktur:syfte";

    public static final String PROP_KLASSIFICERINGSSTRUKTUR_VERSION = "klassificeringsstruktur:version";

    // Properties Klassificeringsstrukturer
    public static final String DEFAULT_KLASSIFICERINGSSTRUKTURER_NAME = "Klassificeringsstrukturer";
    // No properties

    // Properties Klasstyp
    // No properties

    // Properties Klasstyper
    public static final String DEFAULT_KLASSTYPER_NAME = "Klasstyper";
    // No properties

    // Properties Lagrum
    // No properties

    // Properties Lagrumsbeskrivningar
    public static final String DEFAULT_LAGRUMSBESKRIVNINGAR_NAME = "Lagrumsbeskrivningar";

    // No properties

    // Properties MailMessage // Nuxeo standard
    // Already in Nuxeo code ?

    // Properties Mallar
    // No properties

    // Properties Myndighet
    public static final String PROP_MYNDIGHET_ORGANISATIONSNUMMER = "myndighet:organisationsnummer";

    // Properties Organisation
    public static final String DEFAULT_ORGANISATION_NAME = "Organisation";
    // No properties

    // Properties OrganisationsDel
    public static final String PROP_ORGANISATIONSDEL_ANSVARIG = "organisationsdel:ansvarig";

    public static final String PROP_ORGANISATIONSDEL_ANVANDARE = "organisationsdel:anvandare";

    public static final String PROP_ORGANISATIONSDEL_KOD = "organisationsdel:kod";

    public static final String PROP_ORGANISATIONSDEL_KORTNAMN = "organisationsdel:kortnamn";

    public static final String PROP_ORGANISATIONSDEL_NAMN = "organisationsdel:namn";

    // Properties Originalfil (REMOVED)

    // Properties Utkast
    public static final String PROP_UTKAST_ANTECKNINGSMALL = "utkast:anteckningsmall";

    // Properties Utkastmall
    public static final String PROP_UTKASTMALL_EGENSKAPER = "utkastmall:egenskaper";

    public static final String PROP_UTKASTMALL_EGENSKAPER_NYCKEL = "nyckel"; // Complex details

    public static final String PROP_UTKASTMALL_EGENSKAPER_VARDE = "varde"; // Complex details

    // Properties Utkastmallar
    // No properties

    // Properties Variant
    public static final String DEFAULT_VARIANT_NAME = "Variant";

    public static final String PROP_VARIANT_VARIANTTYP = "variant:variantTyp";

    public static final String PROP_VARIANT_VATTENSTAMPEL = "variant:vattenstampel";

    // Properties vardeforrad / cv
    public static final String PROP_CV_GILTIGFRAN = "cv:giltigFran";

    public static final String PROP_CV_GILTIGTILL = "cv:giltigTill";

    public static final String PROP_CV_KOD = "cv:kod";

    public static final String PROP_CV_KODNAMN = "cv:kodnamn";

    public static final String PROP_CV_KORTNAMN = "cv:kortnamn";

    public static final String PROP_CV_NAMN = "cv:namn";

    public static final String PROP_CV_SORTERING = "cv:sortering";

}
