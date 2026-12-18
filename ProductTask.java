import java.io.BufferedWriter;
import java.io.IOException;
import java.util.*;

public class ProductTask implements Runnable {
    private final Order order;
    private final String idProduct;
    private BufferedWriter productWrt;
    private Depozit depozit;
    private int[] productStatsTier;
    private List<String> livrat;

    
    public ProductTask(Order order, String idProduct, BufferedWriter productWrt, Depozit depozit, int[] productStatsTier, List<String> livrat) {
        this.order = order;
        this.idProduct = idProduct;
        this.productWrt = productWrt;
        this.depozit = depozit;
        this.productStatsTier = productStatsTier;
        this.livrat = livrat;
    }

    public void run()
    {
        synchronized(productWrt)
        {
            try
            {
                productWrt.write(order.getId() + "," + idProduct + ",shipped\n");
                productStatsTier[order.getTier()]++;
                livrat.add(idProduct);
            }
            catch (IOException e)
            {
                System.out.println("Product task " + e.getMessage());
            }
        }
        try
        {
            depozit.addProduct();
        }
        catch (InterruptedException e)
        {
            Thread.currentThread().interrupt();
        }

        order.terminat.release();
    }
}
