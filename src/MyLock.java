import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import java.util.concurrent.locks.LockSupport;

public class MyLock {

    AtomicBoolean flag = new AtomicBoolean(false);
    Thread owner = Thread.currentThread();
    AtomicReference<Node> head = new AtomicReference<>(new Node());
    AtomicReference<Node> tail = new AtomicReference<>(head.get());

    void lock() {
        while (true) {
            if (flag.compareAndSet(false, true)) {
                System.out.println(Thread.currentThread().getName() + "直接拿到了锁");
                owner = Thread.currentThread();
                return;
            }
            Node current = new Node();
            current.thread = Thread.currentThread();
            while (true) {
                Node currentTail = tail.get();
                if (tail.compareAndSet(currentTail, current)) {
                    System.out.println(Thread.currentThread().getName() + "加入到了链表尾");
                    current.pre = currentTail;
                    currentTail.next = current;
                    break;
                }
            }
            while (true) {
                if (current.pre == head.get() && flag.compareAndSet(false, true)) {
                    owner = Thread.currentThread();
                    head.set(current);
                    current.pre.next = null;
                    current.pre = null;
                    System.out.println(Thread.currentThread().getName() + "被唤醒之后,拿到了锁");
                    return;
                }
                LockSupport.park();
            }
        }
    }

    void unlock() {
        if (Thread.currentThread() != this.owner) {
            throw new IllegalStateException("当前线程没有锁,不能解锁");
        }
        Node headNode = head.get();
        Node next = headNode.next;
        flag.set(false);
        if (next != null) {
            System.out.println(Thread.currentThread().getName() + "唤醒了" + next.thread.getName());
            LockSupport.unpark(next.thread);
        }
    }


    class Node {
        Node pre;
        Node next;
        Thread thread;
    }
}
