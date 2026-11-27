package battleship;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.IOException;

public class MainFrame extends JFrame {
    private final JTextField nameField=new JTextField("Player",12);
    private final JTextField hostField=new JTextField("localhost",12);
    private final JTextField portField=new JTextField("5050",5);
    private final JLabel status=new JLabel("Host a game or connect to a friend.");
    private final NetworkClient client=new NetworkClient();
    private final Board ownBoard=new Board();
    private final BoardPanel ownPanel=new BoardPanel(true,null);
    private final BoardPanel enemyPanel=new BoardPanel(false,(r,c)->fire(r,c));
    private final JButton readyButton=new JButton("I'm ready");
    private final JButton randomButton=new JButton("Randomize fleet");
    private final JLabel turnLabel=new JLabel("Not connected");
    private boolean connected=false, ready=false, myTurn=false;
    private int playerId=-1;
    private String playerName="Player";

    public MainFrame() {
        super("Battleship — Naval Duel");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setMinimumSize(new Dimension(900,650));
        setLocationRelativeTo(null);
        showConnect();
        addWindowListener(new WindowAdapter(){public void windowClosed(WindowEvent e){client.close();}});
    }

    private JPanel background() {
        JPanel p=new JPanel(); p.setBackground(new Color(241,247,251)); return p;
    }
    private JLabel heading(String text) {
        JLabel l=new JLabel(text); l.setFont(new Font("Segoe UI",Font.BOLD,27)); l.setForeground(new Color(24,55,78)); return l;
    }
    private void showConnect() {
        JPanel root=background(); root.setLayout(new GridBagLayout());
        JPanel card=new JPanel(); card.setBackground(Color.WHITE); card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(210,225,235)),BorderFactory.createEmptyBorder(32,38,32,38)));
        card.setLayout(new BoxLayout(card,BoxLayout.Y_AXIS));
        JLabel title=heading("BATTLESHIP"); title.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel sub=new JLabel("A two-player naval strategy game"); sub.setForeground(new Color(95,120,138)); sub.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(title); card.add(Box.createVerticalStrut(6)); card.add(sub); card.add(Box.createVerticalStrut(28));
        JPanel fields=new JPanel(new GridLayout(3,2,12,12)); fields.setBackground(Color.WHITE);
        fields.add(new JLabel("Your name")); fields.add(nameField);
        fields.add(new JLabel("Server host")); fields.add(hostField);
        fields.add(new JLabel("Port")); fields.add(portField);
        card.add(fields); card.add(Box.createVerticalStrut(20));
        JButton host=new JButton("Host a game"); JButton join=new JButton("Connect to game");
        host.addActionListener(e->hostGame()); join.addActionListener(e->connect());
        style(host,new Color(20,112,151)); style(join,new Color(45,78,105));
        JPanel buttons=new JPanel(new GridLayout(1,2,12,0)); buttons.setBackground(Color.WHITE); buttons.add(host); buttons.add(join);
        card.add(buttons); card.add(Box.createVerticalStrut(18)); status.setAlignmentX(Component.CENTER_ALIGNMENT); card.add(status);
        root.add(card); setContentPane(root); revalidate(); repaint(); pack(); setSize(900,650); setLocationRelativeTo(null);
    }
    private void style(JButton b,Color c) { b.setBackground(c); b.setForeground(Color.WHITE); b.setFocusPainted(false); b.setFont(new Font("Segoe UI",Font.BOLD,14)); }
    private void hostGame() {
        try {
            int port=Integer.parseInt(portField.getText().trim());
            Thread t=new Thread(new GameServer(port),"Battleship-server"); t.setDaemon(true); t.start();
            hostField.setText("localhost");
            Timer timer=new Timer(350,e->{((Timer)e.getSource()).stop(); connect();}); timer.setRepeats(false); timer.start();
        } catch(Exception ex) { JOptionPane.showMessageDialog(this,"Enter a valid port (default 5050)."); }
    }
    private void connect() {
        if(connected)return;
        try {
            playerName=nameField.getText().trim().isEmpty()?"Player":nameField.getText().trim();
            int port=Integer.parseInt(portField.getText().trim());
            client.connect(hostField.getText().trim(),port,m->SwingUtilities.invokeLater(()->onMessage(m)));
            connected=true; status.setText("Connecting...");
            Message join=new Message("JOIN",playerName); client.send(join);
            showGame();
        } catch(Exception ex) {
            connected=false; JOptionPane.showMessageDialog(this,"Couldn't connect: "+ex.getMessage()+"\nStart the host first, then connect the second player.");
        }
    }
    private void showGame() {
        JPanel root=background(); root.setLayout(new BorderLayout(15,15)); root.setBorder(BorderFactory.createEmptyBorder(20,24,20,24));
        JPanel top=new JPanel(new BorderLayout()); top.setOpaque(false); top.add(heading("BATTLESHIP"),BorderLayout.WEST);
        turnLabel.setFont(new Font("Segoe UI",Font.BOLD,15)); turnLabel.setForeground(new Color(35,91,120)); top.add(turnLabel,BorderLayout.EAST); root.add(top,BorderLayout.NORTH);
        JPanel boards=new JPanel(new GridLayout(1,2,25,0)); boards.setOpaque(false);
        boards.add(boardCard("YOUR FLEET",ownPanel)); boards.add(boardCard("OPPONENT'S WATERS",enemyPanel)); root.add(boards,BorderLayout.CENTER);
        JPanel bottom=new JPanel(new FlowLayout(FlowLayout.CENTER,12,8)); bottom.setOpaque(false);
        style(randomButton,new Color(75,102,124)); style(readyButton,new Color(20,112,151));
        randomButton.addActionListener(e->{ownBoard.randomize(); ownPanel.setData(ownBoard.encodeShips(),""); status.setText("Fleet randomized. Click I'm ready when satisfied.");});
        readyButton.addActionListener(e->sendFleet());
        bottom.add(randomButton); bottom.add(readyButton); bottom.add(status); root.add(bottom,BorderLayout.SOUTH);
        setContentPane(root); setSize(1000,720); setLocationRelativeTo(null);
        ownBoard.randomize(); ownPanel.setData(ownBoard.encodeShips(),"");
    }
    private JPanel boardCard(String title,BoardPanel panel) {
        JPanel p=new JPanel(new BorderLayout(5,8)); p.setBackground(Color.WHITE); p.setBorder(BorderFactory.createEmptyBorder(12,12,12,12));
        JLabel l=new JLabel(title,SwingConstants.CENTER); l.setFont(new Font("Segoe UI",Font.BOLD,14)); l.setForeground(new Color(52,81,102));
        p.add(l,BorderLayout.NORTH); p.add(panel,BorderLayout.CENTER); return p;
    }
    private void sendFleet() {
        if(ready)return;
        try { Message m=new Message("PLACE"); m.ships=ownBoard.encodeShips(); client.send(m); ready=true;
            readyButton.setEnabled(false); randomButton.setEnabled(false); status.setText("Fleet sent. Waiting for opponent...");
        } catch(IOException e) { status.setText("Could not send fleet."); }
    }
    private void fire(int r,int c) {
        if(!connected||!ready||!myTurn)return;
        try { Message m=new Message("FIRE"); m.row=r; m.col=c; client.send(m); myTurn=false; turnLabel.setText("Shot sent...");
        } catch(IOException e) { status.setText("Connection error."); }
    }
    private void onMessage(Message m) {
        switch(m.type) {
            case "WELCOME":
                playerId=m.player;
                status.setText("Connected as Player " + (playerId+1) + ". Waiting for opponent...");
                break;
            case "WAITING": status.setText(m.text); break;
            case "START": status.setText("Opponent connected! Randomize your fleet, then click I'm ready."); break;
            case "STATUS": status.setText(m.text); break;
            case "PLAY": status.setText("Game started. Click the opponent's grid on your turn."); break;
            case "SHOT": status.setText(m.hit?"Direct hit!":"Splash — missed."); break;
            case "INCOMING":
                status.setText(m.hit?"Your ship was hit!":"Opponent missed.");
                // The own-board shots are refreshed from STATE.
                break;
            case "STATE":
                myTurn=(playerId>=0 && m.turn==playerId);
                turnLabel.setText(myTurn?"YOUR TURN — fire at opponent":"OPPONENT'S TURN");
                enemyPanel.setData("",m.enemyShots);
                ownPanel.setData(ownBoard.encodeShips(),m.ownShots);
                break;
            case "OVER":
                myTurn=false; turnLabel.setText("GAME OVER"); JOptionPane.showMessageDialog(this,m.text); break;
            case "LEFT": myTurn=false; status.setText(m.text); break;
            case "ERROR":
                status.setText(m.text);
                myTurn=false;
                turnLabel.setText("WAITING FOR TURN UPDATE");
                break;
        }
    }
    public static void main(String[] args) { SwingUtilities.invokeLater(()->new MainFrame().setVisible(true)); }
}
