# Battleship — Java Swing Multiplayer

A two-player Battleship game built with Java Swing and TCP sockets.

## Requirements
- Windows 10/11
- JDK 17 or newer (JDK 21 recommended)

## Run the game (easy way)
1. Extract this ZIP.
2. Double-click `run-player.bat` to open a player window.
3. On the first computer/window, enter your name and click **Host a game**.
4. On the second computer/window, enter a name and the host computer's LAN IP address, then click **Connect to game**.
   - For two windows on the same PC, use `localhost`.
   - Both players must use port `5050`.
5. Each player randomizes their fleet (or keeps the generated fleet) and clicks **I'm ready**.
6. When it is your turn, click a square on **OPPONENT'S WATERS** to fire.

For two players on one PC, open `run-player.bat` twice. In the first window click Host a game; in the second window click Connect to game using `localhost`.

## Run from VS Code PowerShell
Open this folder in VS Code, then run:

```powershell
javac -d out (Get-ChildItem .\src -Recurse -Filter *.java).FullName
java -cp out battleship.MainFrame
```

Open a second terminal and run `java -cp out battleship.MainFrame` again. In the first game window choose **Host a game**; in the second choose **Connect to game** with host `localhost`.

## LAN play
The host should allow Java through Windows Firewall on private networks. The joining player enters the host computer's IPv4 address (run `ipconfig` on the host) and port `5050`.

## Notes
- Fleet sizes: 5, 4, 3, 3, 2.
- The game uses a 10×10 grid.
- The host application starts the server automatically.
- The project is plain Java; no external libraries are required.
