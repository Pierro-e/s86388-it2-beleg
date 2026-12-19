package rtp;

import java.util.HashMap;
import java.util.List;

public class FecHandler extends FecHandlerDemo{

    public FecHandler(int size) {
        super(size);
    }

    public FecHandler(boolean useFec) {
        super(useFec);
    }


    // nr = Nummer des fehlendes Medienpaketes
    // ist das Paket korrigierbar?
    @Override
    boolean checkCorrection(int nr, HashMap <Integer,RtpPacket> mediaPackets) {
        List<Integer> group = fecList.get(nr);  // FecList.get(nr) gibt Sequenznummern der Medienpakete (ohne Fec paket)zurück (auch die von nr),
                                                // für die der fec-wert theoretisch gelten würde wenn alle da sind
        Integer fecSequence = fecNr.get(nr);    // fecNr.get(nr) ist die SeqNr des Fec-Pakets damit kann man in
                                                // FecStack schauen (=NULL, if keine SeqNr)


        if (group == null || fecSequence == null || fecStack.get(fecSequence) == null) {
            return false;
        }
        // group.contains(nr) stellt sicher, dass das FEC-Paket die gesuchte Nummer abdeckt.
        // muss mediaPaket überhaupt repariert werden, wenn nicht, dann existiert mediaPackets.get(nr)
        if (!group.contains(nr) || mediaPackets.get(nr) != null) {
            return false;
        }

        // Die Schleife überspringt nr(das zu reparierende M-Paket) und verlangt für jede andere Nummer ein vorhandenes Medienpaket
        for (int sequence : group) {
            if (sequence != nr && mediaPackets.get(sequence) == null) {
                return false;
            }
        }
        // sonst return true, das Paket kann repariert werden.
        return true;
    }

    @Override
    RtpPacket correctRtp(int nr, HashMap<Integer,RtpPacket> mediaPackets) {
        if (!checkCorrection(nr, mediaPackets)) {
            return null;
        }

        // group = alle Medienpakete die das Fec-Paket abdeckt
        List<Integer> group = fecList.get(nr);

        FecPacket original = fecStack.get(fecNr.get(nr));   // vom Server empfangene FEC-Paket, das im fecStack gespeichert ist.

        // Neu erzeugtes FEC-Paket, das für berechnungen (^xor) verwendet wird
        FecPacket recovery = new FecPacket(
                            original.getpayloadtype(),
                            original.getsequencenumber(),
                            original.gettimestamp(),
                            group.size(),
                            original.snBase);
        // Konstruktor von FecPacket übernimmt allerdings noch nicht alle Informationen, die für die Rekonstruktion benötigt werden

        // folgende Intialisierungen in FecPaket.Java werden daher noch ergänzt
        // XOR-verknüpfte Nutzdaten aller geschützten Medienpakete kopieren.
        // clone() verhindert, dass bei der späteren XOR-Berechnung
        // die Nutzdaten des ursprünglichen FEC-Pakets verändert werden.
        recovery.payload = original.payload.clone();

        // XOR-Verknüpfung der Nutzdatenlängen übernehmen
        recovery.lengthRecovery = original.lengthRecovery;

        // XOR-Verknüpfung der Payload Types übernehmen
        recovery.ptRecovery = original.ptRecovery;

        // XOR-Verknüpfung der Zeitstempel übernehmen
        recovery.tsRecovery = original.tsRecovery;

        recovery.M = (original.fecHeader[1]) >>> 7;

        // Die vier Zeilen bereiten die Wiederherstellung vor. Sie kopieren die
        // vom Server berechneten XOR-Werte in ein Arbeitsobjekt.
        // Die eigentliche Rekonstruktion erfolgt anschließend durch das Herausrechnen
        // der vorhandenen Medienpakete mittels addRtp().

        for (int sequence : group) {
            if (sequence != nr) {
                recovery.addRtp(mediaPackets.get(sequence));
            }
        }
        return recovery.getLostRtp(nr);
    }
}
