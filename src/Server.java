public class Server {
    public static void main(String[] args) throws Exception {
        // 创建并启动服务器
        ServerBootstrap bootstrap = new ServerBootstrap();
        bootstrap.handler(new EchoHandler())
                .bind(8080);

        System.out.println("基于自研框架的服务器已启动，监听端口 8080");
        System.out.println("Hello world!");
    }
}