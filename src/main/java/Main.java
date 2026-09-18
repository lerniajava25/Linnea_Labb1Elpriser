package org.example;

import java.util.List;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        ElprisKlient klient = new ElprisKlient();
        List<PrisData> nuvarandePriser = null;
        String valtOmrade = "None Selected";

        while (true) {
            System.out.println("\nElectricity Prices – Analytics Tool (" + valtOmrade + ")");
            System.out.println("========================");
            System.out.println("1. Select bidding zone (SE1, SE2, SE3, SE4)");
            System.out.println("2. Min, Max, and Average Price");
            System.out.println("3. Sort prices (lowest to highest)");
            System.out.println("4. Best charging time (4 consecutive hours)");
            System.out.println("e. Exit");
            System.out.print("Select an option: ");

            String val = scanner.nextLine().trim().toLowerCase();

            if (val.equals("e")) {
                System.out.println("Goodbye!");
                break;
            }

            try {
                if (val.equals("1")) {
                    System.out.print("Enter bidding zone (SE1, SE2, SE3, SE4): ");
                    String indata = scanner.nextLine().trim().toUpperCase();
                    if (indata.matches("SE[1-4]")) {
                        valtOmrade = indata;
                        nuvarandePriser = klient.hemtaPriser(valtOmrade);
                    } else {
                        System.out.println("Invalid zone.");
                    }
                } else if (val.equals("2") || val.equals("3") || val.equals("4")) {
                    if (nuvarandePriser == null) {
                        System.out.println("Error: Select a zone first.");
                        continue;
                    }
                    if (val.equals("2")) PrisAnalysator.visaMinMaxMedel(nuvarandePriser);
                    if (val.equals("3")) PrisAnalysator.sorteraOchVisa(nuvarandePriser);
                    if (val.equals("4")) PrisAnalysator.hittaBastaLaddningstid(nuvarandePriser);
                } else {
                    System.out.println("Invalid menu choice.");
                }
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
        scanner.close();
    }
}
