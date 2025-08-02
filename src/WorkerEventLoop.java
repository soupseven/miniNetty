import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.SelectionKey;
import java.nio.channels.SocketChannel;
import java.nio.charset.StandardCharsets;
import java.util.Iterator;

class WorkerEventLoop extends AbstractEventLoop {
    public WorkerEventLoop() throws IOException {
        super();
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

                    if (!key.isValid()) continue;

                    if (key.isReadable()) {
                        handleRead(key);
                    }
                }
                processTasks();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void handleRead(SelectionKey key) {
        SocketChannel channel = (SocketChannel) key.channel();
        ChannelContext ctx = (ChannelContext) key.attachment();

        try {
            ByteBuffer buffer = ByteBuffer.allocate(1024);
            int bytesRead = channel.read(buffer);
            if (bytesRead > 0) {
                buffer.flip();
                byte[] data = new byte[buffer.remaining()];
                buffer.get(data);
                ctx.handler().channelRead(ctx, new String(data, StandardCharsets.UTF_8));
            } else if (bytesRead < 0) {
                // 连接关闭
                key.cancel();
                channel.close();
                ctx.handler().channelInactive(ctx);
            }
        } catch (IOException e) {
            key.cancel();
            try {
                channel.close();
            } catch (IOException ex) {
                ex.printStackTrace();
            }
            ctx.handler().exceptionCaught(ctx, e);
        }
    }

    @Override
    public void register(SocketChannel channel, ChannelHandler handler) {
        try {
            channel.configureBlocking(false);
            ChannelContext ctx = new ChannelContext(channel, handler);
            SelectionKey key = channel.register(selector, SelectionKey.OP_READ, ctx);
            handler.channelActive(ctx);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}