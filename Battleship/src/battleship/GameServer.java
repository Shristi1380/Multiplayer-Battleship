package battleship;

import java.io.*;
import java.net.*;
import java.util.*;

public class GameServer implements Runnable {
    public static final int DEFAULT_PORT = 5050;
    private final int port;
    private ServerSocket server;
    private final List<ClientHandler> players = new ArrayList<>();
    private final Board[] boards = {new Board(), new Board()};
    private int turn = 0;
    private boolean started = false;

    public GameServer(int port) { this.port=port; }
    public GameServer() { this(DEFAULT_PORT); }

    @Override public void run() {
        try (ServerSocket ss = new ServerSocket(port)) {
            server=ss;
            System.out.println("Battleship server listening on port " + port);
            while (!ss.isClosed()) {
                Socket socket=ss.accept();
                ClientHandler client=new ClientHandler(this,socket);
                synchronized(this) {
                    if(players.size()>=2) { socket.close(); continue; }
                    players.add(client);
                    client.playerId=players.size()-1;
                }
                new Thread(client,"Battleship-client-"+client.playerId).start();
            }
        } catch(IOException e) {
            if(server==null || !server.isClosed()) System.err.println("Server error: "+e.getMessage());
        }
    }

    public synchronized void clientReady(ClientHandler client) {
        if(players.size()==1) client.send(new Message("WAITING","Waiting for another player..."));
        if(players.size()==2) {
            started=true;
            broadcast(new Message("START","Both players connected. Place your fleet!"));
        }
    }

    public synchronized void handle(ClientHandler client, Message m) {
        int id=client.playerId;
        if ("PLACE".equals(m.type)) {
            try {
                boards[id].loadShips(m.ships);
                client.ready=true;
                client.send(new Message("STATUS","Fleet placed. Waiting for opponent..."));
                if(players.size()==2 && players.get(0).ready && players.get(1).ready) {
                    turn=0;
                    broadcast(new Message("PLAY","Both fleets ready. Player 1 fires first."));
                    sendState();
                }
            } catch(Exception ex) { client.send(new Message("ERROR","Invalid fleet layout.")); }
        } else if ("FIRE".equals(m.type)) {
            if(!started || players.size()!=2 || !players.get(0).ready || !players.get(1).ready) return;
            if(id!=turn) { client.send(new Message("ERROR","It's not your turn yet.")); return; }
            int opponent=1-id;
            if(m.row<0||m.row>=10||m.col<0||m.col>=10||boards[opponent].wasShot(m.row,m.col)) {
                client.send(new Message("ERROR","That square has already been fired at. Choose another.")); return;
            }
            boards[opponent].fire(m.row,m.col);
            boolean hit=boards[opponent].hasShip(m.row,m.col);
            Message result=new Message("SHOT"); result.row=m.row; result.col=m.col; result.hit=hit;
            players.get(id).send(result);
            Message incoming=new Message("INCOMING"); incoming.row=m.row; incoming.col=m.col; incoming.hit=hit;
            players.get(opponent).send(incoming);
            if(boards[opponent].allSunk()) {
                broadcast(new Message("OVER","Player "+(id+1)+" wins!"));
                started=false;
            } else {
                turn=opponent;
                sendState();
            }
        } else if("REMATCH".equals(m.type)) {
            // A fresh server session is easiest to understand and avoids stale fleet state.
            client.send(new Message("STATUS","Please close both windows and start a new game for a rematch."));
        }
    }

    private void sendState() {
        for(int i=0;i<players.size();i++) {
            Message s=new Message("STATE");
            s.turn=turn;
            s.ownShots=boards[i].encodeShots();
            s.enemyShots=boards[1-i].encodeShots();
            players.get(i).send(s);
        }
    }

    public synchronized void disconnected(ClientHandler c) {
        players.remove(c);
        for(ClientHandler p:players) p.send(new Message("LEFT","Your opponent disconnected."));
        started=false;
    }
    private void broadcast(Message m) { for(ClientHandler p:players) p.send(m); }
}
