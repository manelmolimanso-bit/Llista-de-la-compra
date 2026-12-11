# Llista de la compra

Aplicació Android per fer la compra amb llistes compartides. Inicia sessió amb Google, crea una llista i comparteix-la amb una altra persona pel seu correu electrònic. Els canvis se sincronitzen amb Firebase.

## Funcions

- Crea llistes i comparteix-les amb altres persones.
- Afegeix productes a mà, organitza'ls per categories i marca els que ja has comprat.
- Cerca aliments per nom o marca i afegeix-los a la llista amb un toc.
- Amaga els productes comprats per centrar-te en els pendents.

## Cerca de productes

Obre una llista, toca **Cerca productes** i escriu un nom o una marca. Toca un resultat per afegir-lo a la llista. Les dades del catàleg provenen d'[Open Food Facts](https://es.openfoodfacts.org/).

<img src="docs/cerca-productes.png" alt="Resultats de la cerca de productes a la llista de la compra" width="320">

## Amaga els comprats

Toca **Amaga els comprats** per veure els productes pendents. Toca **Mostra els comprats** per tornar a veure els productes marcats.

<img src="docs/amaga-els-comprats.png" alt="Llista de compra amb els productes comprats amagats" width="320">

## Executa l'aplicació

1. Clona el repositori i obre la carpeta amb Android Studio.
2. Sincronitza Gradle. El projecte es compila amb l'SDK d'Android 37 i fa servir el JDK 25 per a Gradle.
3. Executa l'aplicació en un emulador o dispositiu amb Android 7.0 (API 24) o posterior.

Si fas servir el teu propi projecte de Firebase, registra-hi l'aplicació Android i l'empremta SHA-1 de la clau amb què la signes. Activa l'accés amb Google a Firebase Authentication, configura Cloud Firestore i posa el fitxer `google-services.json` del teu projecte dins de `app/`.

El projecte està escrit en Kotlin amb Jetpack Compose. El cercador consulta [Open Food Facts](https://es.openfoodfacts.org/) i les llistes es desen a Cloud Firestore.
