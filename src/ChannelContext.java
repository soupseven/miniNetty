import java.nio.channels.SocketChannel;

class ChannelContext {
    private final SocketChannel channel;
    private final ChannelHandler handler;

    public ChannelContext(SocketChannel channel, ChannelHandler handler) {
        this.channel = channel;
        this.handler = handler;
    }

    public SocketChannel channel() {
        return channel;
    }

    public ChannelHandler handler() {
        return handler;
    }
}
