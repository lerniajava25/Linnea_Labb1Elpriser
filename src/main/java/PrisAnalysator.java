package org.example;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class PrisAnalysator {

    public static void visaMinMaxMedel(List<PrisData> priser) {
        double min = Double.MAX_VALUE, max = Double.MIN_VALUE, summa = 0;
        String minT = "00", maxT = "00";

        for (PrisData p : priser) {
            double oren = p.getOrenPerKWh();
            summa += oren;
            if (oren < min) { min = oren; minT = p.getTimme(); }
            if (oren > max) { max = oren; maxT = p.getTimme(); }
        }

        System.out.printf("\nLowest Price:  Hour %s:00 = %.2f öre/kWh\n", minT, min);
        System.out.printf("Highest Price: Hour %s:00 = %.2f öre/kWh\n", maxT, max);
        System.out.printf("Average Price: %.2f öre/kWh\n", (summa / priser.size()));
    }

    public static void sorteraOchVisa(List<PrisData> priser) {
        List<PrisData> sorterad = new ArrayList<>(priser);
        sorterad.sort(Comparator.comparingDouble(PrisData::getOrenPerKWh));

        System.out.println("\nHours Sorted Lowest to Highest Cost:");
        for (PrisData p : sorterad) {
            System.out.printf("Hour %s:00 - %.2f öre/kWh\n", p.getTimme(), p.getOrenPerKWh());
        }
    }

    public static void hittaBastaLaddningstid(List<PrisData> priser) {
        int bastaStart = 0;
        double minSumma = Double.MAX_VALUE;

        for (int i = 0; i <= priser.size() - 4; i++) {
            double nuvarandeSumma = 0;
            for (int j = 0; j < 4; j++) {
                nuvarandeSumma += priser.get(i + j).getOrenPerKWh();
            }
            if (nuvarandeSumma < minSumma) {
                minSumma = nuvarandeSumma;
                bastaStart = i;
            }
        }

        System.out.printf("\nBest 4h Charging Window Starts At: Hour %s:00\n", priser.get(bastaStart).getTimme());
        System.out.printf("Average Window Price: %.2f öre/kWh\n", (minSumma / 4));
    }
}
