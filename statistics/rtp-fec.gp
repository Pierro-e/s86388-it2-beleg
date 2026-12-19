# Aufgabe 6 – im Projektordner mit gnuplot statistics/rtp-fec.gp starten
reset
# Aus dem Aufrufpfad (ARG0) den Dateinamen entfernen.
ordner = ARG0[1:strlen(ARG0)-strlen("rtp-fec.gp")]
daten = ordner . "aufgabe-6-fec.dat"
array k[4] = [2, 6, 12, 48]     # Reihenfolge der vier Datenblöcke

set encoding utf8
set terminal svg size 1080,480 font "Arial,15" background rgb "white"
set grid lc rgb "#dde3ea" dt 1
set border 3 lc rgb "#556676"
set tics nomirror out
set colorsequence podo
set key top left samplen 1.5
set xlabel "Paketverlust im Kanal (%)"

# 6.2 und 6.3 – Paketverlust links bis 20 %, rechts bis 100 %
set ylabel "Fehlende Medienpakete (%)"
set xrange [0:20]
set yrange [0:20]
set ytics 2
set output ordner . "aufgabe-6-paketverlust.svg"
set multiplot layout 1,2 title "Paketverlust nach FEC          Linien = Theorie, Kreise = Simulation" font "Arial Bold,19"

# m zählt die Medienpakete pro Bild. Bei m = 1 entspricht der Bilddefekt dem Paketverlust.
m = 1; messung = 8; theorie = 9
prozent(n) = 100 * column(n)
ohneFEC(x) = 100 * (1 - (1 - x/100.0)**m)

# index beginnt bei 0. Die gleiche Farbe verbindet Theorie und Messung für jedes k.
plot for [i=1:4] daten index (i-1) using (prozent(1)):(prozent(theorie)) \
         with lines linetype i linewidth 2.4 title "k=".k[i], \
     for [i=1:4] daten index (i-1) using (prozent(1)):(prozent(messung)) \
         with points linetype i pointtype 6 pointsize 0.6 notitle, \
     ohneFEC(x) with lines dashtype 2 linewidth 1.6 lc rgb "#606773" title "ohne FEC"

unset key
set xrange [0:100]
set yrange [0:100]
set ytics autofreq
replot
unset multiplot

# 6.4 – replot zeichnet denselben Vergleich mit den neu gewählten Spalten.
set terminal svg size 1200,820 font "Arial,15" background rgb "white"
set output ordner . "aufgabe-6-bilddefekt.svg"
set multiplot layout 2,3 title "Defekte Bilder          Linien = Theorie, Kreise = Simulation" font "Arial Bold,19"
set ylabel "Defekte Bilder (%)"
set key top left
set yrange [0:*]
do for [grenze in "20 100"] {
    set xrange [0:grenze]

    m = 1; messung = 8; theorie = 9
    set title "1 RTP-Paket pro Bild"
    replot
    unset key

    m = 5; messung = 11; theorie = 12
    set title "5 RTP-Pakete pro Bild"
    replot

    m = 20; messung = 13; theorie = 14
    set title "20 RTP-Pakete pro Bild"
    replot
}
unset multiplot
unset output
