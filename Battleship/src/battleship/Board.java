package battleship;

import java.util.*;

public final class Board {
    public static final int SIZE = 10;
    public static final int[] FLEET = {5, 4, 3, 3, 2};
    private final boolean[][] ships = new boolean[SIZE][SIZE];
    private final boolean[][] shots = new boolean[SIZE][SIZE];

    public boolean canPlace(int row, int col, int length, boolean horizontal) {
        for (int i = 0; i < length; i++) {
            int r = row + (horizontal ? 0 : i);
            int c = col + (horizontal ? i : 0);
            if (r < 0 || r >= SIZE || c < 0 || c >= SIZE || ships[r][c]) return false;
        }
        return true;
    }

    public boolean place(int row, int col, int length, boolean horizontal) {
        if (!canPlace(row, col, length, horizontal)) return false;
        for (int i = 0; i < length; i++)
            ships[row + (horizontal ? 0 : i)][col + (horizontal ? i : 0)] = true;
        return true;
    }

    public void randomize() {
        for (int r=0;r<SIZE;r++) Arrays.fill(ships[r], false);
        Random random = new Random();
        for (int length : FLEET) {
            boolean placed = false;
            for (int tries=0; tries<1000 && !placed; tries++) {
                boolean horizontal = random.nextBoolean();
                int row = random.nextInt(SIZE), col = random.nextInt(SIZE);
                placed = place(row, col, length, horizontal);
            }
            if (!placed) { randomize(); return; }
        }
    }

    public boolean fire(int row, int col) {
        if (row<0 || row>=SIZE || col<0 || col>=SIZE || shots[row][col]) return false;
        shots[row][col] = true;
        return true;
    }

    public boolean hasShip(int row, int col) { return ships[row][col]; }
    public boolean wasShot(int row, int col) { return shots[row][col]; }
    public boolean allSunk() {
        for (int r=0;r<SIZE;r++) for (int c=0;c<SIZE;c++)
            if (ships[r][c] && !shots[r][c]) return false;
        return true;
    }
    public int remainingShips() {
        int n=0; for(int r=0;r<SIZE;r++) for(int c=0;c<SIZE;c++) if(ships[r][c]&&!shots[r][c]) n++;
        return n;
    }
    public String encodeShips() {
        StringBuilder b=new StringBuilder();
        for(int r=0;r<SIZE;r++) for(int c=0;c<SIZE;c++) if(ships[r][c]) b.append(r).append(',').append(c).append(';');
        return b.toString();
    }
    public void loadShips(String encoded) {
        for(int r=0;r<SIZE;r++) Arrays.fill(ships[r], false);
        if(encoded==null) return;
        for(String item: encoded.split(";")) if(!item.isBlank()) {
            String[] p=item.split(",");
            int r=Integer.parseInt(p[0]), c=Integer.parseInt(p[1]);
            if(r>=0&&r<SIZE&&c>=0&&c<SIZE) ships[r][c]=true;
        }
    }
    public String encodeShots() {
        StringBuilder b=new StringBuilder();
        for(int r=0;r<SIZE;r++) for(int c=0;c<SIZE;c++) if(shots[r][c]) b.append(r).append(',').append(c).append(';');
        return b.toString();
    }
    public void loadShots(String encoded) {
        for(int r=0;r<SIZE;r++) Arrays.fill(shots[r], false);
        if(encoded==null) return;
        for(String item:encoded.split(";")) if(!item.isBlank()) {
            String[] p=item.split(","); int r=Integer.parseInt(p[0]),c=Integer.parseInt(p[1]);
            if(r>=0&&r<SIZE&&c>=0&&c<SIZE) shots[r][c]=true;
        }
    }
}
