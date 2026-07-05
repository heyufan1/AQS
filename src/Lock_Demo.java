import java.util.ArrayList;
import java.util.List;

public class Lock_Demo {
    public static void main(String[] args) throws InterruptedException {
        List<Thread> threadList = new ArrayList<>();
        int[] count = new int[1000];
        count[0] = 1000;
        MyLock lock = new MyLock();
        for (int i = 0; i < 100; i++) {
            threadList.add(new Thread(() -> {
                lock.lock();
                for (int j = 0; j < 10; j++) {
                    try {
                        Thread.sleep(2);
                    } catch (InterruptedException e) {
                        throw new RuntimeException(e);
                    }
                    count[0]--;
                }
                lock.unlock();
            }));
        }
        for (Thread thread : threadList) {
            thread.start();
        }

        for (Thread thread : threadList) {
            thread.join();
        }
        System.out.println(count[0]);

    }
}
