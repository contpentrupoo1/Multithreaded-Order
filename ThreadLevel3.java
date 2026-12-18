public class ThreadLevel3 implements Runnable{
    private Depozit depozit;

    public ThreadLevel3(Depozit depozit) {
        this.depozit = depozit;
    }

    public void run()
    {
        try
        {
            while(depozit.deliverPackets())
            {

            }
        }
        catch (InterruptedException e)
        {
            Thread.currentThread().interrupt();
        }
    }
}
