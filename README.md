# ☁ Casello delle Nuvolette

App Java Swing con nuvolette animate che orbitano nel cielo notturno.

## Requisiti
- Java 11 o superiore (JRE)

## Avvio
```bash
java -jar casello.jar
```
Oppure su Windows con doppio clic su `casello.jar` (se Java è associato ai .jar).

## Funzionalità
- 🌌 **Cielo notturno animato** con stelle scintillanti e luna
- ☁ **Nuvolette orbitanti** — ogni nuvoletta ruota in ellisse con velocità e direzione casuali
- ✦ **Aggiungi nuvolette** dal pulsante in basso — si apre un dialog per:
  - Selezionare un'immagine (viene **copiata** nella cartella `casello_images/`)
  - Inserire una descrizione
- 👁 **Hover tooltip** con il nome della nuvoletta
- 🖱 **Clic sulla nuvoletta** per vedere immagine e descrizione in dettaglio

## Struttura file
```
casello.jar           ← eseguibile principale
casello_images/       ← immagini copiate automaticamente (creata al primo avvio)
src/casello/          ← sorgenti Java
  Casello.java
  MainFrame.java
  CloudPanel.java
  CloudData.java
  AddCloudDialog.java
  CloudDetailDialog.java
```
