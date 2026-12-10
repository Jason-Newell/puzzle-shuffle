package projects.PuzzleShuffle;

import java.awt.AlphaComposite;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import javax.swing.JComponent;


/**
* (W)hy (I)sn't (T)here (A)lready (A)n Image Component.
* Creates a {@code JComponent} that renders (gets painted) as a given image.
* Allows placement of an image into a Swing container just as you would
* with any other Swing component ({@code JPanel}, {@code JButton}, {@code JLabel}, etc) but 
* comes with image manipulation methods.  Most noteable is the ability
* to set the opacity of the component (vs just opaque or not opaque).
* @author Jason Newell 
*/
public class WITAAImageComponent extends JComponent {   
/* TODO: Allow options to proportionally scale the component (or autoscale). 
 *       Add more constructors to allow loading the image from other 
 *       sources such as a URL for file
*/
    
    private SerializableImg image;
    private float alpha = 1f;

    /**
     * @param image : The{@code BufferedImage}to render when the component gets painted.
     * @since 1.0
     */
    public WITAAImageComponent(BufferedImage image) {
        super();
        this.image = new SerializableImg(image);
        setOpacity(this.alpha);
        this.repaint(); // call the paintComponent method to draw the image to the component
    }

    /**
     * @return {@code BufferedImage} image : The image that was supplied when the component was created.
     * The component is rendered as this image.
     * @since 1.0
     */
    public BufferedImage getImage() { return this.image.getImage(); }

    /**
     * @param alphaVal : The amount of opacity the image (component) should render with.  Represented 
     * by a float value beween 0.0 and 1.0 (0.0 means completely transparent, 1.0 means completely opaque).
     * If the given value is higher than 1.0, alpha will be set to 1.0.  If the given value is lower an 0.0, the
     * alpha will be set to 0.0).
     * @since 1.0
     */
    public void setOpacity(float alphaVal) {
        if (alphaVal > 1f) { alphaVal = 1f; }
        if (alphaVal < 0f) { alphaVal = 0f; }
        
        this.alpha = alphaVal;                        
        this.repaint();
    }

    /**
     * @return {@code Float}alpha : The amount of opacity being applied to the image when the component is rendered (painted).  
     * @see  WITAAImageComponent#setOpacity .setOpacity()
     * @since 1.0
     */
    public float getOpacity() { return this.alpha; }

    /* (non-Javadoc)
     * @see javax.swing.JComponent#paintComponent(java.awt.Graphics)
     */
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g); 

        // get the composite rules we want to use
        // https://docs.oracle.com/javase/tutorial/2d/advanced/compositing.html
        AlphaComposite aComposite = AlphaComposite.getInstance( // how the magic happens.  I spent 12 hours scowering the internet for this nugget of info.  
            AlphaComposite.SRC_OVER,  // SRC_OVER means render the pixels from the source (i.e., this component), over any overlapping destination pixels.
            this.alpha                // alpha is how much opacity should be applied to the source pixels. Destination pixels are the pixels this
        );                            // component is being rendered on top of.
        
        var g2d = (Graphics2D) g.create();  // copying the passed Graphics object to our own so we don't muck things up
        g2d.setComposite(aComposite);       // how the magic is implemented.  Apply the rules mentioned above.
        g2d.drawImage(this.image.getImage(), 0, 0, this.getWidth(), this.getHeight(), this);
    }
}
