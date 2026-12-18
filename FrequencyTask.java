import java.util.*;
import java.util.concurrent.RecursiveTask;

public class FrequencyTask extends RecursiveTask<Map<String, Integer>> {
    private static int test = 250;
    private List<String> ListProduct;
    private int start;
    private int end;

    public FrequencyTask(List<String> ListProduct, int start, int end) {
        this.ListProduct = ListProduct;
        this.start = start;
        this.end = end;
    }

    protected Map<String, Integer> compute()
    {
        if(end - start <= test)
        {
            Map<String, Integer> aparitii = new HashMap<>();
            for(int i = start; i < end; i++)
            {
                String prod = ListProduct.get(i);
                int count = aparitii.getOrDefault(prod, 0);
                aparitii.put(prod, count + 1);
            }
            return aparitii;
        }

        int mid = start + (end - start) / 2;

        FrequencyTask left = new FrequencyTask(ListProduct, start, mid);
        FrequencyTask right = new FrequencyTask(ListProduct, mid, end);

        left.fork();
        Map<String, Integer> mapRight = right.compute();
        Map<String, Integer> mapLeft = left.join();

        mapRight.forEach((IdProduct, count) -> mapLeft.merge(IdProduct, count, Integer::sum));

        return mapLeft;
    }

//    private void fork() {
//
//    }
}
