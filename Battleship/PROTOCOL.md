# Network protocol

The host application starts a TCP server on port 5050. Two clients connect using Java object streams and exchange serializable `Message` objects.

Messages:
- `WAITING`: waiting for the second player
- `START`: both players connected
- `PLACE`: client submits fleet cell coordinates
- `PLAY`: both fleets are ready
- `FIRE`: client fires at a row and column
- `SHOT` / `INCOMING`: result shown to the shooter and defender
- `STATE`: whose turn it is and shot coordinates for both boards
- `OVER`: winner announcement
- `LEFT`: opponent disconnected
- `ERROR`: invalid action

The server owns both boards and validates turns and repeated shots.
