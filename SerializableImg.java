package projects.PuzzleShuffle;

import java.io.File;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.awt.image.BufferedImage;

import javax.imageio.ImageIO;


/* Russell Huebner helped me write this so I could save BufferedImages when a game
 * is saved.  His help with this gave me the knowledge/confidence later to write my 
 * own custom JComponenet (WITAAImageComponent) when I was trying to figure out a way
 * to change the opacity of a component.  Now I just use it in custom component.
*/
class SerializableImg implements Serializable {
    // allows a BufferedImage to be serializable so it can be saved with the game board 
    transient BufferedImage image;

    public SerializableImg(BufferedImage image) {
        super();
        this.image = image;
    }

    public BufferedImage getImage() { 
        return this.image;
    }

    public static SerializableImg load(String path) throws IOException {
        return new SerializableImg(ImageIO.read(new File(path)));
    }

    private void writeObject(ObjectOutputStream out) throws IOException {
        out.defaultWriteObject();
        ImageIO.write(this.image, "png", out); 
    }

    private void readObject(ObjectInputStream in) throws IOException, ClassNotFoundException {
        in.defaultReadObject();
        this.image = ImageIO.read(in);
    }
}
