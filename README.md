# 🚀 Space Station Survival

A Java-based text adventure and resource management simulation developed as part of the Object-Oriented Programming module at the University of Birmingham.

## 📖 About the Project

You are trapped aboard a space station that has been invaded by aliens. With the station falling apart, your only hope is to escape using the last remaining spaceship.

Explore the station, collect useful items, interact with characters and activate machines to keep the station's resources under control. Oxygen and power are limited, so every action matters.

Your ultimate objective is to reach the spaceship launcher room and escape the station.

## 🎮 Features

- **Room Exploration** – Explore six interconnected rooms within the space station.
- **Inventory System** – Collect and use items throughout the game.
- **Keycard System** – Find the keycard required to unlock the spaceship launcher room.
- **NPC Interaction** – Communicate with the station's control room AI and encounter an alien.
- **Resource Management** – Monitor and manage resources such as oxygen and power.
- **Machine Simulation** – Activate and manage different machines.
- **Producer Machines** – Generate resources over time.
- **Consumer Machines** – Consume resources during each simulation tick.
- **Converter Machines** – Convert one resource into another.
- **Tick-Based Simulation** – Game actions advance the simulation, affecting machine operations and available resources.

## 🗺️ Game Map

The game consists of six rooms:

| Room | Location | Description |
|---|---|---|
| R0 | Resting Area | The starting location of the player. |
| R1 | Weapon Room | Contains equipment and a laser gun. |
| R2 | Dining Room | The station's dining area. |
| R3 | Control Room | Contains the control room AI and the launcher keycard. |
| R4 | Bedroom | Contains the oxygen recycler. |
| R5 | Spaceship Launcher Room | The final destination, protected by a locked door. |

The player starts in R0 and must explore the station to find the keycard and access the spaceship launcher room.

## ⚙️ Simulation System

The simulation uses three different types of machines:

| Machine Type | Function |
|---|---|
| Producer | Generates a specified amount of a resource each tick. |
| Consumer | Uses a specified amount of a resource each tick. |
| Converter | Consumes one resource to produce another. |

### Machines in the Game

| Machine | Type | Resource Operation | Initial State |
|---|---|---|---|
| Generator | Producer | Produces 2 power | OFF |
| Life Support | Consumer | Consumes 1 oxygen | ON |
| Oxygen Recycler | Converter | Uses 1 power to produce 1 oxygen | OFF |

### Starting Resources

- Oxygen: 20
- Power: 0

Machines operate as the simulation progresses. Players must manage their resources carefully to avoid running out of essential supplies.

## 💻 Game Commands

The game uses text-based commands to interact with the environment.

| Command | Description |
|---|---|
| `move <direction>` | Move between rooms. |
| `look` | View information about the current room. |
| `look <item>` | Inspect an item. |
| `take <item>` | Collect an item. |
| `inventory` | View collected items. |
| `use <item>` | Use an item from the inventory. |
| `talk <npc>` | Interact with a character. |
| `toggle <machine>` | Switch a machine on or off. |
| `wait` | Advance the simulation by one tick. |
| `status` | Display the current tick and resource levels. |
| `score` | Display the player's score. |
| `help` | Display available commands. |
| `quit` | Exit the game. |

## 🛠️ Technologies Used

- **Java 21** – Main programming language.
- **Maven** – Project build and dependency management.
- **Git & GitHub** – Version control and project hosting.
- **Object-Oriented Programming** – Software design and implementation.

## 🧩 Object-Oriented Programming Concepts

This project applies several core Object-Oriented Programming concepts:

### Inheritance
Machine classes inherit common attributes and behaviours from the abstract `Machine` class, which itself extends `GameObject`.

### Interfaces
Interfaces such as `Producer`, `Consumer` and `Tickable` define behaviours that different classes must implement.

### Polymorphism
Different machine types share a common parent class while providing their own resource-processing behaviours.

### Encapsulation
Classes manage their own attributes and provide methods for accessing and modifying their internal data.

### Composition
Game components such as rooms, players, items and machines work together to form the overall game system.

## 🚀 Getting Started

### Prerequisites

Make sure you have installed:

- Java Development Kit (JDK) 21
- Apache Maven
- Git

### Installation

1. Clone the repository:

   ```bash
   git clone YOUR_REPOSITORY_URL
   ```

2. Navigate into the project directory:

   ```bash
   cd YOUR_PROJECT_FOLDER
   ```

3. Compile and test the project:

   ```bash
   mvn test
   ```

4. Start the game:

   ```bash
   mvn exec:java
   ```

## 📂 Project Structure

```text
.
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── org/uob/a2/
│   │   │       ├── simulation/
│   │   │       └── ...
│   │   └── resources/
│   └── test/
├── map/
│   ├── layout.txt
│   └── content.txt
├── pom.xml
└── README.md
```

*The structure above illustrates the intended organisation; adjust it to match the actual repository.*

## 🧪 Testing

The project uses Maven for compiling and running automated tests.

Run the following command:

```bash
mvn test
```



---

*Developed as an Object-Oriented Programming project.*
