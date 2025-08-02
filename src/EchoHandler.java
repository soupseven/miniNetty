import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;

class EchoHandler implements ChannelHandler {
    @Override
    public void channelRead(ChannelContext ctx, Object msg) {
        System.out.println("服务器收到: " + msg);

        // 业务处理：将消息转为大写
        String response = msg.toString().toUpperCase();
        System.out.println("服务器返回: " + response);

        // 写回客户端
        write(ctx, response);
    }

    @Override
    public void write(ChannelContext ctx, Object msg) {
        try {
            byte[] data = msg.toString().getBytes(StandardCharsets.UTF_8);
            ByteBuffer buffer = ByteBuffer.wrap(data);
            ctx.channel().write(buffer);
        } catch (IOException e) {
            exceptionCaught(ctx, e);
        }
    }

    @Override
    public void channelActive(ChannelContext ctx) {
        System.out.println("客户端连接: " + ctx.channel().socket().getRemoteSocketAddress());
    }

    @Override
    public void channelInactive(ChannelContext ctx) {
        System.out.println("客户端断开: " + ctx.channel().socket().getRemoteSocketAddress());
    }

    @Override
    public void exceptionCaught(ChannelContext ctx, Throwable cause) {
        System.err.println("发生异常: " + cause.getMessage());
        try {
            ctx.channel().close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}