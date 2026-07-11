package util;

import java.io.File;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

/**
 * Builds product thumbnail {@link ImageView}s from an image file name.
 * Previously this block (build file, load image, fix size, preserve ratio)
 * was duplicated wherever the product table was populated.
 */
public final class ProductImages {

    public static final String IMAGE_DIR =
            "C:\\Users\\shoon lae nay chi\\Documents\\NetBeansProjects\\POS\\src\\images\\";

    private static final double THUMB_SIZE = 70;

    private ProductImages() {
    }

    public static ImageView thumbnail(String imageName) {
        File file = new File(IMAGE_DIR + imageName);
        ImageView view = new ImageView(new Image(file.toURI().toString()));
        view.setFitWidth(THUMB_SIZE);
        view.setFitHeight(THUMB_SIZE);
        view.setPreserveRatio(true);
        return view;
    }
}
