import java.util.List;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        ElprisKlient klient = new ElprisKlient();
        List<PrisData> nuvarandePriser = null;
        String valtOmrade = "None Selected";

        // Run Option 1 by default on startup
        String startVal = valjOmrade(scanner, valtOmrade);
        if (startVal == null) {
            System.out.println("Goodbye!");
            scanner.close();
            return;
        }
        try {
            nuvarandePriser = klient.hemtaPriser(startVal);
            valtOmrade = startVal;
        } catch (Exception e) {
            System.out.println("Error loading initial zone: " + e.getMessage());
        }

        while (true) {
            System.out.println("\nElectricity Prices – Analytics Tool");
            System.out.println("========================");
            System.out.println("Current bidding zone: " + valtOmrade);
            System.out.println("------------------------");
            System.out.println("1. Select bidding zone (SE1, SE2, SE3, SE4) [Active: " + valtOmrade + "]");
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
                    String nyttOmrade = valjOmrade(scanner, valtOmrade);
                    if (nyttOmrade == null) {
                        System.out.println("Goodbye!");
                        break;
                    }
                    nuvarandePriser = klient.hemtaPriser(nyttOmrade);
                    valtOmrade = nyttOmrade;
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

    private static String valjOmrade(Scanner scanner, String aktivtOmrade) {
        while (true) {
            System.out.println("Current bidding zone: " + aktivtOmrade);
            System.out.print("Enter bidding zone (SE1, SE2, SE3, SE4) or 'e' to exit: ");
            String indata = scanner.nextLine().trim().toUpperCase();

            if (indata.equals("E")) {
                return null;
            }
            if (indata.matches("SE[1-4]")) {
                return indata;
            }
            System.out.println("Invalid zone. Try again.");
        }
    }
}
