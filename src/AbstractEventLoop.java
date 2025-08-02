import java.io.IOException;
import java.nio.channels.Selector;
import java.nio.channels.ServerSocketChannel;
import java.nio.channels.SocketChannel;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

abstract class AbstractEventLoop implements EventLoop {
    protected final Selector selector;
    protected final ExecutorService executor;
    protected final Queue<Runnable> taskQueue = new ConcurrentLinkedQueue<>();
    protected volatile boolean running = true;

    public AbstractEventLoop() throws IOException {
        this.selector = Selector.open();
        this.executor = Executors.newSingleThreadExecutor(r -> {
            Thread t = new Thread(r);
            t.setName("mini-netty-eventloop");
            t.setDaemon(true);
            return t;
        });
    }

    @Override
    public void submit(Runnable task) {
        taskQueue.add(task);
        selector.wakeup(); // 唤醒选择器处理任务
    }

    @Override
    public void shutdown() {
        running = false;
        executor.shutdown();
        selector.wakeup();
    }

    protected void processTasks() {
        Runnable task;
        while ((task = taskQueue.poll()) != null) {
            task.run();
        }
    }
    @Override
    public void register(ServerSocketChannel channel, ChannelHandler handler) {
    }
    @Override
    public void register(SocketChannel channel, ChannelHandler handler) {
    }
    @Override
    public void  start(){
        executor.submit(this);
    }
}