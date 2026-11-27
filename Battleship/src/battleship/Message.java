package battleship;
import java.io.Serializable;

public class Message implements Serializable {
    private static final long serialVersionUID = 1L;
    public String type, text, ships, ownShots, enemyShots;
    public int row, col, player, turn;
    public boolean hit, horizontal;
    public Message(String type) { this.type=type; }
    public Message(String type, String text) { this.type=type; this.text=text; }
}
