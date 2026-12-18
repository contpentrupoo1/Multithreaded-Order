import java.util.ArrayList;
import java.util.concurrent.Semaphore;

public class Order {
    private int count;
    private String id;
    private int tier;
    private ArrayList<String> ListProduct;
    public final Semaphore terminat = new Semaphore(0);

    public Order(int count, String id, int tier, ArrayList<String> ListProduct) {
        this.count = count;
        this.id = id;
        this.tier = tier;
        this.ListProduct = ListProduct;
    }

    public Order() {
    }

    public int getCount() {
        return count;
    }

    public void setCount(int count) {
        this.count = count;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public int getTier() {
        return tier;
    }

    public void setTier(int tier) {
        this.tier = tier;
    }

    public ArrayList<String> getProducts() {
        return ListProduct;
    }

    public void setProducts(ArrayList<String> ListProduct) {
        this.ListProduct = ListProduct;
    }

    public void addProduct(String test) {
        this.ListProduct.add(test);
    }

    public void productShipped()
    {
        terminat.release();
    }

    public void acquireOnTheSemphore() throws InterruptedException
    {
        terminat.acquire(count);
    }
}
