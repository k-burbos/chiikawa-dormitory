﻿# chiikawa-dormitory

--------------------------------------------------------------------------------- 
## Team Members
BORJA, Rich Andrea  
BURBOS, Keara Abigael  
CANONIGO, Catherine  
CORNEJO, Joseph Howard  
PESCADERO, Stephen John

------------------------------------------------------------------------------
## Old Class Diagram
![img.png](img.png)

## New Class Diagram
![officialClassDiagramSeratoKawa.png](officialClassDiagramSeratoKawa.png)
-------

## Details of Capstone

<div align="justify">
It is a Chiikawa dormitory game which uses the four principles of object-oriented programming. 
Inheritance, as the class "Chiikawas" allows the inheritance of its name. Polymorphism, Abstraction, and Encapsulation.

Players will work as a dormitory head, keeping track of available rooms, bills, maintenance, and their adorable tenants.

A class named "Chiikawas" will contain the private name and age of the tenant, as well as be the base class for the Tenants.
There are currently eight tenants to meet: Chiikawa, Hachiware, Usagi, Momonga, Kurimanju, Shisa, Rakko, and Furuhonya.
They will come, ask for a place to stay (and they will stay that long!), and leave when it is over!

It is your job to manage, handle, and administer the dormitory!
</div>

-----

## Documentation
### November 12, 2026

We made the initial codes for all of the classes, named:
- Chiikawas
  - Tenant
    - Chiikawa
    - Hachiware
    - Usagi
    - Momonga
    - Furuhonya
    - Kurimanju
    - Shisa
    - Rakko
  - Admin
- Record
- Room
- Lease
- Payment
  - Cash
  - Online
- TransactionR (Transaction Record)
  - Transaction

<div align="justify">
We made the skeleton of the start screen which contains a play and exit button, 
alongside the title above it.
</div>

### November 15, 2026
- The start sreen and the three buttons (play, exit, credits) were made and added.
- Added Chiikawa sprite.

### November 18, 2026
- The game screen with the baseScreen and spriteEnter wireframe were made and added
- added necessary elements

### November 19, 2026
- Added JOption pane
- Added connection between start screen and game screen, and start screen and credit screen.
- Edited Room class
- Edited functions in the game screen
- Added ChiikawaFactory, Creational Design Pattern 

### November 23, 2026
- finished partial game screen
- finished all sprites for the game

### November 24, 2026
- added glide up and glide down animations to Chiikawa enter and leave.
- added textbox square

### November 25, 2026
- Finished file handling. 

### November 26, 2026
- Added logic to points system 
- Added error handling to Transaction input
- Added Decorator, first Structural Design Pattern 
- Added Bridge, second Structural Design Pattern
- Added option buttons on the computer
- Added online/cash payment dialogue options
- Updated class diagram
- Implemented the dialogue into admin from gamerunning.
- Connected the filehandling to each and every one of Gamerunning.java - Gamerunning7.java.

### November 29, 2026
- Game now works with the dialogue of the Kawas.
- Finished the error handling for the game
- Added GameOver and further implemented the points system.

### November 30, 2026
- Changed class 'Room' to be polymorphic.
- Deleted the rates in GameRunnings, added them to Room instead to be cleaner.
- Made the GameRunning into one, uses the Tenant arraylist to be cleaner.

### December 1, 2026
- Made the buttons on computer functional like ShowRooms and ShowRecord.
- Added Backbutton in RoomsScreen.java
- Used arrays to manage the tenants and records.

### December 2, 2026 
- Fixed dialogues
- Fully integrated points system 
- Added wipe out on csv files after Game Over
- Added wipe out when clicking X button

### December 6, 2026
- Fixed the screen size bug in different devices
- Fixed the bug where tenants can occupy a room even though its already occupied
- Fixed a bug where there's a minimized window of the startScreen if u close GameScreen
- Fixed a bug where you can't say no if they are a tenant in the Quad room

### December 8, 2026 
- Finished new and revised class diagram