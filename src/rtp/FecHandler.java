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
        List<Integer> group = fecList.get(nr);  // FecList.get(nr) gibt Sequenznummern der einzelnen
                                                // Medienpakete zurück, für die der fec-wert theoretisch gelten würde wenn alle da sind
        Integer fecSequence = fecNr.get(nr);    // fecNr.get(nr) ist die SeqNr des Fec-Pakets damit kann man in
                                                // FecSack schauen (=NULL, if keine SeqNr)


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
    RtpPacket correctRtp(int nr, HashMap<Integer, RtpPacket> mediaPackets) {
        // TODO Aufgabe 5
        return null;
    }
}
