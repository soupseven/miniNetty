import java.net.InetSocketAddress;
import java.nio.channels.ServerSocketChannel;

class ServerBootstrap {
    private ChannelHandler handler;
    private int workerThreads = Runtime.getRuntime().availableProcessors() * 2;

    public ServerBootstrap handler(ChannelHandler handler) {
        this.handler = handler;
        return this;
    }

    public ServerBootstrap workerThreads(int threads) {
        this.workerThreads = threads;
        return this;
    }

    public void bind(int port) throws Exception {
        BossEventLoop bossLoop = new BossEventLoop(workerThreads);
  //      bossLoop.start();
        new Thread(bossLoop).start();

        ServerSocketChannel serverChannel = ServerSocketChannel.open();
        serverChannel.socket().bind(new InetSocketAddress(port));

        bossLoop.register(serverChannel, handler);
    }
}