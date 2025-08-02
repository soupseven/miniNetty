import java.nio.channels.ServerSocketChannel;
import java.nio.channels.SocketChannel;

interface EventLoop extends Runnable {
    void register(SocketChannel channel, ChannelHandler handler);

    void register(ServerSocketChannel channel, ChannelHandler handler);
    void submit(Runnable task);

    void shutdown();

    void start();
}
