import java.util.List;

public class Depozit {

    private int count = 0; // nr produse
    private boolean Terminareval = false;
    private boolean Alldone = false;
    private int TempTier = 2;
    private int[] tripStatsTier = new int[3];

    private int P;
    private int[] orderStatsTier;
    private int[] productStatsTier;
    private List<String> livrat;

    public Depozit(int p, int[] orderStatsTier, int[] productStatsTier, List<String> livrat) {
        P = p;
        this.orderStatsTier = orderStatsTier;
        this.productStatsTier = productStatsTier;
        this.livrat = livrat;
    }

    public synchronized void addProduct() throws InterruptedException {
        while(count == 20)
        {
            wait();
        }
        count++;
        notifyAll();
    }

    public synchronized boolean deliverPackets() throws InterruptedException {
        while(!Alldone && count < 10 && !(Terminareval && count > 0))
        {
            wait();
        }

        if(Alldone && count == 0)
        {
            return false;
        }

        if((Terminareval && count > 0) || count >= 10)
        {
            count -= Math.min(count, 10);
            tripStatsTier[TempTier]++;
            notifyAll();
            return true;
        }
        return true;
    }

    public void TierJumpNext(){
        boolean test = false;
        synchronized(this)
        {
            Terminareval = true;
            notifyAll();
            try {
                while (count > 0) {
                    wait();
                }
            }
            catch (InterruptedException e)
            {
                Thread.currentThread().interrupt();
                return;
            }

            Terminareval = false;
            TempTier--;

            if(TempTier < 0)
            {
                Alldone = true;
                test = true;
                notifyAll();
            }
        }

        if(test)
        {
            StatsAndReport.StatsReport(P, orderStatsTier, productStatsTier, tripStatsTier, livrat);
        }
    }
}
