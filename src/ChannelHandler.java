/**
 * 通道处理器接口
 */
interface ChannelHandler {
    void channelRead(ChannelContext ctx, Object msg);

    void write(ChannelContext ctx, Object msg);

    void channelActive(ChannelContext ctx);

    void channelInactive(ChannelContext ctx);

    void exceptionCaught(ChannelContext ctx, Throwable cause);
}
