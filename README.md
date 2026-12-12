# Puzzle Shuffle

Puzzle Shuffle is a sliding tile puzzle game. It was my first Java project of any significance, built for a college course back in 2022.  It seems small now, but I remember being so proud of the work I put into it back then.  And rightfully so...  building it pushed my understanding of Java well beyond what we'd covered in the course.  For that, it will always have a special place in my heart.

| | |
| :---: | :---: |
| ![puzzle-shuffle-ss-car-3x3-shuffled](https://github.com/user-attachments/assets/889ce12c-ac9f-4768-a8ee-9ba23572cf7d)<br>Car - 3 x 3 grid, shuffled | ![puzzle-shuffle-ss-car-3x3-solution](https://github.com/user-attachments/assets/64ed200f-b9f4-4bc2-a980-207d71e1d558)<br>Car - 3 x 3 grid, solution |
| ![puzzle-shuffle-ss-earth-5x5-shuffled](https://github.com/user-attachments/assets/3f0629fd-41d9-4764-9fe1-dec496c63308)<br>Earth - 5 x 5 grid, shuffled | ![puzzle-shuffle-ss-earth-5x5-solution](https://github.com/user-attachments/assets/c459adbb-65e0-450c-8b18-8a63a8f9a16c)<br>Earth - 5 x 5 grid, solution |


**Some takeaways**
I'm going off memory here, but here are some concepts/practices I think really stuck after this project:
- **Learning to create my own components.**  Changing an image's opacity sounded simple, especially coming from JavaScript.  Figuring it out in Swing led me to write a custom image component (my first!).  That's when I first felt like Java was allowing me to "peek under the hood" and my mind opened up to the possibilites.
- **Getting comfortable with the Java documentation.**  I spent less time searching Stack Overflow (does anyone still remember it?) and more time in the Oracle Java Documentation. I learned to navigate it better, connect the concepts, and apply what I found to real problems I was trying to solve.
- **Developing an appreciation for static typing.** Having learned JavaScript first (I know, I know. Don't come for me, please), I was use to letting my variables run around barefoot, being whatever they felt like being in the moment. This project made me more deliberate about types and helped me appreciate how much I could catch before even running code.

One to thing to note: I didn't use Git when I built this project, so the initial commit contains the whole thing.

## What you need

- A Java Development Kit (JDK), with both `java` and `javac` available in your terminal. The code uses Java 10 features; compilation has been checked with JDK 25.
- A desktop environment to display the game window. The interface uses Swing, which comes with Java.
- The included `img/` and `saved/` folders.

There are no extra libraries to install, and you don't need Maven or Gradle.

## Setup and running

Download or copy the project folder, keeping the images and other files together. If you don't already have a JDK installed, install one for your operating system first. You can check your installation with:

```sh
java -version
javac -version
```

Open a terminal in the `PuzzleShuffle` folder—the one containing `Main.java`—and compile the game:

```sh
javac -d out ./*.java
```

Then start it:

```sh
java -cp out projects.PuzzleShuffle.Main
```

The first command puts the compiled classes in `out/`. You only need to compile again after changing the Java files. For later launches, just run the second command.

Run both commands from the project folder. The game looks for `img/` and `saved/` in the current working directory.

If you're using an IDE, run `Main.java` with the working directory set to the `PuzzleShuffle` folder.

## Playing

The game starts with a shuffled 3 × 3 picture puzzle. Click a tile next to the empty space to slide it into that space. Tiles move horizontally or vertically. Put the picture back together to win.

- **Reset Game** reshuffles the puzzle and resets the move counter.
- **Show Solution** gives you a one-second peek at the complete picture.
- **View → Puzzle Image** lets you choose an included picture or use **Other...** to open your own. JPG and PNG are good choices.
- **View → Grid Columns / Grid Rows** lets you set each dimension from 2 to 9. Changing the image or grid size starts a new puzzle.
- **View → Empty Tile Color...** lets you change the empty space's color.

### Teacher mode

`Main.java` currently has this setting enabled:

```java
boolean teacherMode = true;
```

This adds a **Win Game** button so the ending can be shown without solving the puzzle. Change it to `false` and recompile if you want to hide the shortcut.

## Saving and loading

Choose **File → Save Current Game** to save your progress, then **File → Open Saved Game** to pick it up again. There is one save slot, stored in `saved/saved.dat`, so saving replaces the previous game.

**File → Quit** asks whether you want to save before leaving. Closing the window directly exits without that prompt.

Saves use Java object serialization. They may not carry over cleanly between Java versions or after changes to the classes.

## Where things are

| File or folder | What's in it |
| --- | --- |
| `Main.java` | Entry point and teacher mode setting |
| `PuzzleShuffle.java` | Main window, menus, image loading, and save/load handling |
| `GameBoard.java` | Tiles, moves, shuffling, and animations |
| `WITAAImageComponent.java` | Custom image component with opacity support |
| `SerializableImg.java` | Image serialization for saved games |
| `img/` | Included puzzle pictures |
| `saved/` | Saved game file |
| `out/` | Compiled classes, created when you build |

## A few things to know

- Shuffling is random and doesn't check whether the puzzle is solvable. If you get stuck, resetting will give you another arrangement.
- Pictures added directly to `img/` should use the lowercase `.jpg` extension, since the image menu assumes that extension. Use **Other...** for other supported image formats.
- If the game can't find its images or fails during startup, check the working directory and make sure `img/Car.jpg` and the `saved/` folder are present.
- If `java` or `javac` isn't found, check that your JDK is installed and its `bin` directory is on your `PATH`.
