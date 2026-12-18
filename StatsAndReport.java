import java.io.*;
import java.util.*;
import java.io.IOException;
import java.util.concurrent.*;




public class StatsAndReport {
    
    private final  static String[] Tiername = {"ECONOMY", "STANDARD", "EXPRESS"};

    public static void StatsReport(int P, int[] orderStatsTier, int[] productStatsTier, int[] tripsStatsTier, List<String> livrat) {

        try(BufferedWriter StatsWrt = new BufferedWriter(new FileWriter("stats_out.txt")))
        {
            for(int tier = 2; tier >= 0; tier--)
            {
                StatsWrt.write(Tiername[tier] + "," + orderStatsTier[tier] + "," + productStatsTier[tier] + "," + tripsStatsTier[tier] + "\n");
            }
        }
        catch (IOException e)
        {
            System.out.println("Report " + e.getMessage());
        }

        ForkJoinPool fjp = new ForkJoinPool(P, ForkJoinPool.defaultForkJoinWorkerThreadFactory, null, false,
                P,
                P,
                1,
                null,
                60L,
                TimeUnit.SECONDS);

        Map<String, Integer> aparitii = fjp.invoke(new FrequencyTask(livrat, 0, livrat.size()));
        fjp.shutdown();

        List<Map.Entry<String, Integer>> sortat = new ArrayList<>(aparitii.entrySet());
        sortat.sort((a, b) ->
        {
            int test = Integer.compare(b.getValue(), a.getValue());
            if(test != 0)
                return test;

            return a.getKey().compareTo(b.getKey());
        });

        try(BufferedWriter ReportWrt = new BufferedWriter(new FileWriter("raport_out.txt"))) {
            int limit = Math.min(5, sortat.size());

            for(int i = 0; i < limit; i++)
            {
                Map.Entry<String, Integer> element = sortat.get(i);
                ReportWrt.write(element.getKey() + "," + element.getValue() + "\n");
            }
        }
        catch (IOException e)
        {
            System.out.println("Report " + e.getMessage());
        }


    }
}
