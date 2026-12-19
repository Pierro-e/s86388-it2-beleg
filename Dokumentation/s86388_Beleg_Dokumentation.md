# Belegdokumentation – Videostreaming RTP/RTSP

## Mein Vorgehen

Am Anfang habe ich im vorgegebenen Code den Weg eines Bildes vom Server bis zum Client verfolgt. Dafür habe ich damit verbracht den Code zu verstehen und für die Erklärungen des Codes auch viel mit KI gearbeitet. Dann habe ich die RTSP-Steuerung, die Streambeschreibung per SDP und den RTP-Header ergänzt. Sobald die Demo lief, habe ich die Paketverlustrate schrittweise erhöht. Ohne Fehlerkorrektur fielen mir schon bei 1 % Verlust erste Bildstörungen auf. mit Fec und restartmarkern war es bereits bis zu 5-10% noch anschaubar und mit der später implementierten Fehlerkaschierung konnte man fast bis 30% Fehler noch ausgleichen was ziemlich cool war.
Bei Aufgaben habe ich mir immer erstmal die Aufgabenstellung durchgelesen und wenn noch fragen offen waren dabzu die KI befragt, damit ich mir immer sicher sein konnte, dass ich die Aufgabe auch verstanden habe bzw. bei stellen wo man Funktionen implementieren sollte, habe ich mir die Projektbeschreibung, die Dokumentation von RTP angeschaut und im Internet recherchiert.

## Was mir besonders schwer fiel

Beim [RTP-Header](../src/rtp/RtpPacket.java) in **Aufgabe 3** hatte ich Probleme mit den Bitverschiebungen. Bitverschiebung an sich als Konzept hatte ich verstanden, aber die Darstellungen des RTP-Headers fand ich super verwirrend aufgeschrieben und es hat dementsprechend dann sehr lange gedauert, es zu verstehen. Erst als ich das Diagramm Byte für Byte durchgegangen bin, habe ich verstanden, warum das Markerbit ganz links im zweiten Byte steht. Die anderen sieben Bits belegt der Payload Type.

Bei der Fehlerkorrektur (FEC) in **Aufgabe 5** war es für mich besonders schwierig, über die Sequenznummer eines fehlenden Medienpakets das passende FEC-Paket im Puffer zu finden weil ich nicht gewusst hatte, dass es einen FEC-Stack gibt, in dem man den ganz schnell rausbekommt. Im [FecHandler](../src/rtp/FecHandler.java) prüft man dann zuerst, ob es da ist und genau ein Medienpaket der Gruppe fehlt. Dann rechnet man die übrigen Pakete per XOR aus einer Kopie der FEC-Daten heraus. So bleibt das Original unverändert, weil bei addRtp() das xor direkt auf die Daten angewendet wird.

## Aufgabe 6

In **Aufgabe 6** fiel mir die Berechnung der Bilddefektwahrscheinlichkeit schwer. Bei `k = 2` teilen sich zwei Medienpakete ein FEC-Paket. Für ein Bild aus 20 Paketen müssen also alle zehn Paare nach der Korrektur vollständig sein. Bei 10 % Kanalverlust hat die Rechnung 24,7 % defekte Bilder ergeben, die Simulation 24,8 %. Damit war **fast jedes vierte Bild** betroffen, obwohl nach der Korrektur nur noch **1,9 % der Medienpakete** fehlten.
Für die Plots habe ich mir mit KI-helfen lassen, da manche Dinge so hinzubekommen, wie ich das wollte, ziemlich schwierig waren. Bei Aufgabe 4 ist

## Was die Restart-Marker bewirken

Für den Vergleich von Bild 82 habe ich am Server 10 % Paketverlust eingestellt und im Client FEC ausgeschaltet.

| Ohne Restart-Marker | Mit Restart-Markern |
| --- | --- |
| ![Die Störung reicht bis zum unteren Bildrand.](../Aufgabe7/ohne-rst-v/Bildschirmfoto-ohne-rst.png) | ![Zwei graue Streifen unterbrechen das Bild des Roboters.](../Aufgabe7/mit-rst-v/Bildschirmfoto-mit-rst.png) |

Ohne Marker reichte die Störung bis zum unteren Bildrand. Mit Markern fehlten nur die MCU-Zeilen 9 und 11. Um die intakte Zeile dazwischen zu erhalten, übernehme ich bei der [Fehlerkaschierung](../src/JpegDisplay.java) nur die fehlenden Streifen aus dem Vorgängerbild.

## Aufgabe 7

Ich habe mit `jpegtran -restart 1` ein Intervall von 40 MCUs eingestellt. In den beiden Arbeitskopien habe ich jeweils die Bytes `03 B9 38 03 F1 A0 2C 3C` durch `00 00 00 00 F1 A0 2C 3C` ersetzt. Ohne Marker reichte die Störung bis zum unteren Buldrand. Mit Markern war ab beginn der nächsten Zeile wieder ein intaktes Bild zu sehen.

Bei 10 % Paketverlust waren FEC und ECO ausgeschaltet. In `htw.mjpeg` fiel mir beim Bild ohne rst auf, dass der Rest des Bildes merkwürdige Farben beinhaltet und am ende grau wird bis zum ende des Bildes. In `htw-r1.mjpeg` sah ich bei Bild mit restart-merkern dagegen nur jeweils einzelne betroffene MCU-Zeilen. Für die Fehlerkaschierung in Aufgabe 8 ist das hilfreich, weil der Client dadurch intakte Teile des Bildes behalten kann un gezielt nur die fehlenden Streifen aus dem Bild ergänzen muss.



## Ideen für zukünftige Belege
Ich fände noch eine weitere Aufgabe wie die Aufgabe 7 sehr cool. Sie zeigt ein einfaches Konzept auf und trägt in großem Maße zum Verständnis des Bildformats bei, wodurch man sich den Beleg insgesamt viel besser vorstellen kann auf eine Art und Weise, wo man nicht das Gefühl hat, dass man komplett auf dem Schlauch steht, obwohl man die Aufgabe gelöst hat. 

## KI-Nutzung

Ich habe Codex für Erklärungen, Codebeispiele und Tests genutzt. Die FEC-Simulation, die Auswertung mit Gnuplot sind mit Unterstützung von Codex entstanden. Ich habe KI Hauptsächlich genutzt um mir Code erklären zu lassen und um mir beim Erstellen der GnuPlots zu helfen.


## Was im Beleg fehlt

**Aufgabe 9** habe ich bei meinem Beleg nicht mehr gemacht, weil ich es in der Zeit im Praktikum nicht mehr ganz geschafft hatte.