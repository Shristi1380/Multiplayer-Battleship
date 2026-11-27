package battleship;
import java.io.*;
import java.net.*;

public class ClientHandler implements Runnable {
    private final GameServer server;
    private final Socket socket;
    private ObjectOutputStream out;
    private ObjectInputStream in;
    int playerId;
    boolean ready=false;

    ClientHandler(GameServer server, Socket socket) { this.server=server; this.socket=socket; }
    synchronized void send(Message m) {
        try { if(out!=null) { out.writeObject(m); out.flush(); out.reset(); } }
        catch(IOException e) { close(); }
    }
    @Override public void run() {
        try {
            out=new ObjectOutputStream(socket.getOutputStream()); out.flush();
            in=new ObjectInputStream(socket.getInputStream());
            Message welcome=new Message("WELCOME");
            welcome.player=playerId;
            send(welcome);
            server.clientReady(this);
            while(true) {
                Object obj=in.readObject();
                if(obj instanceof Message) server.handle(this,(Message)obj);
            }
        } catch(Exception ignored) {
        } finally { close(); server.disconnected(this); }
    }
    private void close() { try { socket.close(); } catch(IOException ignored) {} }
}
