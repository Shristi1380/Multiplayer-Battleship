package battleship;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class BoardPanel extends JPanel {
    private static final Color WATER=new Color(219,239,247);
    private final boolean own;
    private boolean[][] ships=new boolean[10][10], shots=new boolean[10][10];
    private java.util.function.BiConsumer<Integer,Integer> click;
    public BoardPanel(boolean own, java.util.function.BiConsumer<Integer,Integer> click) {
        this.own=own; this.click=click;
        setPreferredSize(new Dimension(390,390)); setBackground(new Color(245,249,252));
        addMouseListener(new MouseAdapter(){ public void mouseClicked(MouseEvent e){
            int cell=Math.min(getWidth(),getHeight())/10;
            int c=e.getX()/cell, r=e.getY()/cell;
            if(r>=0&&r<10&&c>=0&&c<10&&BoardPanel.this.click!=null) BoardPanel.this.click.accept(r,c);
        }});
    }
    public void setData(String shipData,String shotData) {
        ships=new boolean[10][10]; shots=new boolean[10][10];
        parse(shipData,ships); parse(shotData,shots); repaint();
    }
    private void parse(String data,boolean[][] grid) {
        if(data==null)return;
        for(String item:data.split(";")) if(!item.isBlank()) try {
            String[] p=item.split(","); grid[Integer.parseInt(p[0])][Integer.parseInt(p[1])]=true;
        }catch(Exception ignored){}
    }
    @Override protected void paintComponent(Graphics g) {
        super.paintComponent(g); Graphics2D g2=(Graphics2D)g.create();
        int cell=Math.min(getWidth(),getHeight())/10;
        for(int r=0;r<10;r++) for(int c=0;c<10;c++) {
            int x=c*cell,y=r*cell;
            g2.setColor(own&&ships[r][c]?new Color(69,91,112):WATER);
            g2.fillRect(x+1,y+1,cell-2,cell-2);
            if(shots[r][c]) {
                g2.setStroke(new BasicStroke(3));
                if(own&&ships[r][c]) {
                    g2.setColor(new Color(220,70,70)); g2.drawLine(x+8,y+8,x+cell-8,y+cell-8); g2.drawLine(x+cell-8,y+8,x+8,y+cell-8);
                } else {
                    g2.setColor(new Color(230,105,75)); g2.fillOval(x+cell/2-5,y+cell/2-5,10,10);
                }
            }
            g2.setColor(new Color(160,190,205)); g2.drawRect(x,y,cell,cell);
        }
        g2.dispose();
    }
}
