import java.io.*;
import java.util.*;
import java.util.concurrent.*;

class ThreadLevel1 implements Runnable {
    private final File file;
    private final long start;
    private final long end;
    private final File file1;
    private final ExecutorService tpe2;
    private final CyclicBarrier Terminatval;
    private final BufferedWriter OrderWrt;
    private final BufferedWriter ProductWrt;
    private Depozit depozit;
    private int[] TierOrder;
    private int[] TierProduct;
    private List<String> ListItems;

    //    public ThreadLevel1(File file, long start, long end, File file1)
//    {
//        this.file = file;
//        this.start = start;
//        this.end = end;
//        //this.comenzi = comenzi;
//        this.file1 = file1;
//    }

//    public ThreadLevel1(File file, long start, long end, File file1, ExecutorService tpe2, CyclicBarrier Terminatval, BufferedWriter OrderWrt, BufferedWriter ProductWrt) {
//        this.file = file;
//        this.start = start;
//        this.end = end;
//        this.file1 = file1;
//        this.tpe2 = tpe2;
//        this.Terminatval = Terminatval;
//        this.OrderWrt = OrderWrt;
//        this.ProductWrt = ProductWrt;
//    }


    public ThreadLevel1(File file, long start, long end, File file1, ExecutorService tpe2, CyclicBarrier Terminatval, BufferedWriter OrderWrt, BufferedWriter ProductWrt, Depozit depozit, int[] TierOrder, int[] TierProduct, List<String> ListItems) {
        this.file = file;
        this.start = start;
        this.end = end;
        this.file1 = file1;
        this.tpe2 = tpe2;
        this.Terminatval = Terminatval;
        this.OrderWrt = OrderWrt;
        this.ProductWrt = ProductWrt;
        this.depozit = depozit;
        this.TierOrder = TierOrder;
        this.TierProduct = TierProduct;
        this.ListItems = ListItems;
    }


    public void run()
    {
        Map<String, Order> comenzi = new HashMap<>();

        try(RandomAccessFile rptr = new RandomAccessFile(file, "r"))
        {
            if(start > 0)
            {
                rptr.seek(start - 1);
                rptr.readLine();
            }
            else
            {
                rptr.seek(0);
            }
            String line;
            while(rptr.getFilePointer() < end && (line = rptr.readLine()) != null) {

                int virgula = line.indexOf(',');
                int virgula1 = line.indexOf(',', virgula + 1);

                if (virgula == -1) {
                    continue;
                }

                String OrderId = line.substring(0, virgula).trim();
                int count = 0;
                count = Integer.parseInt(line.substring(virgula + 1, virgula1).trim());
                if (count == 0)
                {
                    continue;
                }

                int tier = 0;
                // String productId = line.substring(virgula + 3).trim();
                if ((line.substring(virgula1 + 1).trim()).charAt(1) == 'C') {
                    tier = 0;
                }
                if ((line.substring(virgula1 + 1).trim()).charAt(1) == 'T') {
                    tier = 1;
                }
                if ((line.substring(virgula1 + 1).trim()).charAt(1) == 'X') {
                    tier = 2;
                }

                comenzi.put(OrderId, new Order(count, OrderId, tier, new ArrayList<>()));

            }
        }
        catch (IOException e)
        {
            e.printStackTrace();
        }

        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        Scanner sc = null;

        if(!comenzi.isEmpty()) {
            try {
                sc = new Scanner(file1);
            } catch (FileNotFoundException e) {
                throw new RuntimeException(e);
            }
            String temp;
            while (sc.hasNextLine()) {

                temp = sc.nextLine();
                int test = temp.indexOf(',');
                String IdOrder = temp.substring(0, test).trim();
                String IdProduct = temp.substring(test + 1).trim();

                if (comenzi.containsKey(IdOrder)) {
                    Order altceva = comenzi.get(IdOrder);
                    altceva.addProduct(IdProduct);

                }
            }
        }
        try
        {
            for(int tier = 2; tier >= 0; tier--)
            {
                for(Order order : comenzi.values())
                {
                    if(order.getTier() != tier)
                    {
                        continue;
                    }
                    for(String value : order.getProducts())
                    {
                        tpe2.submit(new ProductTask(order, value, ProductWrt, depozit, TierProduct, ListItems));
                    }
                    order.acquireOnTheSemphore();

                    synchronized(OrderWrt)
                    {
                        OrderWrt.write(order.getId() + "," + order.getCount() + ",shipped\n");
                        TierOrder[order.getTier()]++;
                    }
                }

                Terminatval.await();
            }
        }
        catch (InterruptedException | BrokenBarrierException | IOException e)
        {
            System.out.println("Thread level 1 " + e.getMessage());
        }
    }
}


public class Tema1
{
    // static Map<String, List<String>> hashMap = new ConcurrentHashMap<>();  o sa am unul per thread initial voiam sa am unul si dupa sa sincronizez accesul
    public static void main(String[] args) throws IOException, InterruptedException {

    File file = new File(args[0], "orders.txt");
    int P = Integer.parseInt(args[1]);
    File file1 = new File(args[0], "order_products.txt");

    long segment = file.length() / P;
    
    int[] TierOrder = new int[3];
    int[] TierProduct = new int[3];
    List<String> ListItems = new ArrayList<>();
    Depozit depozit = new Depozit(P, TierOrder, TierProduct, ListItems);

    ExecutorService tpe2 = Executors.newFixedThreadPool(P);
    CyclicBarrier Terminatval = new CyclicBarrier(P, depozit::TierJumpNext);
    BufferedWriter OrderWrt = new BufferedWriter(new FileWriter("orders_out.txt"));
    BufferedWriter ProductWrt = new BufferedWriter(new FileWriter("order_products_out.txt"));

    Thread[] threads = new Thread[P];
    Thread[] threads1 = new Thread[P];

    for(int i = 0; i < P; i++)
    {
        long start = i * segment;
        long end = 0;
        if (i == P - 1)
        {
            end = file.length();
        }
        else
        {
            end = (i + 1) * segment;
        }

        threads[i] = new Thread(new ThreadLevel1(file, start, end, file1, tpe2, Terminatval, OrderWrt, ProductWrt, depozit, TierOrder, TierProduct, ListItems));
        threads[i].start();

        threads1[i] = new Thread(new ThreadLevel3(depozit));
        threads1[i].start();
    }

    for(int i = 0; i < P; i++)
    {
        threads[i].join();
    }

    for(int i = 0; i < P; i++)
    {
        threads1[i].join();
    }


    tpe2.shutdown();
    // tpe2.awaitTermination(Long.MAX_VALUE, TimeUnit.NANOSECONDS);
    OrderWrt.close();
    ProductWrt.close();


//        Scanner myObj = new Scanner(System.in);
//        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
//        File file = new File(args[0]);
//        Scanner sc = new Scanner(file);
//        String line;
//        int temp;
//        String IdOrder;
//        String IdProduct;
//
//        while(sc.hasNextLine())
//        {
//            // hashMap.put(sc.nextLine(), sc.hasNext());
//            line = sc.nextLine();
//            temp = line.indexOf(',');
//            IdOrder = line.substring(2, temp).trim();
//            IdProduct = line.substring(temp + 3).trim();
//            hashMap.computeIfAbsent(IdOrder, k -> Collections.synchronizedList(new ArrayList<>())).add(IdProduct);
//
//            // System.out.println(IdOrder + " " + IdProduct);
//            /*
//            System.out.println(sc.next());
//            System.out.println(sc.nextLine());
//            */
//            // System.out.println(id + " ");
//        }
    }
}

