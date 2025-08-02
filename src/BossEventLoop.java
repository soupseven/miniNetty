import java.io.IOException;
import java.nio.channels.SelectionKey;
import java.nio.channels.ServerSocketChannel;
import java.nio.channels.SocketChannel;
import java.util.Iterator;

class BossEventLoop extends AbstractEventLoop {
    private final WorkerEventLoop[] workers;
    private int nextWorkerIndex = 0;

    public BossEventLoop(int workerThreads) throws IOException {
        super();
        this.workers = new WorkerEventLoop[workerThreads];
        for (int i = 0; i < workerThreads; i++) {
            workers[i] = new WorkerEventLoop();
            workers[i].start();
        }
    }

    @Override
    public void run() {
        try {
            while (running && !Thread.interrupted()) {
                int readyChannels = selector.select(500);
                if (readyChannels == 0) {
                    processTasks();
                    continue;
                }

                Iterator<SelectionKey> keyIterator = selector.selectedKeys().iterator();
                while (keyIterator.hasNext()) {
                    SelectionKey key = keyIterator.next();
                    keyIterator.remove();

                    if (key.isAcceptable()) {
                        handleAccept(key);
                    }
                }
                processTasks();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void handleAccept(SelectionKey key) {
        try {
            ServerSocketChannel serverChannel = (ServerSocketChannel) key.channel();
            SocketChannel clientChannel = serverChannel.accept();

            // 使用轮询策略选择worker
            WorkerEventLoop worker = workers[nextWorkerIndex];
            nextWorkerIndex = (nextWorkerIndex + 1) % workers.length;

            // 将客户端通道注册到worker
            worker.submit(() -> worker.register(clientChannel, (ChannelHandler) key.attachment()));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }


    @Override
    public void register(ServerSocketChannel channel, ChannelHandler handler) {
        try{
            channel.configureBlocking(false);
            channel.register(selector, SelectionKey.OP_ACCEPT, handler);
        }catch (IOException e){
            e.printStackTrace();
        }
    }


}
