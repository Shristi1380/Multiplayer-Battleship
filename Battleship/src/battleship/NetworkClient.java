package battleship;
import java.io.*;
import java.net.*;
import java.util.function.Consumer;

public class NetworkClient {
    private Socket socket;
    private ObjectOutputStream out;
    private ObjectInputStream in;
    private Thread reader;
    private Consumer<Message> listener;

    public void connect(String host, int port, Consumer<Message> listener) throws IOException {
        this.listener=listener;
        socket=new Socket();
        socket.connect(new InetSocketAddress(host,port),4000);
        out=new ObjectOutputStream(socket.getOutputStream()); out.flush();
        in=new ObjectInputStream(socket.getInputStream());
        reader=new Thread(() -> {
            try {
                while(!socket.isClosed()) {
                    Object obj=in.readObject();
                    if(obj instanceof Message && this.listener!=null) this.listener.accept((Message)obj);
                }
            } catch(Exception e) {
                if(this.listener!=null) this.listener.accept(new Message("LEFT","Connection to server was lost."));
            }
        },"Battleship-server-reader");
        reader.setDaemon(true); reader.start();
    }
    public synchronized void send(Message m) throws IOException {
        if(out==null) throw new IOException("Not connected");
        out.writeObject(m); out.flush(); out.reset();
    }
    public void close() { try { if(socket!=null) socket.close(); } catch(IOException ignored) {} }
}
